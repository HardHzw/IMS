package com.inventory.service;

import com.inventory.dto.PageResult;
import com.inventory.entity.Product;
import com.inventory.entity.StockAlert;
import com.inventory.entity.Warehouse;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.StockAlertRepository;
import com.inventory.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final StockAlertRepository stockAlertRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;

    public PageResult<Map<String, Object>> list(int page, int pageSize, Boolean acknowledged) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize);
        Page<StockAlert> result = stockAlertRepository.findAll(pageRequest);

        Map<Long, Warehouse> warehouseMap = warehouseRepository.findAll().stream()
                .collect(Collectors.toMap(Warehouse::getId, w -> w, (a, b) -> a));
        Map<Long, Product> productMap = productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::getId, p -> p, (a, b) -> a));

        List<StockAlert> filtered = result.getContent();
        if (acknowledged != null) {
            filtered = filtered.stream()
                    .filter(a -> acknowledged.equals(a.getAcknowledged()))
                    .collect(Collectors.toList());
        }

        List<Map<String, Object>> records = filtered.stream().map(alert -> {
            Map<String, Object> row = new LinkedHashMap<>();
            Warehouse warehouse = warehouseMap.get(alert.getWarehouseId());
            Product product = productMap.get(alert.getProductId());
            row.put("id", alert.getId());
            row.put("warehouseId", alert.getWarehouseId());
            row.put("warehouseName", warehouse != null ? warehouse.getName() : "未知");
            row.put("productId", alert.getProductId());
            row.put("productName", product != null ? product.getName() : "未知");
            row.put("alertType", alert.getAlertType());
            row.put("threshold", alert.getThresholdValue());
            row.put("currentStock", alert.getCurrentQuantity());
            row.put("acknowledged", alert.getAcknowledged());
            row.put("createdAt", alert.getCreatedAt());
            return row;
        }).collect(Collectors.toList());

        // Query all alerts for correct total count when filtering
        long total = acknowledged != null ? stockAlertRepository.findAll().stream()
                .filter(a -> acknowledged.equals(a.getAcknowledged())).count() : result.getTotalElements();

        return new PageResult<>(records, total, page, pageSize);
    }

    public void acknowledge(Long id) {
        StockAlert alert = stockAlertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("告警记录不存在: id=" + id));
        alert.setAcknowledged(true);
        stockAlertRepository.save(alert);
    }
}
