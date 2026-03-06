package com.mosquito.project.controller;

import com.mosquito.project.dto.ApiResponse;
import com.mosquito.project.service.AuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 审计日志控制器
 */
@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    /**
     * 获取审计日志列表
     */
    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLogs(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String keyword) {

        String user = userId != null ? userId.toString() : null;
        Map<String, Object> data = auditService.getAuditLogs(page, size, keyword, action, user);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    /**
     * 获取单个日志详情
     */
    @GetMapping("/logs/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLogById(@PathVariable Long id) {
        Map<String, Object> data = auditService.getAuditLogById(id);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    /**
     * 获取操作类型列表
     */
    @GetMapping("/actions")
    public ResponseEntity<ApiResponse<List<String>>> getActionTypes() {
        List<String> actions = Arrays.asList(
            "CREATE", "UPDATE", "DELETE", "VIEW", "LOGIN", "LOGOUT",
            "EXPORT", "IMPORT", "APPROVE", "REJECT"
        );
        return ResponseEntity.ok(ApiResponse.success(actions));
    }

    /**
     * 获取模块列表
     */
    @GetMapping("/modules")
    public ResponseEntity<ApiResponse<List<String>>> getModules() {
        List<String> modules = Arrays.asList(
            "ACTIVITY", "USER", "REWARD", "RISK", "APPROVAL", "SYSTEM"
        );
        return ResponseEntity.ok(ApiResponse.success(modules));
    }

    /**
     * 获取审计统计
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        // 返回模拟统计数据
        Map<String, Object> stats = Map.of(
            "totalCount", 0,
            "actionCounts", Map.of(),
            "userCounts", Map.of(),
            "dailyCounts", Map.of()
        );
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
