package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.PageResult;
import com.inventory.entity.Brand;
import com.inventory.service.BrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products/brands")
@RequiredArgsConstructor
public class BrandController {

    private final BrandService brandService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<Brand>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return ResponseEntity.ok(ApiResponse.ok(brandService.list(page, pageSize)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Brand>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(brandService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Brand>> create(@RequestBody Brand brand) {
        return ResponseEntity.ok(ApiResponse.ok(brandService.create(brand)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Brand>> update(@PathVariable Long id, @RequestBody Brand brand) {
        return ResponseEntity.ok(ApiResponse.ok(brandService.update(id, brand)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Long id) {
        brandService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
