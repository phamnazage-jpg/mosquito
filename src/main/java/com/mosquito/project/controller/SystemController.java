package com.mosquito.project.controller;

import com.mosquito.project.dto.ApiResponse;
import com.mosquito.project.service.SystemService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统配置控制器
 */
@RestController
@RequestMapping("/api/system")
public class SystemController {

    private final SystemService systemService;

    public SystemController(SystemService systemService) {
        this.systemService = systemService;
    }

    /**
     * 获取系统配置列表
     */
    @GetMapping("/configs")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getConfigs(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {

        Map<String, Object> data = systemService.getConfigs(category, keyword);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    /**
     * 获取单个配置
     */
    @GetMapping("/configs/{key}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getConfigByKey(@PathVariable String key) {
        Map<String, Object> data = systemService.getConfigByKey(key);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    /**
     * 更新配置
     */
    @PutMapping("/configs/{key}")
    public ResponseEntity<ApiResponse<Void>> updateConfig(
            @PathVariable String key,
            @RequestBody Map<String, String> request) {

        String value = request.get("value");
        boolean success = systemService.updateConfig(key, value);
        if (success) {
            return ResponseEntity.ok(ApiResponse.success(null, "配置更新成功"));
        }
        return ResponseEntity.ok(ApiResponse.error(400, "配置更新失败"));
    }

    /**
     * 批量更新配置
     */
    @PutMapping("/configs/batch")
    public ResponseEntity<ApiResponse<Integer>> batchUpdateConfigs(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        Map<String, Object> configs = (Map<String, Object>) request.get("configs");
        int count = systemService.batchUpdateConfigs(configs);
        return ResponseEntity.ok(ApiResponse.success(count, "批量更新成功"));
    }

    /**
     * 重置配置
     */
    @PostMapping("/configs/{key}/reset")
    public ResponseEntity<ApiResponse<Void>> resetConfig(@PathVariable String key) {
        boolean success = systemService.resetConfig(key);
        if (success) {
            return ResponseEntity.ok(ApiResponse.success(null, "配置重置成功"));
        }
        return ResponseEntity.ok(ApiResponse.error(400, "配置重置失败"));
    }

    /**
     * 清除缓存
     */
    @PostMapping("/cache/clear")
    public ResponseEntity<ApiResponse<Void>> clearCache(@RequestParam(required = false) String type) {
        boolean success = systemService.clearCache(type);
        if (success) {
            return ResponseEntity.ok(ApiResponse.success(null, "缓存清除成功"));
        }
        return ResponseEntity.ok(ApiResponse.error(400, "缓存清除失败"));
    }

    /**
     * 获取缓存列表
     */
    @GetMapping("/cache/list")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getCacheList() {
        List<Map<String, Object>> data = systemService.getCacheList();
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    /**
     * 获取系统信息
     */
    @GetMapping("/info")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemInfo() {
        Map<String, Object> data = systemService.getSystemInfo();
        return ResponseEntity.ok(ApiResponse.success(data));
    }
}
