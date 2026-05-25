package com.inventory.service;

import com.inventory.dto.PageResult;
import com.inventory.entity.Product;
import com.inventory.entity.Stock;
import com.inventory.entity.StockAlert;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.StockAlertRepository;
import com.inventory.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final ProductRepository productRepository;
    private final StockAlertRepository stockAlertRepository;

    public PageResult<Stock> getStockOverview(int page, int pageSize, Long warehouseId, Long categoryId, String keyword) {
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

        long total = allStocks.size();
        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, allStocks.size());
        if (fromIndex >= allStocks.size()) {
            return new PageResult<>(java.util.Collections.emptyList(), total, page, pageSize);
        }
        List<Stock> pageContent = allStocks.subList(fromIndex, toIndex);

        return new PageResult<>(pageContent, total, page, pageSize);
    }

    public List<Stock> getStockByWarehouse(Long warehouseId) {
        return stockRepository.findByWarehouseId(warehouseId);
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
