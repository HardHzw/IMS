package com.inventory.service;

import com.inventory.dto.PageResult;
import com.inventory.entity.Brand;
import com.inventory.entity.Category;
import com.inventory.entity.Product;
import com.inventory.repository.BrandRepository;
import com.inventory.repository.CategoryRepository;
import com.inventory.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;

    public PageResult<Product> list(int page, int pageSize, String keyword) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize);
        Page<Product> result;
        if (keyword != null && !keyword.trim().isEmpty()) {
            result = productRepository.findByNameContaining(keyword, pageRequest);
        } else {
            result = productRepository.findAll(pageRequest);
        }
        List<Product> products = result.getContent();
        populateNames(products);
        return new PageResult<>(products, result.getTotalElements(), page, pageSize);
    }

    private void populateNames(List<Product> products) {
        Map<Long, String> categoryMap = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
        Map<Long, String> brandMap = brandRepository.findAll().stream()
                .collect(Collectors.toMap(Brand::getId, Brand::getName));
        for (Product p : products) {
            if (p.getCategoryId() != null) {
                p.setCategoryName(categoryMap.get(p.getCategoryId()));
            }
            if (p.getBrandId() != null) {
                p.setBrandName(brandMap.get(p.getBrandId()));
            }
        }
    }

    public Product getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("产品不存在: id=" + id));
        populateNames(java.util.Collections.singletonList(product));
        return product;
    }

    public Product create(Product product) {
        if (product.getProductCode() != null && !product.getProductCode().trim().isEmpty()) {
            productRepository.findByProductCode(product.getProductCode())
                    .ifPresent(p -> {
                        throw new RuntimeException("产品编码已存在: " + product.getProductCode());
                    });
        }
        return productRepository.save(product);
    }

    public Product update(Long id, Product updated) {
        Product existing = getById(id);
        if (updated.getName() != null) {
            existing.setName(updated.getName());
        }
        if (updated.getProductCode() != null && !updated.getProductCode().trim().isEmpty()
                && !updated.getProductCode().equals(existing.getProductCode())) {
            productRepository.findByProductCode(updated.getProductCode())
                    .ifPresent(p -> {
                        if (!p.getId().equals(id)) {
                            throw new RuntimeException("产品编码已存在: " + updated.getProductCode());
                        }
                    });
            existing.setProductCode(updated.getProductCode());
        }
        if (updated.getCategoryId() != null) {
            existing.setCategoryId(updated.getCategoryId());
        }
        if (updated.getBrandId() != null) {
            existing.setBrandId(updated.getBrandId());
        }
        if (updated.getUnit() != null) {
            existing.setUnit(updated.getUnit());
        }
        if (updated.getSpecs() != null) {
            existing.setSpecs(updated.getSpecs());
        }
        if (updated.getDescription() != null) {
            existing.setDescription(updated.getDescription());
        }
        if (updated.getMinStock() != null) {
            existing.setMinStock(updated.getMinStock());
        }
        if (updated.getMaxStock() != null) {
            existing.setMaxStock(updated.getMaxStock());
        }
        existing.setUpdatedAt(LocalDateTime.now());
        return productRepository.save(existing);
    }

    public void delete(Long id) {
        Product product = getById(id);
        productRepository.delete(product);
    }
}
