package com.inventory.service;

import com.inventory.entity.*;
import com.inventory.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final StockRepository stockRepository;
    private final StockInRecordRepository stockInRecordRepository;
    private final StockOutRecordRepository stockOutRecordRepository;
    private final ProductRepository productRepository;

    public List<Map<String, Object>> stockReport(Long warehouseId) {
        List<Stock> stocks = stockRepository.findAll().stream()
                .filter(s -> warehouseId == null || s.getWarehouseId().equals(warehouseId))
                .collect(Collectors.toList());

        Map<Long, Product> productMap = productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        List<Map<String, Object>> report = new ArrayList<>();
        for (Stock stock : stocks) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("warehouseId", stock.getWarehouseId());
            row.put("productId", stock.getProductId());
            Product product = productMap.get(stock.getProductId());
            row.put("productName", product != null ? product.getName() : "未知");
            row.put("productCode", product != null ? product.getProductCode() : "");
            row.put("quantity", stock.getQuantity());
            row.put("batchNo", stock.getBatchNo());
            row.put("locationCode", stock.getLocationCode());
            report.add(row);
        }
        return report;
    }

    public Map<String, Object> inOutReport(String startDate, String endDate, Long warehouseId) {
        List<StockInRecord> inRecords = stockInRecordRepository.findAll().stream()
                .filter(r -> "CONFIRMED".equals(r.getStatus()))
                .filter(r -> warehouseId == null || r.getWarehouseId().equals(warehouseId))
                .collect(Collectors.toList());

        List<StockOutRecord> outRecords = stockOutRecordRepository.findAll().stream()
                .filter(r -> "CONFIRMED".equals(r.getStatus()))
                .filter(r -> warehouseId == null || r.getWarehouseId().equals(warehouseId))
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

        BigDecimal totalIn = inRecords.stream()
                .map(StockInRecord::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalOut = outRecords.stream()
                .map(StockOutRecord::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("inCount", inRecords.size());
        report.put("outCount", outRecords.size());
        report.put("totalInAmount", totalIn);
        report.put("totalOutAmount", totalOut);
        report.put("startDate", startDate);
        report.put("endDate", endDate);
        return report;
    }

    public List<Map<String, Object>> turnoverReport(String startDate, String endDate) {
        Map<Long, Integer> inCountMap = new HashMap<>();
        Map<Long, Integer> outCountMap = new HashMap<>();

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

        // This is approximate - we'd need item-level data for accurate turnover
        List<Map<String, Object>> report = new ArrayList<>();
        for (Stock stock : stockRepository.findAll()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("productId", stock.getProductId());
            Product product = productMap.get(stock.getProductId());
            row.put("productName", product != null ? product.getName() : "未知");
            row.put("currentStock", stock.getQuantity());
            report.add(row);
        }
        return report;
    }
}
