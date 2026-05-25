package com.inventory.service;

import com.inventory.dto.PageResult;
import com.inventory.entity.StockAlert;
import com.inventory.repository.StockAlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final StockAlertRepository stockAlertRepository;

    public PageResult<StockAlert> list(int page, int pageSize, Boolean acknowledged) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize);
        Page<StockAlert> result = stockAlertRepository.findAll(pageRequest);
        if (acknowledged != null) {
            java.util.List<StockAlert> filtered = result.getContent().stream()
                    .filter(a -> acknowledged.equals(a.getAcknowledged()))
                    .collect(java.util.stream.Collectors.toList());
            return new PageResult<>(filtered, result.getTotalElements(), page, pageSize);
        }
        return new PageResult<>(result.getContent(), result.getTotalElements(), page, pageSize);
    }

    public void acknowledge(Long id) {
        StockAlert alert = stockAlertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("告警记录不存在: id=" + id));
        alert.setAcknowledged(true);
        stockAlertRepository.save(alert);
    }
}
