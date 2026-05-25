package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.PageResult;
import com.inventory.dto.StockInRequest;
import com.inventory.entity.StockInItem;
import com.inventory.entity.StockInRecord;
import com.inventory.service.StockInService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/stock-in")
@RequiredArgsConstructor
public class StockInController {

    private final StockInService stockInService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<StockInRecord>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(name = "status", required = false) String status) {
        return ResponseEntity.ok(ApiResponse.ok(stockInService.list(page, pageSize, status)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getById(@PathVariable Long id) {
        StockInRecord record = stockInService.getById(id);
        List<StockInItem> items = stockInService.getItems(id);
        Map<String, Object> data = new HashMap<>();
        data.put("record", record);
        data.put("items", items);
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StockInRecord>> create(@RequestBody StockInRequest request) {
        StockInRecord record = new StockInRecord();
        record.setRecordCode(request.getRecordCode());
        record.setWarehouseId(request.getWarehouseId());
        record.setSupplierId(request.getSupplierId());
        record.setPurchaseOrderId(request.getPurchaseOrderId());
        record.setNotes(request.getNotes());
        record.setCreatedBy(1L);

        List<StockInItem> items = new ArrayList<>();
        if (request.getItems() != null) {
            for (StockInRequest.StockInItemDto dto : request.getItems()) {
                StockInItem item = new StockInItem();
                item.setProductId(dto.getProductId());
                item.setQuantity(dto.getQuantity());
                item.setUnitPrice(dto.getUnitPrice());
                item.setBatchNo(dto.getBatchNo());
                if (dto.getProductionDate() != null && !dto.getProductionDate().trim().isEmpty()) {
                    item.setProductionDate(LocalDate.parse(dto.getProductionDate()));
                }
                if (dto.getExpiryDate() != null && !dto.getExpiryDate().trim().isEmpty()) {
                    item.setExpiryDate(LocalDate.parse(dto.getExpiryDate()));
                }
                items.add(item);
            }
        }

        return ResponseEntity.ok(ApiResponse.ok(stockInService.create(record, items)));
    }

    @PutMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<?>> confirm(@PathVariable Long id) {
        stockInService.confirm(id);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
