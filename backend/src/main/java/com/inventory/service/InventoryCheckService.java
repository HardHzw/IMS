package com.inventory.service;

import com.inventory.dto.PageResult;
import com.inventory.entity.*;
import com.inventory.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryCheckService {

    private final InventoryCheckRepository inventoryCheckRepository;
    private final InventoryCheckItemRepository inventoryCheckItemRepository;
    private final StockRepository stockRepository;

    public PageResult<InventoryCheck> list(int page, int pageSize) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize);
        Page<InventoryCheck> result = inventoryCheckRepository.findAll(pageRequest);
        return new PageResult<>(result.getContent(), result.getTotalElements(), page, pageSize);
    }

    public InventoryCheck getById(Long id) {
        return inventoryCheckRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("盘点单不存在: id=" + id));
    }

    public List<InventoryCheckItem> getItems(Long checkId) {
        return inventoryCheckItemRepository.findByCheckId(checkId);
    }

    @Transactional
    public InventoryCheck create(Long warehouseId, Long createdBy) {
        InventoryCheck check = new InventoryCheck();
        check.setCheckCode("IC-" + System.currentTimeMillis());
        check.setWarehouseId(warehouseId);
        check.setStatus("IN_PROGRESS");
        check.setCreatedBy(createdBy);
        check.setCreatedAt(LocalDateTime.now());
        InventoryCheck saved = inventoryCheckRepository.save(check);

        List<Stock> stocks = stockRepository.findAll().stream()
                .filter(s -> s.getWarehouseId().equals(warehouseId))
                .collect(Collectors.toList());

        for (Stock stock : stocks) {
            InventoryCheckItem item = new InventoryCheckItem();
            item.setCheckId(saved.getId());
            item.setProductId(stock.getProductId());
            item.setExpectedQuantity(stock.getQuantity());
            item.setActualQuantity(null);
            item.setVariance(null);
            inventoryCheckItemRepository.save(item);
        }

        log.info("创建盘点单: checkCode={}, warehouseId={}, items={}",
                saved.getCheckCode(), warehouseId, stocks.size());
        return saved;
    }

    @Transactional
    public void submitItem(Long checkId, Long itemId, Integer actualQuantity) {
        InventoryCheck check = getById(checkId);
        if (!"IN_PROGRESS".equals(check.getStatus())) {
            throw new RuntimeException("只能对进行中的盘点单提交结果");
        }

        InventoryCheckItem item = inventoryCheckItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("盘点明细不存在: id=" + itemId));

        if (!item.getCheckId().equals(checkId)) {
            throw new RuntimeException("盘点明细不属于该盘点单");
        }

        item.setActualQuantity(actualQuantity);
        item.setVariance(actualQuantity - item.getExpectedQuantity());
        inventoryCheckItemRepository.save(item);

        log.info("提交盘点结果: checkCode={}, productId={}, expected={}, actual={}, variance={}",
                check.getCheckCode(), item.getProductId(), item.getExpectedQuantity(),
                actualQuantity, item.getVariance());
    }

    @Transactional
    public void complete(Long id) {
        InventoryCheck check = getById(id);
        if (!"IN_PROGRESS".equals(check.getStatus())) {
            throw new RuntimeException("只有进行中的盘点单才能完成");
        }

        List<InventoryCheckItem> items = inventoryCheckItemRepository.findByCheckId(id);
        for (InventoryCheckItem item : items) {
            if (item.getActualQuantity() != null) {
                Stock stock = stockRepository.findByWarehouseIdAndProductId(
                        check.getWarehouseId(), item.getProductId()).orElse(null);
                if (stock != null) {
                    stock.setQuantity(item.getActualQuantity());
                    stock.setUpdatedAt(LocalDateTime.now());
                    stockRepository.save(stock);
                    log.info("盘点调整库存: warehouseId={}, productId={}, {} -> {}",
                            check.getWarehouseId(), item.getProductId(),
                            item.getExpectedQuantity(), item.getActualQuantity());
                }
            }
        }

        check.setStatus("COMPLETED");
        check.setCompletedAt(LocalDateTime.now());
        inventoryCheckRepository.save(check);

        log.info("完成盘点单: checkCode={}", check.getCheckCode());
    }
}
