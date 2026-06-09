package com.inventory.service;

import com.inventory.dto.PageResult;
import com.inventory.entity.Product;
import com.inventory.entity.Stock;
import com.inventory.entity.StockAlert;
import com.inventory.entity.Warehouse;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.StockAlertRepository;
import com.inventory.repository.StockRepository;
import com.inventory.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final ProductRepository productRepository;
    private final StockAlertRepository stockAlertRepository;
    private final WarehouseRepository warehouseRepository;

    public PageResult<Map<String, Object>> getStockOverview(int page, int pageSize, Long warehouseId, Long categoryId, String keyword) {
        List<Long> productIds = null;
        if (categoryId != null || (keyword != null && !keyword.trim().isEmpty())) {
            List<Product> products;
            if (categoryId != null) {
                products = productRepository.findByCategoryId(categoryId);
            } else {
                products = productRepository.findAll();
            }
            if (keyword != null && !keyword.trim().isEmpty()) {
                products = products.stream()
                        .filter(p -> p.getName() != null && p.getName().contains(keyword))
                        .collect(Collectors.toList());
            }
            productIds = products.stream().map(Product::getId).collect(Collectors.toList());
            if (productIds.isEmpty()) {
                return new PageResult<>(java.util.Collections.emptyList(), 0, page, pageSize);
            }
        }

        List<Stock> allStocks;
        if (warehouseId != null && productIds != null) {
            allStocks = stockRepository.findByWarehouseIdAndProductIdIn(warehouseId, productIds);
        } else if (warehouseId != null) {
            allStocks = stockRepository.findByWarehouseId(warehouseId);
        } else if (productIds != null) {
            allStocks = stockRepository.findByProductIdIn(productIds);
        } else {
            allStocks = stockRepository.findAll();
        }

        Map<Long, Product> productMap = productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::getId, p -> p, (a, b) -> a));
        Map<Long, Warehouse> warehouseMap = warehouseRepository.findAll().stream()
                .collect(Collectors.toMap(Warehouse::getId, w -> w, (a, b) -> a));

        long total = allStocks.size();
        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, allStocks.size());
        if (fromIndex >= allStocks.size()) {
            return new PageResult<>(java.util.Collections.emptyList(), total, page, pageSize);
        }
        List<Stock> pageContent = allStocks.subList(fromIndex, toIndex);

        List<Map<String, Object>> records = pageContent.stream().map(stock -> {
            Map<String, Object> row = new LinkedHashMap<>();
            Product product = productMap.get(stock.getProductId());
            Warehouse warehouse = warehouseMap.get(stock.getWarehouseId());
            row.put("id", stock.getId());
            row.put("warehouseId", stock.getWarehouseId());
            row.put("productId", stock.getProductId());
            row.put("productCode", product != null ? product.getProductCode() : "");
            row.put("productName", product != null ? product.getName() : "未知");
            row.put("warehouseName", warehouse != null ? warehouse.getName() : "未知");
            row.put("quantity", stock.getQuantity());
            row.put("minStock", product != null ? product.getMinStock() : 0);
            row.put("maxStock", product != null ? product.getMaxStock() : 0);
            row.put("location", stock.getLocationCode());
            row.put("batchNo", stock.getBatchNo());
            row.put("productionDate", stock.getProductionDate());
            row.put("expiryDate", stock.getExpiryDate());
            return row;
        }).collect(Collectors.toList());

        return new PageResult<>(records, total, page, pageSize);
    }

    public List<Map<String, Object>> getStockByWarehouse(Long warehouseId) {
        List<Stock> stocks = stockRepository.findByWarehouseId(warehouseId);
        Map<Long, Product> productMap = productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::getId, p -> p, (a, b) -> a));
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElse(null);

        return stocks.stream().map(stock -> {
            Map<String, Object> row = new LinkedHashMap<>();
            Product product = productMap.get(stock.getProductId());
            row.put("id", stock.getId());
            row.put("productId", stock.getProductId());
            row.put("productCode", product != null ? product.getProductCode() : "");
            row.put("productName", product != null ? product.getName() : "未知");
            row.put("warehouseId", stock.getWarehouseId());
            row.put("warehouseName", warehouse != null ? warehouse.getName() : "未知");
            row.put("quantity", stock.getQuantity());
            row.put("location", stock.getLocationCode());
            row.put("batchNo", stock.getBatchNo());
            row.put("productionDate", stock.getProductionDate());
            row.put("expiryDate", stock.getExpiryDate());
            return row;
        }).collect(Collectors.toList());
    }

    @Transactional
    public void updateStockQuantity(Long warehouseId, Long productId, int delta) {
        Stock stock = stockRepository.findByWarehouseIdAndProductId(warehouseId, productId)
                .orElseThrow(() -> new RuntimeException("库存记录不存在: warehouseId=" + warehouseId + ", productId=" + productId));

        int newQuantity = stock.getQuantity() + delta;
        if (newQuantity < 0) {
            throw new RuntimeException("库存不足，当前库存: " + stock.getQuantity() + "，需要: " + Math.abs(delta));
        }
        stock.setQuantity(newQuantity);
        stock.setUpdatedAt(LocalDateTime.now());
        stockRepository.save(stock);

        log.info("库存更新: warehouseId={}, productId={}, delta={}, newQuantity={}",
                warehouseId, productId, delta, newQuantity);
    }

    @Transactional
    public void checkAndTriggerAlerts(Long warehouseId, Long productId) {
        Stock stock = stockRepository.findByWarehouseIdAndProductId(warehouseId, productId).orElse(null);
        if (stock == null) {
            return;
        }

        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) {
            return;
        }

        int quantity = stock.getQuantity();

        if (quantity <= product.getMinStock()) {
            StockAlert alert = new StockAlert();
            alert.setWarehouseId(warehouseId);
            alert.setProductId(productId);
            alert.setAlertType("LOW_STOCK");
            alert.setThresholdValue(product.getMinStock());
            alert.setCurrentQuantity(quantity);
            alert.setAcknowledged(false);
            stockAlertRepository.save(alert);
            log.warn("库存低于最小值告警: warehouseId={}, productId={}, quantity={}, min={}",
                    warehouseId, productId, quantity, product.getMinStock());
        }

        if (quantity >= product.getMaxStock()) {
            StockAlert alert = new StockAlert();
            alert.setWarehouseId(warehouseId);
            alert.setProductId(productId);
            alert.setAlertType("OVERSTOCK");
            alert.setThresholdValue(product.getMaxStock());
            alert.setCurrentQuantity(quantity);
            alert.setAcknowledged(false);
            stockAlertRepository.save(alert);
            log.warn("库存超出最大值告警: warehouseId={}, productId={}, quantity={}, max={}",
                    warehouseId, productId, quantity, product.getMaxStock());
        }
    }
}
