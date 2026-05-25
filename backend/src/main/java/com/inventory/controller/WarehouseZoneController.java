package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.PageResult;
import com.inventory.entity.WarehouseZone;
import com.inventory.service.WarehouseZoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/warehouses/{warehouseId}/zones")
@RequiredArgsConstructor
public class WarehouseZoneController {

    private final WarehouseZoneService warehouseZoneService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<WarehouseZone>>> list(@PathVariable Long warehouseId) {
        return ResponseEntity.ok(ApiResponse.ok(warehouseZoneService.getByWarehouseId(warehouseId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WarehouseZone>> getById(@PathVariable Long warehouseId, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(warehouseZoneService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WarehouseZone>> create(@PathVariable Long warehouseId, @RequestBody WarehouseZone zone) {
        zone.setWarehouseId(warehouseId);
        return ResponseEntity.ok(ApiResponse.ok(warehouseZoneService.create(zone)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WarehouseZone>> update(@PathVariable Long warehouseId, @PathVariable Long id, @RequestBody WarehouseZone zone) {
        return ResponseEntity.ok(ApiResponse.ok(warehouseZoneService.update(id, zone)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Long warehouseId, @PathVariable Long id) {
        warehouseZoneService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
