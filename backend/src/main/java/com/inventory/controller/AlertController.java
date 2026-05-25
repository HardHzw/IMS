package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.PageResult;
import com.inventory.entity.StockAlert;
import com.inventory.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<StockAlert>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(name = "acknowledged", required = false) Boolean acknowledged) {
        return ResponseEntity.ok(ApiResponse.ok(alertService.list(page, pageSize, acknowledged)));
    }

    @PutMapping("/{id}/acknowledge")
    public ResponseEntity<ApiResponse<?>> acknowledge(@PathVariable Long id) {
        alertService.acknowledge(id);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
