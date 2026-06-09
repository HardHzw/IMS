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
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS = new HashMap<>();
    static {
        ALLOWED_TRANSITIONS.put("DRAFT", new HashSet<>(Arrays.asList("SUBMITTED", "CANCELLED")));
        ALLOWED_TRANSITIONS.put("SUBMITTED", new HashSet<>(Arrays.asList("APPROVED", "CANCELLED")));
        ALLOWED_TRANSITIONS.put("APPROVED", new HashSet<>(Arrays.asList("RECEIVED", "CANCELLED")));
        ALLOWED_TRANSITIONS.put("RECEIVED", new HashSet<>());
    }

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final StockInRecordRepository stockInRecordRepository;
    private final StockInItemRepository stockInItemRepository;
    private final StockRepository stockRepository;
    private final LookupCache lookup;

    public PageResult<Map<String, Object>> list(int page, int pageSize, String status) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize);
        Page<PurchaseOrder> result;
        if (status != null && !status.trim().isEmpty()) {
            result = purchaseOrderRepository.findByStatus(status, pageRequest);
        } else {
            result = purchaseOrderRepository.findAll(pageRequest);
        }

        Map<Long, Warehouse> warehouseMap = lookup.warehouseMap();
        Map<Long, Supplier> supplierMap = lookup.supplierMap();

        List<Map<String, Object>> records = result.getContent().stream().map(order -> {
            Map<String, Object> row = new LinkedHashMap<>();
            Warehouse warehouse = warehouseMap.get(order.getWarehouseId());
            Supplier supplier = supplierMap.get(order.getSupplierId());
            row.put("id", order.getId());
            row.put("orderNo", order.getOrderCode());
            row.put("supplierId", order.getSupplierId());
            row.put("supplierName", supplier != null ? supplier.getName() : "未知");
            row.put("warehouseId", order.getWarehouseId());
            row.put("warehouseName", warehouse != null ? warehouse.getName() : "未知");
            row.put("status", order.getStatus());
            row.put("totalAmount", order.getTotalAmount());
            row.put("expectedDate", order.getExpectedDate());
            row.put("createdAt", order.getCreatedAt());
            return row;
        }).collect(Collectors.toList());

        return new PageResult<>(records, result.getTotalElements(), page, pageSize);
    }

    public PurchaseOrder getById(Long id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("采购单不存在: id=" + id));
    }

    public Map<String, Object> getDetail(Long id) {
        PurchaseOrder order = getById(id);
        List<PurchaseOrderItem> items = getItems(id);

        Map<Long, Warehouse> warehouseMap = lookup.warehouseMap();
        Map<Long, Supplier> supplierMap = lookup.supplierMap();
        Map<Long, Product> productMap = lookup.productMap();

        Map<String, Object> result = new LinkedHashMap<>();
        Warehouse warehouse = warehouseMap.get(order.getWarehouseId());
        Supplier supplier = supplierMap.get(order.getSupplierId());
        result.put("id", order.getId());
        result.put("orderNo", order.getOrderCode());
        result.put("supplierId", order.getSupplierId());
        result.put("supplierName", supplier != null ? supplier.getName() : "未知");
        result.put("warehouseId", order.getWarehouseId());
        result.put("warehouseName", warehouse != null ? warehouse.getName() : "未知");
        result.put("status", order.getStatus());
        result.put("totalAmount", order.getTotalAmount());
        result.put("expectedDate", order.getExpectedDate());
        result.put("createdBy", order.getCreatedBy());
        result.put("notes", order.getNotes());
        result.put("createdAt", order.getCreatedAt());

        List<Map<String, Object>> enrichedItems = items.stream().map(item -> {
            Map<String, Object> ri = new LinkedHashMap<>();
            Product p = productMap.get(item.getProductId());
            ri.put("id", item.getId());
            ri.put("productId", item.getProductId());
            ri.put("productCode", p != null ? p.getProductCode() : "");
            ri.put("productName", p != null ? p.getName() : "未知");
            ri.put("quantity", item.getQuantity());
            ri.put("unitPrice", item.getUnitPrice());
            ri.put("totalPrice", item.getTotalPrice());
            ri.put("receivedQuantity", item.getReceivedQuantity());
            return ri;
        }).collect(Collectors.toList());
        result.put("items", enrichedItems);

        return result;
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
