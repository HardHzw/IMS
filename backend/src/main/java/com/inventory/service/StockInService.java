package com.inventory.service;

import com.inventory.dto.PageResult;
import com.inventory.dto.StockInRequest;
import com.inventory.entity.*;
import com.inventory.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockInService {

    private final StockInRecordRepository stockInRecordRepository;
    private final StockInItemRepository stockInItemRepository;
    private final StockRepository stockRepository;
    private final ApprovalRepository approvalRepository;
    private final ApprovalNodeRepository approvalNodeRepository;
    private final StockService stockService;

    public PageResult<StockInRecord> list(int page, int pageSize, String status) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize);
        Page<StockInRecord> result;
        if (status != null && !status.trim().isEmpty()) {
            result = stockInRecordRepository.findByStatus(status, pageRequest);
        } else {
            result = stockInRecordRepository.findAll(pageRequest);
        }
        return new PageResult<>(result.getContent(), result.getTotalElements(), page, pageSize);
    }

    public StockInRecord getById(Long id) {
        return stockInRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("入库单不存在: id=" + id));
    }

    public List<StockInItem> getItems(Long stockInId) {
        return stockInItemRepository.findByStockInId(stockInId);
    }

    @Transactional
    public StockInRecord create(StockInRecord record, List<StockInItem> items) {
        record.setStatus("DRAFT");
        record.setCreatedAt(LocalDateTime.now());
        BigDecimal totalAmount = BigDecimal.ZERO;
        StockInRecord saved = stockInRecordRepository.save(record);

        List<StockInItem> savedItems = new ArrayList<>();
        if (items != null) {
            for (StockInItem item : items) {
                item.setStockInId(saved.getId());
                if (item.getUnitPrice() != null && item.getQuantity() != null) {
                    totalAmount = totalAmount.add(
                            item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                }
                savedItems.add(stockInItemRepository.save(item));
            }
        }

        if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
            saved.setTotalAmount(totalAmount);
            stockInRecordRepository.save(saved);
        }

        log.info("创建入库单: recordCode={}, totalAmount={}", saved.getRecordCode(), totalAmount);
        return saved;
    }

    @Transactional
    public void confirm(Long id) {
        StockInRecord record = getById(id);
        if (!"DRAFT".equals(record.getStatus())) {
            throw new RuntimeException("只有草稿状态的入库单才能确认");
        }

        List<StockInItem> items = stockInItemRepository.findByStockInId(id);
        for (StockInItem item : items) {
            Stock stock = stockRepository.findByWarehouseIdAndProductId(
                    record.getWarehouseId(), item.getProductId()).orElse(null);
            if (stock == null) {
                stock = new Stock();
                stock.setWarehouseId(record.getWarehouseId());
                stock.setProductId(item.getProductId());
                stock.setQuantity(0);
                stock.setBatchNo(item.getBatchNo());
                stock.setProductionDate(item.getProductionDate());
                stock.setExpiryDate(item.getExpiryDate());
                stock.setUpdatedAt(LocalDateTime.now());
            }
            stock.setQuantity(stock.getQuantity() + item.getQuantity());
            stock.setUpdatedAt(LocalDateTime.now());
            stockRepository.save(stock);

            stockService.checkAndTriggerAlerts(record.getWarehouseId(), item.getProductId());
        }

        record.setStatus("CONFIRMED");
        stockInRecordRepository.save(record);

        if (record.getTotalAmount().compareTo(new BigDecimal("5000")) > 0) {
            createApproval(record);
        }

        log.info("确认入库单: recordCode={}", record.getRecordCode());
    }

    private void createApproval(StockInRecord record) {
        Approval approval = new Approval();
        approval.setTargetType("STOCK_IN");
        approval.setTargetId(record.getId());
        approval.setTotalAmount(record.getTotalAmount());
        approval.setCreatedBy(record.getCreatedBy());
        approval.setStatus("PENDING");
        approval.setCreatedAt(LocalDateTime.now());
        approval.setUpdatedAt(LocalDateTime.now());
        Approval savedApproval = approvalRepository.save(approval);

        ApprovalNode node = new ApprovalNode();
        node.setApprovalId(savedApproval.getId());
        node.setApproverId(1L);
        node.setLevel(1);
        node.setStatus("PENDING");
        approvalNodeRepository.save(node);

        log.info("创建审批单: approvalId={}, targetType=STOCK_IN, amount={}",
                savedApproval.getId(), record.getTotalAmount());
    }
}
