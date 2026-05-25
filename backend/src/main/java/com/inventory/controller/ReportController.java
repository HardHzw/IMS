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
            @RequestParam(name = "warehouseId", required = false) Long warehouseId) {
        return ResponseEntity.ok(ApiResponse.ok(reportService.stockReport(warehouseId)));
    }

    @GetMapping("/in-out")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> inOutReport(
            @RequestParam(name = "startDate", required = false) String startDate,
            @RequestParam(name = "endDate", required = false) String endDate,
            @RequestParam(name = "warehouseId", required = false) Long warehouseId) {
        return ResponseEntity.ok(ApiResponse.ok(
                reportService.inOutReport(startDate, endDate, warehouseId)));
    }

    @GetMapping("/turnover")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> turnoverReport(
            @RequestParam(name = "startDate", required = false) String startDate,
            @RequestParam(name = "endDate", required = false) String endDate) {
        return ResponseEntity.ok(ApiResponse.ok(
                reportService.turnoverReport(startDate, endDate)));
    }
}
