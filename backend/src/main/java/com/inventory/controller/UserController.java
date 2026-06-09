package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.CreateUserRequest;
import com.inventory.dto.PageResult;
import com.inventory.dto.UpdateUserRequest;
import com.inventory.dto.UserDto;
import com.inventory.service.UserManagementService;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserManagementService userManagementService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<UserDto>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return ResponseEntity.ok(ApiResponse.ok(userManagementService.list(page, pageSize)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserDto>> create(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(userManagementService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDto>> update(@PathVariable Long id, @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(userManagementService.update(id, request)));
    }

    @PutMapping("/{id}/reset-password")
    public ResponseEntity<ApiResponse<?>> resetPassword(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        userManagementService.resetPassword(id, request.get("password"));
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PutMapping("/{id}/toggle-status")
    public ResponseEntity<ApiResponse<?>> toggleStatus(@PathVariable Long id) {
        userManagementService.toggleStatus(id);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
