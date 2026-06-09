package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.PageResult;
import com.inventory.entity.Product;
import com.inventory.entity.Stock;
import com.inventory.entity.Warehouse;
import com.inventory.repository.StockRepository;
import com.inventory.repository.WarehouseRepository;
import com.inventory.service.ProductService;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final StockRepository stockRepository;
    private final WarehouseRepository warehouseRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<Product>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(name = "keyword", required = false) String keyword) {
        return ResponseEntity.ok(ApiResponse.ok(productService.list(page, pageSize, keyword)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getById(id)));
    }

    @GetMapping("/{id}/stock")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getProductStock(@PathVariable Long id) {
        List<Stock> stocks = stockRepository.findByProductIdIn(Collections.singletonList(id));
        Map<Long, Warehouse> warehouseMap = warehouseRepository.findAll().stream()
                .collect(Collectors.toMap(Warehouse::getId, w -> w, (a, b) -> a));

        List<Map<String, Object>> result = stocks.stream().map(stock -> {
            Map<String, Object> row = new LinkedHashMap<>();
            Warehouse warehouse = warehouseMap.get(stock.getWarehouseId());
            row.put("warehouseId", stock.getWarehouseId());
            row.put("warehouseName", warehouse != null ? warehouse.getName() : "未知");
            row.put("quantity", stock.getQuantity());
            row.put("location", stock.getLocationCode());
            return row;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Product>> create(@Valid @RequestBody Product product) {
        return ResponseEntity.ok(ApiResponse.ok(productService.create(product)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> update(@PathVariable Long id, @RequestBody Product product) {
        return ResponseEntity.ok(ApiResponse.ok(productService.update(id, product)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
