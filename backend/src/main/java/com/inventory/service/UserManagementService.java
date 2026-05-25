package com.inventory.service;

import com.inventory.dto.CreateUserRequest;
import com.inventory.dto.PageResult;
import com.inventory.dto.UpdateUserRequest;
import com.inventory.dto.UserDto;
import com.inventory.entity.User;
import com.inventory.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserManagementService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager em;

    @SuppressWarnings("unchecked")
    private List<String> getRoles(Long userId) {
        return em.createNativeQuery(
                "SELECT r.name FROM user_roles ur JOIN roles r ON ur.role_id = r.id WHERE ur.user_id = :uid")
                .setParameter("uid", userId)
                .getResultList();
    }

    public PageResult<UserDto> list(int page, int pageSize) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize);
        Page<User> result = userRepository.findAll(pageRequest);
        List<UserDto> dtos = result.getContent().stream()
                .map(u -> UserDto.from(u, getRoles(u.getId())))
                .collect(Collectors.toList());
        return new PageResult<>(dtos, result.getTotalElements(), page, pageSize);
    }

    public UserDto create(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在: " + request.getUsername());
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setEnabled(true);
        user.setFailedAttempts(0);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        User saved = userRepository.save(user);
        log.info("创建用户: username={}", saved.getUsername());
        return UserDto.from(saved);
    }

    public UserDto update(Long id, UpdateUserRequest request) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在: id=" + id));

        if (request.getRealName() != null) {
            existing.setRealName(request.getRealName());
        }
        if (request.getPhone() != null) {
            existing.setPhone(request.getPhone());
        }
        if (request.getEmail() != null) {
            existing.setEmail(request.getEmail());
        }
        existing.setUpdatedAt(LocalDateTime.now());

        User saved = userRepository.save(existing);
        log.info("更新用户: username={}", saved.getUsername());
        return UserDto.from(saved);
    }

    public void resetPassword(Long id, String newPassword) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在: id=" + id));

        if (newPassword == null || newPassword.length() < 6) {
            throw new RuntimeException("密码长度至少6个字符");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        log.info("重置密码: userId={}", id);
    }

    public void toggleStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在: id=" + id));

        user.setEnabled(!user.getEnabled());
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        log.info("切换用户状态: userId={}, enabled={}", id, user.getEnabled());
    }
}
