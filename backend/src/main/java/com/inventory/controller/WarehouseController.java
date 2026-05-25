package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.PageResult;
import com.inventory.entity.Warehouse;
import com.inventory.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<Warehouse>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return ResponseEntity.ok(ApiResponse.ok(warehouseService.list(page, pageSize)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Warehouse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(warehouseService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Warehouse>> create(@RequestBody Warehouse warehouse) {
        return ResponseEntity.ok(ApiResponse.ok(warehouseService.create(warehouse)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Warehouse>> update(@PathVariable Long id, @RequestBody Warehouse warehouse) {
        return ResponseEntity.ok(ApiResponse.ok(warehouseService.update(id, warehouse)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Long id) {
        warehouseService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
