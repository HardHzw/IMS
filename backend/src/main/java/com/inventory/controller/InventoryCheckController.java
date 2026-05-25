package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.PageResult;
import com.inventory.entity.InventoryCheck;
import com.inventory.entity.InventoryCheckItem;
import com.inventory.service.InventoryCheckService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/inventory-checks")
@RequiredArgsConstructor
public class InventoryCheckController {

    private final InventoryCheckService inventoryCheckService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<InventoryCheck>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return ResponseEntity.ok(ApiResponse.ok(inventoryCheckService.list(page, pageSize)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getById(@PathVariable Long id) {
        InventoryCheck check = inventoryCheckService.getById(id);
        List<InventoryCheckItem> items = inventoryCheckService.getItems(id);
        Map<String, Object> data = new HashMap<>();
        data.put("check", check);
        data.put("items", items);
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<InventoryCheck>> create(@RequestBody Map<String, Object> request) {
        Long warehouseId = toLong(request.get("warehouseId"));
        Long createdBy = request.containsKey("createdBy") ? toLong(request.get("createdBy")) : 1L;
        return ResponseEntity.ok(ApiResponse.ok(inventoryCheckService.create(warehouseId, createdBy)));
    }

    @PutMapping("/{checkId}/items/{itemId}")
    public ResponseEntity<ApiResponse<?>> submitItem(
            @PathVariable Long checkId,
            @PathVariable Long itemId,
            @RequestBody Map<String, Object> request) {
        Integer actualQuantity = toInt(request.get("actualQuantity"));
        inventoryCheckService.submitItem(checkId, itemId, actualQuantity);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<?>> complete(@PathVariable Long id) {
        inventoryCheckService.complete(id);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    private Long toLong(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).longValue();
        return Long.parseLong(value.toString());
    }

    private Integer toInt(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).intValue();
        return Integer.parseInt(value.toString());
    }
}
