package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.LoginRequest;
import com.inventory.entity.User;
import com.inventory.security.JwtTokenProvider;
import com.inventory.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.persistence.EntityManager;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String ACCESS_TOKEN_COOKIE = "access_token";
    private static final String REFRESH_TOKEN_COOKIE = "refresh_token";
    private static final String REFRESH_PATH = "/api/v1/auth/refresh";

    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;
    private final EntityManager em;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@Valid @RequestBody LoginRequest request,
                                                 HttpServletResponse response) {
        log.info("Login attempt for user: {}", request.getUsername());
        User user = userService.findByUsername(request.getUsername());

        if (userService.isLocked(user)) {
            log.warn("Login blocked: user {} is locked", request.getUsername());
            return ResponseEntity.status(423)
                    .body(ApiResponse.fail(423, "账户已被锁定，请30分钟后再试"));
        }

        if (!user.getEnabled()) {
            log.warn("Login blocked: user {} is disabled", request.getUsername());
            return ResponseEntity.status(403)
                    .body(ApiResponse.fail(403, "账户已被禁用"));
        }

        if (!userService.verifyPassword(request.getPassword(), user.getPasswordHash())) {
            userService.recordLoginFailure(user);
            log.warn("Login failed: incorrect password for user {}", request.getUsername());
            return ResponseEntity.status(401)
                    .body(ApiResponse.fail(401, "用户名或密码错误"));
        }

        log.info("Password verified for user: {}", request.getUsername());
        userService.recordLoginSuccess(user);
        log.info("Login success recorded for user: {}", request.getUsername());

        @SuppressWarnings("unchecked")
        List<String> roleList = em.createNativeQuery(
                "SELECT r.name FROM user_roles ur JOIN roles r ON ur.role_id = r.id WHERE ur.user_id = :uid")
                .setParameter("uid", user.getId())
                .getResultList();
        log.info("Roles loaded for user {}: {}", request.getUsername(), roleList);

        String accessToken = jwtTokenProvider.createAccessToken(
                user.getId(), user.getUsername(), roleList);
        String refreshToken = jwtTokenProvider.createRefreshToken(user.getId());
        log.info("Tokens created for user: {}", request.getUsername());

        setCookie(response, ACCESS_TOKEN_COOKIE, accessToken,
                jwtTokenProvider.getAccessTokenMaxAgeSeconds(), true, "/");
        setCookie(response, REFRESH_TOKEN_COOKIE, refreshToken,
                jwtTokenProvider.getRefreshTokenMaxAgeSeconds(), true, REFRESH_PATH);

        log.info("User {} logged in successfully", user.getUsername());

        return ResponseEntity.ok().body(ApiResponse.ok());
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<?>> refresh(
            @CookieValue(name = REFRESH_TOKEN_COOKIE, required = false) String refreshToken,
            HttpServletResponse response) {
        if (refreshToken == null || !jwtTokenProvider.validateToken(refreshToken)) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.fail(401, "无效的刷新令牌"));
        }

        Long userId = jwtTokenProvider.getUserId(refreshToken);
        User u = em.find(User.class, userId);
        String uname = u != null ? u.getUsername() : "";

        @SuppressWarnings("unchecked")
        List<String> roleList = em.createNativeQuery(
                "SELECT r.name FROM user_roles ur JOIN roles r ON ur.role_id = r.id WHERE ur.user_id = :uid")
                .setParameter("uid", userId)
                .getResultList();

        String newAccessToken = jwtTokenProvider.createAccessToken(
                userId, uname, roleList);

        setCookie(response, ACCESS_TOKEN_COOKIE, newAccessToken,
                jwtTokenProvider.getAccessTokenMaxAgeSeconds(), true, "/");

        return ResponseEntity.ok().body(ApiResponse.ok());
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<?>> me(
            @CookieValue(name = ACCESS_TOKEN_COOKIE, required = false) String accessToken) {
        if (accessToken == null || !jwtTokenProvider.validateToken(accessToken)) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.fail(401, "未登录或令牌已过期"));
        }

        Long userId = jwtTokenProvider.getUserId(accessToken);
        String username = jwtTokenProvider.getUsername(accessToken);

        User user = em.find(User.class, userId);
        if (user == null) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.fail(401, "用户不存在"));
        }

        if (username == null || username.isEmpty()) {
            username = user.getUsername();
        }

        @SuppressWarnings("unchecked")
        List<String> roles = em.createNativeQuery(
                "SELECT r.name FROM user_roles ur JOIN roles r ON ur.role_id = r.id WHERE ur.user_id = :uid")
                .setParameter("uid", userId)
                .getResultList();

        Map<String, Object> data = new HashMap<>();
        data.put("id", userId);
        data.put("username", username);
        data.put("roles", roles);
        data.put("realName", user.getRealName());
        data.put("email", user.getEmail());

        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logout(HttpServletResponse response) {
        setCookie(response, ACCESS_TOKEN_COOKIE, "", 0, true, "/");
        setCookie(response, REFRESH_TOKEN_COOKIE, "", 0, true, REFRESH_PATH);

        return ResponseEntity.ok().body(ApiResponse.ok());
    }

    private void setCookie(HttpServletResponse response, String name, String value,
                           int maxAgeSeconds, boolean httpOnly, String path) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(httpOnly);
        cookie.setSecure(false);
        cookie.setPath(path);
        cookie.setMaxAge(maxAgeSeconds);
        response.addCookie(cookie);
    }
}
