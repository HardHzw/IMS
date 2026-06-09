package com.inventory.service;

import com.inventory.entity.*;
import com.inventory.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final StockRepository stockRepository;
    private final StockInRecordRepository stockInRecordRepository;
    private final StockOutRecordRepository stockOutRecordRepository;
    private final StockInItemRepository stockInItemRepository;
    private final StockOutItemRepository stockOutItemRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    public List<Map<String, Object>> stockReport(Long warehouseId) {
        List<Stock> stocks = stockRepository.findAll().stream()
                .filter(s -> warehouseId == null || s.getWarehouseId().equals(warehouseId))
                .collect(Collectors.toList());

        Map<Long, Product> productMap = productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::getId, p -> p));
        Map<Long, Warehouse> warehouseMap = warehouseRepository.findAll().stream()
                .collect(Collectors.toMap(Warehouse::getId, w -> w, (a, b) -> a));

        List<Map<String, Object>> report = new ArrayList<>();
        for (Stock stock : stocks) {
            Map<String, Object> row = new LinkedHashMap<>();
            Product product = productMap.get(stock.getProductId());
            Warehouse warehouse = warehouseMap.get(stock.getWarehouseId());
            row.put("productCode", product != null ? product.getProductCode() : "");
            row.put("productName", product != null ? product.getName() : "未知");
            row.put("warehouseName", warehouse != null ? warehouse.getName() : "未知");
            row.put("quantity", stock.getQuantity());
            row.put("minStock", product != null ? product.getMinStock() : 0);
            row.put("maxStock", product != null ? product.getMaxStock() : 0);
            row.put("location", stock.getLocationCode());
            row.put("batchNo", stock.getBatchNo());
            row.put("warehouseId", stock.getWarehouseId());
            row.put("productId", stock.getProductId());
            report.add(row);
        }
        return report;
    }

    public List<Map<String, Object>> inOutReport(String startDate, String endDate, Long warehouseId) {
        List<StockInRecord> inRecords = stockInRecordRepository.findAll().stream()
                .filter(r -> "CONFIRMED".equals(r.getStatus()))
                .filter(r -> warehouseId == null || r.getWarehouseId().equals(warehouseId))
                .collect(Collectors.toList());

        List<StockOutRecord> outRecords = stockOutRecordRepository.findAll().stream()
                .filter(r -> "CONFIRMED".equals(r.getStatus()))
                .filter(r -> warehouseId == null || r.getWarehouseId().equals(warehouseId))
                .collect(Collectors.toList());

        if (startDate != null && !startDate.trim().isEmpty()) {
            LocalDateTime start = LocalDateTime.parse(startDate + "T00:00:00");
            inRecords = inRecords.stream()
                    .filter(r -> r.getCreatedAt() != null && !r.getCreatedAt().isBefore(start))
                    .collect(Collectors.toList());
            outRecords = outRecords.stream()
                    .filter(r -> r.getCreatedAt() != null && !r.getCreatedAt().isBefore(start))
                    .collect(Collectors.toList());
        }
        if (endDate != null && !endDate.trim().isEmpty()) {
            LocalDateTime end = LocalDateTime.parse(endDate + "T23:59:59");
            inRecords = inRecords.stream()
                    .filter(r -> r.getCreatedAt() != null && !r.getCreatedAt().isAfter(end))
                    .collect(Collectors.toList());
            outRecords = outRecords.stream()
                    .filter(r -> r.getCreatedAt() != null && !r.getCreatedAt().isAfter(end))
                    .collect(Collectors.toList());
        }

        Map<Long, String> warehouseNames = warehouseRepository.findAll().stream()
                .collect(Collectors.toMap(Warehouse::getId, Warehouse::getName, (a, b) -> a));

        Map<Long, Product> productMap = productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        List<Map<String, Object>> report = new ArrayList<>();

        for (StockInRecord record : inRecords) {
            List<StockInItem> items = stockInItemRepository.findByStockInId(record.getId());
            for (StockInItem item : items) {
                Map<String, Object> row = new LinkedHashMap<>();
                Product p = productMap.get(item.getProductId());
                row.put("date", record.getCreatedAt() != null ? record.getCreatedAt().toString() : "");
                row.put("type", "IN");
                row.put("productCode", p != null ? p.getProductCode() : "");
                row.put("productName", p != null ? p.getName() : "未知");
                row.put("warehouseName", warehouseNames.getOrDefault(record.getWarehouseId(), "未知"));
                row.put("quantity", item.getQuantity());
                row.put("recordNo", record.getRecordCode());
                report.add(row);
            }
        }

        for (StockOutRecord record : outRecords) {
            List<StockOutItem> items = stockOutItemRepository.findByStockOutId(record.getId());
            for (StockOutItem item : items) {
                Map<String, Object> row = new LinkedHashMap<>();
                Product p = productMap.get(item.getProductId());
                row.put("date", record.getCreatedAt() != null ? record.getCreatedAt().toString() : "");
                row.put("type", "OUT");
                row.put("productCode", p != null ? p.getProductCode() : "");
                row.put("productName", p != null ? p.getName() : "未知");
                row.put("warehouseName", warehouseNames.getOrDefault(record.getWarehouseId(), "未知"));
                row.put("quantity", item.getQuantity());
                row.put("recordNo", record.getRecordCode());
                report.add(row);
            }
        }

        report.sort((a, b) -> {
            String da = (String) a.getOrDefault("date", "");
            String db = (String) b.getOrDefault("date", "");
            return db.compareTo(da); // newest first
        });

        return report;
    }

    public List<Map<String, Object>> turnoverReport(String startDate, String endDate) {
        List<StockInRecord> inRecords = stockInRecordRepository.findAll().stream()
                .filter(r -> "CONFIRMED".equals(r.getStatus()))
                .collect(Collectors.toList());
        List<StockOutRecord> outRecords = stockOutRecordRepository.findAll().stream()
                .filter(r -> "CONFIRMED".equals(r.getStatus()))
                .collect(Collectors.toList());

        // Date filter
        if (startDate != null && !startDate.trim().isEmpty()) {
            LocalDateTime start = LocalDateTime.parse(startDate + "T00:00:00");
            inRecords = inRecords.stream()
                    .filter(r -> r.getCreatedAt() != null && !r.getCreatedAt().isBefore(start))
                    .collect(Collectors.toList());
            outRecords = outRecords.stream()
                    .filter(r -> r.getCreatedAt() != null && !r.getCreatedAt().isBefore(start))
                    .collect(Collectors.toList());
        }
        if (endDate != null && !endDate.trim().isEmpty()) {
            LocalDateTime end = LocalDateTime.parse(endDate + "T23:59:59");
            inRecords = inRecords.stream()
                    .filter(r -> r.getCreatedAt() != null && !r.getCreatedAt().isAfter(end))
                    .collect(Collectors.toList());
            outRecords = outRecords.stream()
                    .filter(r -> r.getCreatedAt() != null && !r.getCreatedAt().isAfter(end))
                    .collect(Collectors.toList());
        }

        Map<Long, Product> productMap = productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::getId, p -> p));
        Map<Long, Warehouse> warehouseMap = warehouseRepository.findAll().stream()
                .collect(Collectors.toMap(Warehouse::getId, w -> w, (a, b) -> a));

        // Aggregate in/out per product + warehouse from item-level data
        Map<String, Integer> totalInMap = new HashMap<>();
        Map<String, Integer> totalOutMap = new HashMap<>();
        for (StockInRecord record : inRecords) {
            for (StockInItem item : stockInItemRepository.findByStockInId(record.getId())) {
                String key = record.getWarehouseId() + "_" + item.getProductId();
                totalInMap.merge(key, item.getQuantity(), Integer::sum);
            }
        }
        for (StockOutRecord record : outRecords) {
            for (StockOutItem item : stockOutItemRepository.findByStockOutId(record.getId())) {
                String key = record.getWarehouseId() + "_" + item.getProductId();
                totalOutMap.merge(key, item.getQuantity(), Integer::sum);
            }
        }

        long days = 30;
        if (startDate != null && endDate != null) {
            try {
                days = java.time.temporal.ChronoUnit.DAYS.between(
                        LocalDate.parse(startDate), LocalDate.parse(endDate));
                if (days <= 0) days = 30;
            } catch (Exception ignored) {}
        }

        List<Map<String, Object>> report = new ArrayList<>();
        for (Stock stock : stockRepository.findAll()) {
            Product product = productMap.get(stock.getProductId());
            Warehouse warehouse = warehouseMap.get(stock.getWarehouseId());
            String key = stock.getWarehouseId() + "_" + stock.getProductId();
            int totalIn = totalInMap.getOrDefault(key, 0);
            int totalOut = totalOutMap.getOrDefault(key, 0);
            int currentStock = stock.getQuantity();

            // avgStock = (currentStock + (currentStock - totalIn + totalOut)) / 2, simplified as currentStock approximation
            double avgStock = currentStock > 0 ? (currentStock + Math.max(0, currentStock - totalIn + totalOut)) / 2.0 : 0;
            if (avgStock == 0) avgStock = currentStock;

            double turnoverRate = avgStock > 0 ? totalOut / avgStock : 0;
            double turnoverDays = turnoverRate > 0 ? days / turnoverRate : 0;

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("productCode", product != null ? product.getProductCode() : "");
            row.put("productName", product != null ? product.getName() : "未知");
            row.put("warehouseName", warehouse != null ? warehouse.getName() : "未知");
            row.put("totalIn", totalIn);
            row.put("totalOut", totalOut);
            row.put("avgStock", Math.round(avgStock * 100.0) / 100.0);
            row.put("turnoverRate", Math.round(turnoverRate * 100.0) / 100.0);
            row.put("turnoverDays", Math.round(turnoverDays * 100.0) / 100.0);
            report.add(row);
        }
        return report;
    }
}
