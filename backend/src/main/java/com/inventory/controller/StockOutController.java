package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.PageResult;
import com.inventory.dto.StockOutRequest;
import com.inventory.entity.StockOutItem;
import com.inventory.entity.StockOutRecord;
import com.inventory.service.StockOutService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/stock-out")
@RequiredArgsConstructor
public class StockOutController {

    private final StockOutService stockOutService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<Map<String, Object>>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(name = "status", required = false) String status) {
        return ResponseEntity.ok(ApiResponse.ok(stockOutService.list(page, pageSize, status)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(stockOutService.getDetail(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StockOutRecord>> create(@RequestBody StockOutRequest request) {
        StockOutRecord record = new StockOutRecord();
        record.setRecordCode(request.getRecordCode() != null && !request.getRecordCode().isEmpty()
                ? request.getRecordCode()
                : "OUT-" + System.currentTimeMillis());
        record.setWarehouseId(request.getWarehouseId());
        record.setOutType(request.getOutType());
        record.setNotes(request.getNotes());
        record.setCreatedBy(1L);

        List<StockOutItem> items = new ArrayList<>();
        if (request.getItems() != null) {
            for (StockOutRequest.StockOutItemDto dto : request.getItems()) {
                StockOutItem item = new StockOutItem();
                item.setProductId(dto.getProductId());
                item.setQuantity(dto.getQuantity());
                item.setUnitPrice(dto.getUnitPrice());
                item.setBatchNo(dto.getBatchNo());
                items.add(item);
            }
        }

        return ResponseEntity.ok(ApiResponse.ok(stockOutService.create(record, items)));
    }

    @PutMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<?>> confirm(@PathVariable Long id) {
        stockOutService.confirm(id);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
