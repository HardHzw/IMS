package com.inventory.service;

import com.inventory.entity.ProductBarcode;
import com.inventory.repository.ProductBarcodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductBarcodeService {

    private final ProductBarcodeRepository productBarcodeRepository;

    public ProductBarcode findByBarcode(String barcode) {
        return productBarcodeRepository.findByBarcode(barcode)
                .orElseThrow(() -> new RuntimeException("条码不存在: " + barcode));
    }
}
