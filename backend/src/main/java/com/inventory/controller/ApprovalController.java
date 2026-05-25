package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.entity.ApprovalNode;
import com.inventory.service.ApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<ApprovalNode>>> getPending(
            @RequestParam(name = "userId", required = false) Long userId) {
        Long uid = userId != null ? userId : getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(approvalService.getPending(uid)));
    }

    @GetMapping("/processed")
    public ResponseEntity<ApiResponse<List<ApprovalNode>>> getProcessed(
            @RequestParam(name = "userId", required = false) Long userId) {
        Long uid = userId != null ? userId : getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(approvalService.getProcessed(uid)));
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Long) {
            return (Long) auth.getPrincipal();
        }
        return 0L;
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
