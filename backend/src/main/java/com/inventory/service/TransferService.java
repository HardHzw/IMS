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
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferService {

    private final StockTransferRepository stockTransferRepository;
    private final StockTransferItemRepository stockTransferItemRepository;
    private final StockRepository stockRepository;

    public PageResult<StockTransfer> list(int page, int pageSize) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize);
        Page<StockTransfer> result = stockTransferRepository.findAll(pageRequest);
        return new PageResult<>(result.getContent(), result.getTotalElements(), page, pageSize);
    }

    public StockTransfer getById(Long id) {
        return stockTransferRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("调拨单不存在: id=" + id));
    }

    public List<StockTransferItem> getItems(Long transferId) {
        return stockTransferItemRepository.findByTransferId(transferId);
    }

    @Transactional
    public StockTransfer create(StockTransfer transfer, List<StockTransferItem> items) {
        transfer.setStatus("DRAFT");
        transfer.setCreatedAt(LocalDateTime.now());
        StockTransfer saved = stockTransferRepository.save(transfer);

        List<StockTransferItem> savedItems = new ArrayList<>();
        if (items != null) {
            for (StockTransferItem item : items) {
                item.setTransferId(saved.getId());
                savedItems.add(stockTransferItemRepository.save(item));
            }
        }

        log.info("创建调拨单: transferCode={}", saved.getTransferCode());
        return saved;
    }

    @Transactional
    public void confirm(Long id) {
        StockTransfer transfer = getById(id);
        if (!"DRAFT".equals(transfer.getStatus())) {
            throw new RuntimeException("只有草稿状态的调拨单才能确认");
        }

        if (transfer.getSourceWarehouseId().equals(transfer.getTargetWarehouseId())) {
            throw new RuntimeException("不能在同一仓库内进行调拨");
        }

        List<StockTransferItem> items = stockTransferItemRepository.findByTransferId(id);

        for (StockTransferItem item : items) {
            Stock sourceStock = stockRepository.findByWarehouseIdAndProductId(
                    transfer.getSourceWarehouseId(), item.getProductId())
                    .orElseThrow(() -> new RuntimeException(
                            "源仓库库存不存在: warehouseId=" + transfer.getSourceWarehouseId()
                                    + ", productId=" + item.getProductId()));

            if (sourceStock.getQuantity() < item.getQuantity()) {
                throw new RuntimeException("源仓库库存不足，产品ID: " + item.getProductId()
                        + "，当前库存: " + sourceStock.getQuantity() + "，需要调拨: " + item.getQuantity());
            }

            sourceStock.setQuantity(sourceStock.getQuantity() - item.getQuantity());
            sourceStock.setUpdatedAt(LocalDateTime.now());
            stockRepository.save(sourceStock);

            Stock targetStock = stockRepository.findByWarehouseIdAndProductId(
                    transfer.getTargetWarehouseId(), item.getProductId()).orElse(null);
            if (targetStock == null) {
                targetStock = new Stock();
                targetStock.setWarehouseId(transfer.getTargetWarehouseId());
                targetStock.setProductId(item.getProductId());
                targetStock.setQuantity(0);
                targetStock.setBatchNo(item.getBatchNo());
                targetStock.setUpdatedAt(LocalDateTime.now());
            }
            targetStock.setQuantity(targetStock.getQuantity() + item.getQuantity());
            targetStock.setUpdatedAt(LocalDateTime.now());
            stockRepository.save(targetStock);
        }

        transfer.setStatus("CONFIRMED");
        stockTransferRepository.save(transfer);

        log.info("确认调拨单: transferCode={}", transfer.getTransferCode());
    }
}
