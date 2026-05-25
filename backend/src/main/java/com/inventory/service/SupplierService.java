package com.inventory.service;

import com.inventory.dto.PageResult;
import com.inventory.entity.Supplier;
import com.inventory.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public PageResult<Supplier> list(int page, int pageSize) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize);
        Page<Supplier> result = supplierRepository.findAll(pageRequest);
        return new PageResult<>(result.getContent(), result.getTotalElements(), page, pageSize);
    }

    public Supplier getById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("供应商不存在: id=" + id));
    }

    public Supplier create(Supplier supplier) {
        return supplierRepository.save(supplier);
    }

    public Supplier update(Long id, Supplier updated) {
        Supplier existing = getById(id);
        if (updated.getCode() != null) {
            existing.setCode(updated.getCode());
        }
        if (updated.getName() != null) {
            existing.setName(updated.getName());
        }
        if (updated.getContactPerson() != null) {
            existing.setContactPerson(updated.getContactPerson());
        }
        if (updated.getPhone() != null) {
            existing.setPhone(updated.getPhone());
        }
        if (updated.getAddress() != null) {
            existing.setAddress(updated.getAddress());
        }
        if (updated.getStatus() != null) {
            existing.setStatus(updated.getStatus());
        }
        existing.setUpdatedAt(LocalDateTime.now());
        return supplierRepository.save(existing);
    }

    public void delete(Long id) {
        Supplier supplier = getById(id);
        supplierRepository.delete(supplier);
    }
}
