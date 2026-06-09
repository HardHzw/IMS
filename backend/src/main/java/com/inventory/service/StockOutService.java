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
public class StockOutService {

    private final StockOutRecordRepository stockOutRecordRepository;
    private final StockOutItemRepository stockOutItemRepository;
    private final StockRepository stockRepository;
    private final ApprovalRepository approvalRepository;
    private final ApprovalNodeRepository approvalNodeRepository;
    private final StockService stockService;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;

    public PageResult<Map<String, Object>> list(int page, int pageSize, String status) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize);
        Page<StockOutRecord> result;
        if (status != null && !status.trim().isEmpty()) {
            result = stockOutRecordRepository.findByStatus(status, pageRequest);
        } else {
            result = stockOutRecordRepository.findAll(pageRequest);
        }

        Map<Long, Warehouse> warehouseMap = warehouseRepository.findAll().stream()
                .collect(Collectors.toMap(Warehouse::getId, w -> w, (a, b) -> a));

        List<Map<String, Object>> records = result.getContent().stream().map(record -> {
            Map<String, Object> row = new LinkedHashMap<>();
            Warehouse warehouse = warehouseMap.get(record.getWarehouseId());
            row.put("id", record.getId());
            row.put("stockOutNo", record.getRecordCode());
            row.put("recordCode", record.getRecordCode());
            row.put("warehouseId", record.getWarehouseId());
            row.put("warehouseName", warehouse != null ? warehouse.getName() : "未知");
            row.put("outType", record.getOutType());
            row.put("status", record.getStatus());
            row.put("totalAmount", record.getTotalAmount());
            row.put("createdAt", record.getCreatedAt());
            return row;
        }).collect(Collectors.toList());

        return new PageResult<>(records, result.getTotalElements(), page, pageSize);
    }

    public StockOutRecord getById(Long id) {
        return stockOutRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("出库单不存在: id=" + id));
    }

    public List<StockOutItem> getItems(Long stockOutId) {
        return stockOutItemRepository.findByStockOutId(stockOutId);
    }

    public Map<String, Object> getDetail(Long id) {
        StockOutRecord record = getById(id);
        List<StockOutItem> items = getItems(id);

        Map<Long, Warehouse> warehouseMap = warehouseRepository.findAll().stream()
                .collect(Collectors.toMap(Warehouse::getId, w -> w, (a, b) -> a));
        Map<Long, Product> productMap = productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::getId, p -> p, (a, b) -> a));

        Map<String, Object> result = new LinkedHashMap<>();
        Warehouse warehouse = warehouseMap.get(record.getWarehouseId());
        result.put("id", record.getId());
        result.put("stockOutNo", record.getRecordCode());
        result.put("warehouseId", record.getWarehouseId());
        result.put("warehouseName", warehouse != null ? warehouse.getName() : "未知");
        result.put("outType", record.getOutType());
        result.put("status", record.getStatus());
        result.put("totalAmount", record.getTotalAmount());
        result.put("createdBy", record.getCreatedBy());
        result.put("notes", record.getNotes());
        result.put("createdAt", record.getCreatedAt());

        List<Map<String, Object>> enrichedItems = items.stream().map(item -> {
            Map<String, Object> ri = new LinkedHashMap<>();
            Product p = productMap.get(item.getProductId());
            ri.put("id", item.getId());
            ri.put("productId", item.getProductId());
            ri.put("productCode", p != null ? p.getProductCode() : "");
            ri.put("productName", p != null ? p.getName() : "未知");
            ri.put("quantity", item.getQuantity());
            ri.put("unitPrice", item.getUnitPrice());
            ri.put("batchNo", item.getBatchNo());
            return ri;
        }).collect(Collectors.toList());
        result.put("items", enrichedItems);

        return result;
    }

    @Transactional
    public StockOutRecord create(StockOutRecord record, List<StockOutItem> items) {
        record.setStatus("DRAFT");
        record.setCreatedAt(LocalDateTime.now());
        BigDecimal totalAmount = BigDecimal.ZERO;
        StockOutRecord saved = stockOutRecordRepository.save(record);

        List<StockOutItem> savedItems = new ArrayList<>();
        if (items != null) {
            for (StockOutItem item : items) {
                item.setStockOutId(saved.getId());
                if (item.getUnitPrice() != null && item.getQuantity() != null) {
                    totalAmount = totalAmount.add(
                            item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                }
                savedItems.add(stockOutItemRepository.save(item));
            }
        }

        if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
            saved.setTotalAmount(totalAmount);
            stockOutRecordRepository.save(saved);
        }

        log.info("创建出库单: recordCode={}, totalAmount={}", saved.getRecordCode(), totalAmount);
        return saved;
    }

    @Transactional
    public void confirm(Long id) {
        StockOutRecord record = getById(id);
        if (!"DRAFT".equals(record.getStatus())) {
            throw new RuntimeException("只有草稿状态的出库单才能确认");
        }

        List<StockOutItem> items = stockOutItemRepository.findByStockOutId(id);
        for (StockOutItem item : items) {
            Stock stock = stockRepository.findByWarehouseIdAndProductId(
                    record.getWarehouseId(), item.getProductId())
                    .orElseThrow(() -> new RuntimeException("库存记录不存在: productId=" + item.getProductId()));

            if (stock.getQuantity() < item.getQuantity()) {
                throw new RuntimeException("库存不足，产品ID: " + item.getProductId()
                        + "，当前库存: " + stock.getQuantity() + "，需要出库: " + item.getQuantity());
            }

            stock.setQuantity(stock.getQuantity() - item.getQuantity());
            stock.setUpdatedAt(LocalDateTime.now());
            stockRepository.save(stock);

            stockService.checkAndTriggerAlerts(record.getWarehouseId(), item.getProductId());
        }

        record.setStatus("CONFIRMED");
        stockOutRecordRepository.save(record);

        if (record.getTotalAmount().compareTo(new BigDecimal("10000")) > 0) {
            createApproval(record);
        }

        log.info("确认出库单: recordCode={}", record.getRecordCode());
    }

    private void createApproval(StockOutRecord record) {
        Approval approval = new Approval();
        approval.setTargetType("STOCK_OUT");
        approval.setTargetId(record.getId());
        approval.setTotalAmount(record.getTotalAmount());
        approval.setCreatedBy(record.getCreatedBy());
        approval.setStatus("PENDING");
        approval.setCreatedAt(LocalDateTime.now());
        approval.setUpdatedAt(LocalDateTime.now());
        Approval savedApproval = approvalRepository.save(approval);

        ApprovalNode node = new ApprovalNode();
        node.setApprovalId(savedApproval.getId());
        node.setApproverId(1L);
        node.setLevel(1);
        node.setStatus("PENDING");
        approvalNodeRepository.save(node);

        log.info("创建审批单: approvalId={}, targetType=STOCK_OUT, amount={}",
                savedApproval.getId(), record.getTotalAmount());
    }
}
