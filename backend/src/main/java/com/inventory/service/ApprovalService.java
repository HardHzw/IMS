package com.inventory.service;

import com.inventory.entity.*;
import com.inventory.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final ApprovalRepository approvalRepository;
    private final ApprovalNodeRepository approvalNodeRepository;
    private final StockInRecordRepository stockInRecordRepository;
    private final StockInItemRepository stockInItemRepository;
    private final StockOutRecordRepository stockOutRecordRepository;
    private final StockOutItemRepository stockOutItemRepository;
    private final StockRepository stockRepository;

    public List<ApprovalNode> getPending(Long userId) {
        List<ApprovalNode> allNodes = approvalNodeRepository.findAll();
        return allNodes.stream()
                .filter(n -> "PENDING".equals(n.getStatus()) && n.getApproverId().equals(userId))
                .collect(Collectors.toList());
    }

    public List<ApprovalNode> getProcessed(Long userId) {
        List<ApprovalNode> allNodes = approvalNodeRepository.findAll();
        return allNodes.stream()
                .filter(n -> !"PENDING".equals(n.getStatus()) && n.getApproverId().equals(userId))
                .collect(Collectors.toList());
    }

    @Transactional
    public void approve(Long nodeId, Long userId, String comment) {
        ApprovalNode node = approvalNodeRepository.findById(nodeId)
                .orElseThrow(() -> new RuntimeException("审批节点不存在: id=" + nodeId));

        if (!"PENDING".equals(node.getStatus())) {
            throw new RuntimeException("该审批节点已处理");
        }

        Approval approval = approvalRepository.findById(node.getApprovalId())
                .orElseThrow(() -> new RuntimeException("审批单不存在: id=" + node.getApprovalId()));

        if (approval.getCreatedBy().equals(userId)) {
            throw new RuntimeException("不能审批自己提交的单据");
        }

        if (!node.getApproverId().equals(userId)) {
            throw new RuntimeException("无权审批该节点");
        }

        node.setStatus("APPROVED");
        node.setComment(comment);
        node.setActionAt(LocalDateTime.now());
        approvalNodeRepository.save(node);

        List<ApprovalNode> nodes = approvalNodeRepository.findByApprovalId(approval.getId());
        boolean allApproved = nodes.stream().allMatch(n -> "APPROVED".equals(n.getStatus()));
        if (allApproved) {
            approval.setStatus("APPROVED");
            approval.setUpdatedAt(LocalDateTime.now());
            approvalRepository.save(approval);
            log.info("审批单全部通过: approvalId={}", approval.getId());
        }

        log.info("审批通过: nodeId={}, userId={}", nodeId, userId);
    }

    @Transactional
    public void reject(Long nodeId, Long userId, String comment) {
        ApprovalNode node = approvalNodeRepository.findById(nodeId)
                .orElseThrow(() -> new RuntimeException("审批节点不存在: id=" + nodeId));

        if (!"PENDING".equals(node.getStatus())) {
            throw new RuntimeException("该审批节点已处理");
        }

        if (!node.getApproverId().equals(userId)) {
            throw new RuntimeException("无权审批该节点");
        }

        node.setStatus("REJECTED");
        node.setComment(comment);
        node.setActionAt(LocalDateTime.now());
        approvalNodeRepository.save(node);

        Approval approval = approvalRepository.findById(node.getApprovalId())
                .orElseThrow(() -> new RuntimeException("审批单不存在: id=" + node.getApprovalId()));
        approval.setStatus("REJECTED");
        approval.setUpdatedAt(LocalDateTime.now());
        approvalRepository.save(approval);

        rollbackStockMovement(approval);

        log.info("审批拒绝并回滚库存: nodeId={}, userId={}", nodeId, userId);
    }

    private void rollbackStockMovement(Approval approval) {
        String targetType = approval.getTargetType();
        Long targetId = approval.getTargetId();

        if ("STOCK_IN".equals(targetType)) {
            StockInRecord record = stockInRecordRepository.findById(targetId).orElse(null);
            if (record != null && "CONFIRMED".equals(record.getStatus())) {
                List<StockInItem> items = stockInItemRepository.findByStockInId(targetId);
                for (StockInItem item : items) {
                    Stock stock = stockRepository.findByWarehouseIdAndProductId(
                            record.getWarehouseId(), item.getProductId()).orElse(null);
                    if (stock != null) {
                        stock.setQuantity(stock.getQuantity() - item.getQuantity());
                        stock.setUpdatedAt(LocalDateTime.now());
                        stockRepository.save(stock);
                    }
                }
                record.setStatus("CANCELLED");
                stockInRecordRepository.save(record);
                log.info("入库单已取消并回滚库存: recordCode={}", record.getRecordCode());
            }
        } else if ("STOCK_OUT".equals(targetType)) {
            StockOutRecord record = stockOutRecordRepository.findById(targetId).orElse(null);
            if (record != null && "CONFIRMED".equals(record.getStatus())) {
                List<StockOutItem> items = stockOutItemRepository.findByStockOutId(targetId);
                for (StockOutItem item : items) {
                    Stock stock = stockRepository.findByWarehouseIdAndProductId(
                            record.getWarehouseId(), item.getProductId()).orElse(null);
                    if (stock != null) {
                        stock.setQuantity(stock.getQuantity() + item.getQuantity());
                        stock.setUpdatedAt(LocalDateTime.now());
                        stockRepository.save(stock);
                    }
                }
                record.setStatus("CANCELLED");
                stockOutRecordRepository.save(record);
                log.info("出库单已取消并回滚库存: recordCode={}", record.getRecordCode());
            }
        }
    }
}
