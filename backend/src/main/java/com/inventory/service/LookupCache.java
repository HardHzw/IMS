package com.inventory.service;

import com.inventory.entity.*;
import com.inventory.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class LookupCache {

    private final WarehouseRepository warehouseRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    public Map<Long, Warehouse> warehouseMap() {
        return warehouseRepository.findAll().stream()
                .collect(Collectors.toMap(Warehouse::getId, w -> w, (a, b) -> a));
    }

    public Map<Long, Supplier> supplierMap() {
        return supplierRepository.findAll().stream()
                .collect(Collectors.toMap(Supplier::getId, s -> s, (a, b) -> a));
    }

    public Map<Long, Product> productMap() {
        return productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::getId, p -> p, (a, b) -> a));
    }
}
