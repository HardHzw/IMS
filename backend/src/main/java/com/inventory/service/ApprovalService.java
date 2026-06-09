package com.inventory.service;

import com.inventory.entity.*;
import com.inventory.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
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
    private final UserRepository userRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;

    public List<Map<String, Object>> getPending(Long userId) {
        List<ApprovalNode> allNodes = approvalNodeRepository.findAll();
        List<ApprovalNode> pendingNodes = allNodes.stream()
                .filter(n -> "PENDING".equals(n.getStatus()) && n.getApproverId().equals(userId))
                .collect(Collectors.toList());

        Map<Long, Approval> approvalMap = approvalRepository.findAll().stream()
                .collect(Collectors.toMap(Approval::getId, a -> a, (a, b) -> a));
        Map<Long, User> userMap = userRepository.findAll().stream()
                .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));

        return pendingNodes.stream().map(node -> {
            Map<String, Object> row = new LinkedHashMap<>();
            Approval approval = approvalMap.get(node.getApprovalId());
            String bizType = approval != null ? approval.getTargetType() : "";
            row.put("id", node.getId());
            row.put("bizType", bizType);
            row.put("bizNo", getBizNo(approval));
            row.put("bizId", approval != null ? approval.getTargetId() : null);
            row.put("title", getTitle(bizType));
            User submitter = approval != null ? userMap.get(approval.getCreatedBy()) : null;
            row.put("submitterName", submitter != null ? submitter.getRealName() : "未知");
            row.put("createdAt", approval != null ? approval.getCreatedAt() : null);
            return row;
        }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getProcessed(Long userId) {
        List<ApprovalNode> allNodes = approvalNodeRepository.findAll();
        List<ApprovalNode> processedNodes = allNodes.stream()
                .filter(n -> !"PENDING".equals(n.getStatus()) && n.getApproverId().equals(userId))
                .collect(Collectors.toList());

        Map<Long, Approval> approvalMap = approvalRepository.findAll().stream()
                .collect(Collectors.toMap(Approval::getId, a -> a, (a, b) -> a));
        Map<Long, User> userMap = userRepository.findAll().stream()
                .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));

        return processedNodes.stream().map(node -> {
            Map<String, Object> row = new LinkedHashMap<>();
            Approval approval = approvalMap.get(node.getApprovalId());
            String bizType = approval != null ? approval.getTargetType() : "";
            row.put("id", node.getId());
            row.put("bizType", bizType);
            row.put("bizNo", getBizNo(approval));
            row.put("bizId", approval != null ? approval.getTargetId() : null);
            row.put("title", getTitle(bizType));
            User submitter = approval != null ? userMap.get(approval.getCreatedBy()) : null;
            row.put("submitterName", submitter != null ? submitter.getRealName() : "未知");
            row.put("result", node.getStatus());
            User processor = userMap.get(node.getApproverId());
            row.put("processorName", processor != null ? processor.getRealName() : "未知");
            row.put("comment", node.getComment());
            row.put("processedAt", node.getActionAt());
            return row;
        }).collect(Collectors.toList());
    }

    private String getBizNo(Approval approval) {
        if (approval == null) return "";
        try {
            if ("STOCK_IN".equals(approval.getTargetType())) {
                StockInRecord r = stockInRecordRepository.findById(approval.getTargetId()).orElse(null);
                return r != null ? r.getRecordCode() : "";
            } else if ("STOCK_OUT".equals(approval.getTargetType())) {
                StockOutRecord r = stockOutRecordRepository.findById(approval.getTargetId()).orElse(null);
                return r != null ? r.getRecordCode() : "";
            } else if ("PURCHASE_ORDER".equals(approval.getTargetType())) {
                PurchaseOrder p = purchaseOrderRepository.findById(approval.getTargetId()).orElse(null);
                return p != null ? p.getOrderCode() : "";
            }
        } catch (Exception e) {
            log.warn("获取业务单号失败: targetType={}, targetId={}", approval.getTargetType(), approval.getTargetId());
        }
        return "";
    }

    private String getTitle(String bizType) {
        switch (bizType) {
            case "STOCK_IN": return "入库审批";
            case "STOCK_OUT": return "出库审批";
            case "PURCHASE_ORDER": return "采购审批";
            default: return "审批";
        }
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

            if ("PURCHASE_ORDER".equals(approval.getTargetType())) {
                PurchaseOrder po = purchaseOrderRepository.findById(approval.getTargetId()).orElse(null);
                if (po != null && "SUBMITTED".equals(po.getStatus())) {
                    po.setStatus("APPROVED");
                    po.setUpdatedAt(LocalDateTime.now());
                    purchaseOrderRepository.save(po);
                    log.info("采购单审批通过: orderCode={}", po.getOrderCode());
                }
            }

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

        if ("PURCHASE_ORDER".equals(approval.getTargetType())) {
            PurchaseOrder po = purchaseOrderRepository.findById(approval.getTargetId()).orElse(null);
            if (po != null && "SUBMITTED".equals(po.getStatus())) {
                po.setStatus("CANCELLED");
                po.setUpdatedAt(LocalDateTime.now());
                purchaseOrderRepository.save(po);
                log.info("采购单审批拒绝: orderCode={}", po.getOrderCode());
            }
        }

        log.info("审批拒绝: nodeId={}, userId={}", nodeId, userId);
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
