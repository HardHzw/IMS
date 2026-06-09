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

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferService {

    private final StockTransferRepository stockTransferRepository;
    private final StockTransferItemRepository stockTransferItemRepository;
    private final StockRepository stockRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;

    public PageResult<Map<String, Object>> list(int page, int pageSize) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize);
        Page<StockTransfer> result = stockTransferRepository.findAll(pageRequest);

        Map<Long, Warehouse> warehouseMap = warehouseRepository.findAll().stream()
                .collect(Collectors.toMap(Warehouse::getId, w -> w, (a, b) -> a));

        List<Map<String, Object>> records = result.getContent().stream().map(transfer -> {
            Map<String, Object> row = new LinkedHashMap<>();
            Warehouse sourceWarehouse = warehouseMap.get(transfer.getSourceWarehouseId());
            Warehouse targetWarehouse = warehouseMap.get(transfer.getTargetWarehouseId());
            List<StockTransferItem> items = stockTransferItemRepository.findByTransferId(transfer.getId());
            row.put("id", transfer.getId());
            row.put("transferNo", transfer.getTransferCode());
            row.put("sourceWarehouseId", transfer.getSourceWarehouseId());
            row.put("sourceWarehouseName", sourceWarehouse != null ? sourceWarehouse.getName() : "未知");
            row.put("targetWarehouseId", transfer.getTargetWarehouseId());
            row.put("targetWarehouseName", targetWarehouse != null ? targetWarehouse.getName() : "未知");
            row.put("status", transfer.getStatus());
            row.put("itemCount", items.size());
            row.put("createdAt", transfer.getCreatedAt());
            return row;
        }).collect(Collectors.toList());

        return new PageResult<>(records, result.getTotalElements(), page, pageSize);
    }

    public StockTransfer getById(Long id) {
        return stockTransferRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("调拨单不存在: id=" + id));
    }

    public List<StockTransferItem> getItems(Long transferId) {
        return stockTransferItemRepository.findByTransferId(transferId);
    }

    public Map<String, Object> getDetail(Long id) {
        StockTransfer transfer = getById(id);
        List<StockTransferItem> items = getItems(id);

        Map<Long, Warehouse> warehouseMap = warehouseRepository.findAll().stream()
                .collect(Collectors.toMap(Warehouse::getId, w -> w, (a, b) -> a));
        Map<Long, Product> productMap = productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::getId, p -> p, (a, b) -> a));

        Map<String, Object> result = new LinkedHashMap<>();
        Warehouse sourceWarehouse = warehouseMap.get(transfer.getSourceWarehouseId());
        Warehouse targetWarehouse = warehouseMap.get(transfer.getTargetWarehouseId());
        result.put("id", transfer.getId());
        result.put("transferNo", transfer.getTransferCode());
        result.put("sourceWarehouseId", transfer.getSourceWarehouseId());
        result.put("sourceWarehouseName", sourceWarehouse != null ? sourceWarehouse.getName() : "未知");
        result.put("targetWarehouseId", transfer.getTargetWarehouseId());
        result.put("targetWarehouseName", targetWarehouse != null ? targetWarehouse.getName() : "未知");
        result.put("status", transfer.getStatus());
        result.put("createdBy", transfer.getCreatedBy());
        result.put("notes", transfer.getNotes());
        result.put("createdAt", transfer.getCreatedAt());

        List<Map<String, Object>> enrichedItems = items.stream().map(item -> {
            Map<String, Object> ri = new LinkedHashMap<>();
            Product p = productMap.get(item.getProductId());
            ri.put("id", item.getId());
            ri.put("productId", item.getProductId());
            ri.put("productCode", p != null ? p.getProductCode() : "");
            ri.put("productName", p != null ? p.getName() : "未知");
            ri.put("quantity", item.getQuantity());
            ri.put("batchNo", item.getBatchNo());
            return ri;
        }).collect(Collectors.toList());
        result.put("items", enrichedItems);

        return result;
    }

    @Transactional
    public StockTransfer create(StockTransfer transfer, List<StockTransferItem> items) {
        transfer.setStatus("DRAFT");
        transfer.setCreatedAt(LocalDateTime.now());
        StockTransfer saved = stockTransferRepository.save(transfer);

        List<StockTransferItem> savedItems = new ArrayList<>();
        if (items != null) {
            for (StockTransferItem item : items) {
                item.setTransferId(saved.getId());
                savedItems.add(stockTransferItemRepository.save(item));
            }
        }

        log.info("创建调拨单: transferCode={}", saved.getTransferCode());
        return saved;
    }

    @Transactional
    public void confirm(Long id) {
        StockTransfer transfer = getById(id);
        if (!"DRAFT".equals(transfer.getStatus())) {
            throw new RuntimeException("只有草稿状态的调拨单才能确认");
        }

        if (transfer.getSourceWarehouseId().equals(transfer.getTargetWarehouseId())) {
            throw new RuntimeException("不能在同一仓库内进行调拨");
        }

        List<StockTransferItem> items = stockTransferItemRepository.findByTransferId(id);

        for (StockTransferItem item : items) {
            Stock sourceStock = stockRepository.findByWarehouseIdAndProductId(
                    transfer.getSourceWarehouseId(), item.getProductId())
                    .orElseThrow(() -> new RuntimeException(
                            "源仓库库存不存在: warehouseId=" + transfer.getSourceWarehouseId()
                                    + ", productId=" + item.getProductId()));

            if (sourceStock.getQuantity() < item.getQuantity()) {
                throw new RuntimeException("源仓库库存不足，产品ID: " + item.getProductId()
                        + "，当前库存: " + sourceStock.getQuantity() + "，需要调拨: " + item.getQuantity());
            }

            sourceStock.setQuantity(sourceStock.getQuantity() - item.getQuantity());
            sourceStock.setUpdatedAt(LocalDateTime.now());
            stockRepository.save(sourceStock);

            Stock targetStock = stockRepository.findByWarehouseIdAndProductId(
                    transfer.getTargetWarehouseId(), item.getProductId()).orElse(null);
            if (targetStock == null) {
                targetStock = new Stock();
                targetStock.setWarehouseId(transfer.getTargetWarehouseId());
                targetStock.setProductId(item.getProductId());
                targetStock.setQuantity(0);
                targetStock.setBatchNo(item.getBatchNo());
                targetStock.setUpdatedAt(LocalDateTime.now());
            }
            targetStock.setQuantity(targetStock.getQuantity() + item.getQuantity());
            targetStock.setUpdatedAt(LocalDateTime.now());
            stockRepository.save(targetStock);
        }

        transfer.setStatus("CONFIRMED");
        stockTransferRepository.save(transfer);

        log.info("确认调拨单: transferCode={}", transfer.getTransferCode());
    }
}
