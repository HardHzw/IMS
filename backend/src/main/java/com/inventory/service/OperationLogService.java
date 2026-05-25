package com.inventory.service;

import com.inventory.dto.PageResult;
import com.inventory.entity.OperationLog;
import com.inventory.repository.OperationLogRepository;
import javax.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogService {

    private final OperationLogRepository operationLogRepository;

    public PageResult<OperationLog> list(int page, int pageSize, String username,
                                          String action, String startDate, String endDate) {
        PageRequest pageRequest = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<OperationLog> result = operationLogRepository.findAll(pageRequest);

        List<OperationLog> filtered = result.getContent().stream()
                .filter(l -> username == null || username.trim().isEmpty() ||
                        (l.getUsername() != null && l.getUsername().contains(username)))
                .filter(l -> action == null || action.trim().isEmpty() ||
                        (l.getAction() != null && l.getAction().contains(action)))
                .filter(l -> {
                    if (startDate != null && !startDate.trim().isEmpty()) {
                        LocalDateTime start = LocalDateTime.parse(startDate + "T00:00:00");
                        return l.getCreatedAt() != null && !l.getCreatedAt().isBefore(start);
                    }
                    return true;
                })
                .filter(l -> {
                    if (endDate != null && !endDate.trim().isEmpty()) {
                        LocalDateTime end = LocalDateTime.parse(endDate + "T23:59:59");
                        return l.getCreatedAt() != null && !l.getCreatedAt().isAfter(end);
                    }
                    return true;
                })
                .collect(Collectors.toList());

        return new PageResult<>(filtered, (long) filtered.size(), page, pageSize);
    }

    public void logAction(Long userId, String username, String action,
                           String targetType, Long targetId, String details,
                           HttpServletRequest request) {
        OperationLog logEntry = new OperationLog();
        logEntry.setUserId(userId);
        logEntry.setUsername(username);
        logEntry.setAction(action);
        logEntry.setTargetType(targetType);
        logEntry.setTargetId(targetId);
        logEntry.setDetails(details);
        if (request != null) {
            logEntry.setIpAddress(getClientIp(request));
            logEntry.setUserAgent(request.getHeader("User-Agent"));
        }
        logEntry.setCreatedAt(LocalDateTime.now());
        operationLogRepository.save(logEntry);
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.trim().isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.trim().isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}
