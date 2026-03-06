package com.mosquito.project.controller;

import com.mosquito.project.dto.ApiResponse;
import com.mosquito.project.service.RiskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 风险管理控制器
 */
@RestController
@RequestMapping("/api/risk")
public class RiskController {

    private final RiskService riskService;

    public RiskController(RiskService riskService) {
        this.riskService = riskService;
    }

    /**
     * 获取风险告警列表
     */
    @GetMapping("/alerts")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAlerts(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String status) {

        Map<String, Object> data = riskService.getAlerts(page, size, type, level, status);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    /**
     * 获取单个告警详情
     */
    @GetMapping("/alerts/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAlertById(@PathVariable Long id) {
        Map<String, Object> data = riskService.getAlertById(id);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    /**
     * 处理风险告警
     */
    @PostMapping("/alerts/{id}/handle")
    public ResponseEntity<ApiResponse<Void>> handleAlert(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        boolean success = riskService.handleAlert(id, request);
        if (success) {
            return ResponseEntity.ok(ApiResponse.success(null, "告警处理完成"));
        }
        return ResponseEntity.ok(ApiResponse.error(404, "告警不存在"));
    }

    /**
     * 批量处理告警
     */
    @PostMapping("/alerts/batch-handle")
    public ResponseEntity<ApiResponse<Integer>> batchHandleAlerts(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) request.get("ids");
        int count = riskService.batchHandleAlerts(ids, request);
        return ResponseEntity.ok(ApiResponse.success(count, "批量处理完成"));
    }

    /**
     * 获取待处理告警数量
     */
    @GetMapping("/alerts/pending-count")
    public ResponseEntity<ApiResponse<Long>> getPendingAlertCount() {
        long count = riskService.getPendingCount();
        return ResponseEntity.ok(ApiResponse.success(count));
    }

    /**
     * 获取风控规则列表
     */
    @GetMapping("/rules")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRules(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String riskType,
            @RequestParam(required = false) String status) {

        Map<String, Object> data = riskService.getRules(page, size, riskType, status);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    /**
     * 创建风控规则
     */
    @PostMapping("/rules")
    public ResponseEntity<ApiResponse<Long>> createRule(@RequestBody Map<String, Object> request) {
        Long id = riskService.createRule(request);
        return ResponseEntity.ok(ApiResponse.success(id, "规则创建成功"));
    }

    /**
     * 更新风控规则
     */
    @PutMapping("/rules/{id}")
    public ResponseEntity<ApiResponse<Void>> updateRule(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        boolean success = riskService.updateRule(id, request);
        if (success) {
            return ResponseEntity.ok(ApiResponse.success(null, "规则更新成功"));
        }
        return ResponseEntity.ok(ApiResponse.error(404, "规则不存在"));
    }

    /**
     * 删除风控规则
     */
    @DeleteMapping("/rules/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRule(@PathVariable Long id) {
        boolean success = riskService.deleteRule(id);
        if (success) {
            return ResponseEntity.ok(ApiResponse.success(null, "规则删除成功"));
        }
        return ResponseEntity.ok(ApiResponse.error(404, "规则不存在"));
    }

    /**
     * 启用/禁用规则
     */
    @PostMapping("/rules/{id}/toggle")
    public ResponseEntity<ApiResponse<Void>> toggleRule(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> request) {

        boolean enabled = request.getOrDefault("enabled", true);
        boolean success = riskService.toggleRule(id, enabled);
        if (success) {
            return ResponseEntity.ok(ApiResponse.success(null, "规则状态已更新"));
        }
        return ResponseEntity.ok(ApiResponse.error(404, "规则不存在"));
    }
}
