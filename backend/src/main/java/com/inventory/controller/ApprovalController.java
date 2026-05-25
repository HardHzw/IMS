package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.entity.ApprovalNode;
import com.inventory.service.ApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<ApprovalNode>>> getPending(@RequestParam Long userId) {
        return ResponseEntity.ok(ApiResponse.ok(approvalService.getPending(userId)));
    }

    @GetMapping("/processed")
    public ResponseEntity<ApiResponse<List<ApprovalNode>>> getProcessed(@RequestParam Long userId) {
        return ResponseEntity.ok(ApiResponse.ok(approvalService.getProcessed(userId)));
    }

    @PutMapping("/{nodeId}/approve")
    public ResponseEntity<ApiResponse<?>> approve(
            @PathVariable Long nodeId,
            @RequestBody Map<String, Object> request) {
        Long userId = toLong(request.get("userId"));
        String comment = (String) request.getOrDefault("comment", "");
        approvalService.approve(nodeId, userId, comment);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PutMapping("/{nodeId}/reject")
    public ResponseEntity<ApiResponse<?>> reject(
            @PathVariable Long nodeId,
            @RequestBody Map<String, Object> request) {
        Long userId = toLong(request.get("userId"));
        String comment = (String) request.getOrDefault("comment", "");
        approvalService.reject(nodeId, userId, comment);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    private Long toLong(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).longValue();
        return Long.parseLong(value.toString());
    }
}
