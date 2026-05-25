package com.inventory.service;

import com.inventory.dto.PageResult;
import com.inventory.entity.Warehouse;
import com.inventory.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;

    public PageResult<Warehouse> list(int page, int pageSize) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize);
        Page<Warehouse> result = warehouseRepository.findAll(pageRequest);
        return new PageResult<>(result.getContent(), result.getTotalElements(), page, pageSize);
    }

    public Warehouse getById(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("仓库不存在: id=" + id));
    }

    public Warehouse create(Warehouse warehouse) {
        if (warehouseRepository.existsByCode(warehouse.getCode())) {
            throw new DataIntegrityViolationException("仓库编码已存在: " + warehouse.getCode());
        }
        return warehouseRepository.save(warehouse);
    }

    public Warehouse update(Long id, Warehouse updated) {
        Warehouse existing = getById(id);
        if (updated.getCode() != null) {
            if (!updated.getCode().equals(existing.getCode()) && warehouseRepository.existsByCode(updated.getCode())) {
                throw new DataIntegrityViolationException("仓库编码已存在: " + updated.getCode());
            }
            existing.setCode(updated.getCode());
        }
        if (updated.getName() != null) {
            existing.setName(updated.getName());
        }
        if (updated.getAddress() != null) {
            existing.setAddress(updated.getAddress());
        }
        if (updated.getManagerName() != null) {
            existing.setManagerName(updated.getManagerName());
        }
        if (updated.getPhone() != null) {
            existing.setPhone(updated.getPhone());
        }
        if (updated.getStatus() != null) {
            existing.setStatus(updated.getStatus());
        }
        existing.setUpdatedAt(LocalDateTime.now());
        return warehouseRepository.save(existing);
    }

    public void delete(Long id) {
        Warehouse warehouse = getById(id);
        warehouseRepository.delete(warehouse);
    }
}
