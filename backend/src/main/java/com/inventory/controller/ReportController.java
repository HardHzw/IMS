package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/stock")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> stockReport(
            @RequestParam(required = false) Long warehouseId) {
        return ResponseEntity.ok(ApiResponse.ok(reportService.stockReport(warehouseId)));
    }

    @GetMapping("/in-out")
    public ResponseEntity<ApiResponse<Map<String, Object>>> inOutReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Long warehouseId) {
        return ResponseEntity.ok(ApiResponse.ok(
                reportService.inOutReport(startDate, endDate, warehouseId)));
    }

    @GetMapping("/turnover")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> turnoverReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return ResponseEntity.ok(ApiResponse.ok(
                reportService.turnoverReport(startDate, endDate)));
    }
}
