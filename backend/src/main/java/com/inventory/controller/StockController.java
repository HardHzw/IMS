package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.PageResult;
import com.inventory.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.persistence.EntityManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/stock")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;
    private final EntityManager em;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        Number totalProducts = (Number) em.createNativeQuery("SELECT COUNT(*) FROM products").getSingleResult();
        Number totalQuantity = (Number) em.createNativeQuery("SELECT COALESCE(SUM(quantity), 0) FROM stock").getSingleResult();
        Number lowStockCount = (Number) em.createNativeQuery(
                "SELECT COUNT(*) FROM stock s JOIN products p ON s.product_id = p.id WHERE s.quantity <= p.min_stock")
                .getSingleResult();
        Number pendingApprovals = (Number) em.createNativeQuery("SELECT COUNT(*) FROM approval_nodes WHERE status = 'PENDING'").getSingleResult();
        Number activeAlerts = (Number) em.createNativeQuery("SELECT COUNT(*) FROM stock_alerts WHERE acknowledged = 0").getSingleResult();
        Number todayIn = (Number) em.createNativeQuery(
                "SELECT COALESCE(SUM(quantity), 0) FROM stock_in_items si JOIN stock_in_records sr ON si.stock_in_id = sr.id WHERE DATE(sr.created_at) = :today")
                .setParameter("today", java.time.LocalDate.now()).getSingleResult();
        Number todayOut = (Number) em.createNativeQuery(
                "SELECT COALESCE(SUM(quantity), 0) FROM stock_out_items so JOIN stock_out_records sr ON so.stock_out_id = sr.id WHERE DATE(sr.created_at) = :today")
                .setParameter("today", java.time.LocalDate.now()).getSingleResult();
        stats.put("totalProducts", totalProducts);
        stats.put("totalQuantity", totalQuantity.longValue());
        stats.put("lowStockCount", lowStockCount.longValue());
        stats.put("pendingApprovals", pendingApprovals.longValue());
        stats.put("activeAlerts", activeAlerts.longValue());
        stats.put("todayTransactions", todayIn.longValue() + todayOut.longValue());
        return ResponseEntity.ok(ApiResponse.ok(stats));
    }

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<PageResult<Map<String, Object>>>> getStockOverview(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(name = "warehouseId", required = false) Long warehouseId,
            @RequestParam(name = "categoryId", required = false) Long categoryId,
            @RequestParam(name = "keyword", required = false) String keyword) {
        return ResponseEntity.ok(ApiResponse.ok(
                stockService.getStockOverview(page, pageSize, warehouseId, categoryId, keyword)));
    }

    @GetMapping("/warehouse/{warehouseId}")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getStockByWarehouse(@PathVariable Long warehouseId) {
        return ResponseEntity.ok(ApiResponse.ok(stockService.getStockByWarehouse(warehouseId)));
    }
}
