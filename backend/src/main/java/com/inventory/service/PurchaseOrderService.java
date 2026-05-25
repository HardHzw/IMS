package com.inventory.service;

import com.inventory.dto.PageResult;
import com.inventory.entity.*;
import com.inventory.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS = new HashMap<>();
    static {
        ALLOWED_TRANSITIONS.put("DRAFT", new HashSet<>(Arrays.asList("APPROVED", "CANCELLED")));
        ALLOWED_TRANSITIONS.put("APPROVED", new HashSet<>(Arrays.asList("RECEIVED", "CANCELLED")));
        ALLOWED_TRANSITIONS.put("RECEIVED", new HashSet<>());
    }

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final StockInRecordRepository stockInRecordRepository;
    private final StockInItemRepository stockInItemRepository;
    private final StockRepository stockRepository;

    public PageResult<PurchaseOrder> list(int page, int pageSize, String status) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize);
        Page<PurchaseOrder> result;
        if (status != null && !status.trim().isEmpty()) {
            result = purchaseOrderRepository.findByStatus(status, pageRequest);
        } else {
            result = purchaseOrderRepository.findAll(pageRequest);
        }
        return new PageResult<>(result.getContent(), result.getTotalElements(), page, pageSize);
    }

    public PurchaseOrder getById(Long id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("采购单不存在: id=" + id));
    }

    public List<PurchaseOrderItem> getItems(Long purchaseOrderId) {
        return purchaseOrderItemRepository.findByPurchaseOrderId(purchaseOrderId);
    }

    @Transactional
    public PurchaseOrder update(PurchaseOrder order) {
        order.setUpdatedAt(LocalDateTime.now());
        return purchaseOrderRepository.save(order);
    }

    @Transactional
    public PurchaseOrder create(PurchaseOrder order, List<PurchaseOrderItem> items) {
        order.setStatus("DRAFT");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        BigDecimal totalAmount = BigDecimal.ZERO;

        PurchaseOrder saved = purchaseOrderRepository.save(order);

        if (items != null) {
            for (PurchaseOrderItem item : items) {
                item.setPurchaseOrderId(saved.getId());
                if (item.getUnitPrice() != null && item.getQuantity() != null) {
                    BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    item.setTotalPrice(lineTotal);
                    totalAmount = totalAmount.add(lineTotal);
                }
                if (item.getReceivedQuantity() == null) {
                    item.setReceivedQuantity(0);
                }
                purchaseOrderItemRepository.save(item);
            }
        }

        saved.setTotalAmount(totalAmount);
        purchaseOrderRepository.save(saved);

        log.info("创建采购单: orderCode={}, totalAmount={}", saved.getOrderCode(), totalAmount);
        return saved;
    }

    @Transactional
    public void updateItems(Long id, List<PurchaseOrderItem> items) {
        PurchaseOrder order = getById(id);
        if (!"DRAFT".equals(order.getStatus())) {
            throw new RuntimeException("只有草稿状态的采购单才能修改明细");
        }

        List<PurchaseOrderItem> existing = purchaseOrderItemRepository.findByPurchaseOrderId(id);
        purchaseOrderItemRepository.deleteAll(existing);

        BigDecimal totalAmount = BigDecimal.ZERO;
        if (items != null) {
            for (PurchaseOrderItem item : items) {
                item.setPurchaseOrderId(id);
                if (item.getUnitPrice() != null && item.getQuantity() != null) {
                    BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    item.setTotalPrice(lineTotal);
                    totalAmount = totalAmount.add(lineTotal);
                }
                if (item.getReceivedQuantity() == null) {
                    item.setReceivedQuantity(0);
                }
                purchaseOrderItemRepository.save(item);
            }
        }

        order.setTotalAmount(totalAmount);
        order.setUpdatedAt(LocalDateTime.now());
        purchaseOrderRepository.save(order);

        log.info("更新采购单明细: orderCode={}", order.getOrderCode());
    }

    @Transactional
    public void changeStatus(Long id, String newStatus) {
        PurchaseOrder order = getById(id);
        String oldStatus = order.getStatus();

        Set<String> allowed = ALLOWED_TRANSITIONS.getOrDefault(oldStatus, java.util.Collections.emptySet());
        if (!allowed.contains(newStatus)) {
            throw new RuntimeException("不允许从 " + oldStatus + " 变更为 " + newStatus);
        }

        order.setStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());
        purchaseOrderRepository.save(order);
        log.info("采购单状态变更: orderCode={}, {} -> {}", order.getOrderCode(), oldStatus, newStatus);
    }

    @Transactional
    public StockInRecord receive(Long id) {
        PurchaseOrder order = getById(id);
        if (!"APPROVED".equals(order.getStatus())) {
            throw new RuntimeException("只有已审核的采购单才能收货");
        }

        List<PurchaseOrderItem> items = purchaseOrderItemRepository.findByPurchaseOrderId(id);
        if (items.isEmpty()) {
            throw new RuntimeException("采购单无明细");
        }

        StockInRecord stockIn = new StockInRecord();
        stockIn.setRecordCode("SI-" + order.getOrderCode());
        stockIn.setPurchaseOrderId(id);
        stockIn.setWarehouseId(order.getWarehouseId());
        stockIn.setSupplierId(order.getSupplierId());
        stockIn.setStatus("CONFIRMED");
        stockIn.setCreatedBy(order.getCreatedBy());
        stockIn.setCreatedAt(LocalDateTime.now());
        stockIn.setTotalAmount(order.getTotalAmount());
        stockIn.setNotes("从采购单 [" + order.getOrderCode() + "] 自动生成");
        StockInRecord savedStockIn = stockInRecordRepository.save(stockIn);

        for (PurchaseOrderItem item : items) {
            StockInItem stockInItem = new StockInItem();
            stockInItem.setStockInId(savedStockIn.getId());
            stockInItem.setProductId(item.getProductId());
            stockInItem.setQuantity(item.getQuantity());
            stockInItem.setUnitPrice(item.getUnitPrice());
            stockInItemRepository.save(stockInItem);

            Stock stock = stockRepository.findByWarehouseIdAndProductId(
                    order.getWarehouseId(), item.getProductId()).orElse(null);
            if (stock == null) {
                stock = new Stock();
                stock.setWarehouseId(order.getWarehouseId());
                stock.setProductId(item.getProductId());
                stock.setQuantity(0);
                stock.setUpdatedAt(LocalDateTime.now());
            }
            stock.setQuantity(stock.getQuantity() + item.getQuantity());
            stock.setUpdatedAt(LocalDateTime.now());
            stockRepository.save(stock);

            item.setReceivedQuantity(item.getReceivedQuantity() + item.getQuantity());
            purchaseOrderItemRepository.save(item);
        }

        order.setStatus("RECEIVED");
        order.setUpdatedAt(LocalDateTime.now());
        purchaseOrderRepository.save(order);

        log.info("采购单收货完成: orderCode={}", order.getOrderCode());
        return savedStockIn;
    }
}
