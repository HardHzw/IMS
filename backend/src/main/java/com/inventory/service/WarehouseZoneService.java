package com.inventory.service;

import com.inventory.dto.PageResult;
import com.inventory.entity.WarehouseZone;
import com.inventory.repository.WarehouseZoneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WarehouseZoneService {

    private final WarehouseZoneRepository warehouseZoneRepository;

    public PageResult<WarehouseZone> list(int page, int pageSize, Long warehouseId) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize);
        Page<WarehouseZone> result = warehouseZoneRepository.findAll(pageRequest);
        return new PageResult<>(result.getContent(), result.getTotalElements(), page, pageSize);
    }

    public List<WarehouseZone> getByWarehouseId(Long warehouseId) {
        return warehouseZoneRepository.findByWarehouseId(warehouseId);
    }

    public WarehouseZone getById(Long id) {
        return warehouseZoneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("库区不存在: id=" + id));
    }

    public WarehouseZone create(WarehouseZone zone) {
        return warehouseZoneRepository.save(zone);
    }

    public WarehouseZone update(Long id, WarehouseZone updated) {
        WarehouseZone existing = getById(id);
        if (updated.getCode() != null) {
            existing.setCode(updated.getCode());
        }
        if (updated.getName() != null) {
            existing.setName(updated.getName());
        }
        if (updated.getWarehouseId() != null) {
            existing.setWarehouseId(updated.getWarehouseId());
        }
        return warehouseZoneRepository.save(existing);
    }

    public void delete(Long id) {
        WarehouseZone zone = getById(id);
        warehouseZoneRepository.delete(zone);
    }
}
