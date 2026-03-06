package com.mosquito.project.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 风险管理服务
 */
@Service
public class RiskService {

    private final Map<Long, Map<String, Object>> alerts = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    /**
     * 获取风险告警列表
     */
    public Map<String, Object> getAlerts(Integer page, Integer size, String type, String level, String status) {
        int pageNum = page != null && page > 0 ? page - 1 : 0;
        int pageSize = size != null && size > 0 ? size : 10;

        List<Map<String, Object>> filtered = alerts.values().stream()
                .filter(alert -> type == null || type.isEmpty() || type.equals(alert.get("type")))
                .filter(alert -> level == null || level.isEmpty() || level.equals(alert.get("level")))
                .filter(alert -> status == null || status.isEmpty() || status.equals(alert.get("status")))
                .sorted((a, b) -> Long.compare((Long) b.get("id"), (Long) a.get("id")))
                .collect(Collectors.toList());

        int start = pageNum * pageSize;
        int end = Math.min(start + pageSize, filtered.size());
        List<Map<String, Object>> pageData = start < filtered.size() ? filtered.subList(start, end) : Collections.emptyList();

        Map<String, Object> result = new HashMap<>();
        result.put("data", pageData);
        result.put("total", filtered.size());
        result.put("page", pageNum + 1);
        result.put("size", pageSize);
        return result;
    }

    /**
     * 获取单个告警详情
     */
    public Map<String, Object> getAlertById(Long id) {
        return alerts.get(id);
    }

    /**
     * 处理风险告警
     */
    public boolean handleAlert(Long id, Map<String, Object> request) {
        Map<String, Object> alert = alerts.get(id);
        if (alert == null) return false;

        alert.put("status", "RESOLVED");
        alert.put("handler", request.get("handler"));
        alert.put("handleTime", new Date().toString());
        alert.put("handleComment", request.get("comment"));
        return true;
    }

    /**
     * 批量处理告警
     */
    public int batchHandleAlerts(List<Long> ids, Map<String, Object> request) {
        int count = 0;
        for (Long id : ids) {
            if (handleAlert(id, request)) {
                count++;
            }
        }
        return count;
    }

    /**
     * 获取待处理告警数量
     */
    public long getPendingCount() {
        return alerts.values().stream()
                .filter(alert -> "PENDING".equals(alert.get("status")))
                .count();
    }

    /**
     * 获取风控规则列表
     */
    public Map<String, Object> getRules(Integer page, Integer size, String riskType, String status) {
        // 返回模拟数据
        List<Map<String, Object>> rules = new ArrayList<>();
        Map<String, Object> result = new HashMap<>();
        result.put("data", rules);
        result.put("total", 0);
        return result;
    }

    /**
     * 创建风控规则
     */
    public Long createRule(Map<String, Object> request) {
        Long id = idGenerator.getAndIncrement();
        Map<String, Object> rule = new HashMap<>();
        rule.put("id", id);
        rule.put("name", request.get("name"));
        rule.put("type", request.get("type"));
        rule.put("condition", request.get("condition"));
        rule.put("action", request.get("action"));
        rule.put("status", "ENABLED");
        rule.put("createdAt", new Date().toString());
        return id;
    }

    /**
     * 更新风控规则
     */
    public boolean updateRule(Long id, Map<String, Object> request) {
        // 模拟更新
        return true;
    }

    /**
     * 删除风控规则
     */
    public boolean deleteRule(Long id) {
        // 模拟删除
        return true;
    }

    /**
     * 切换规则状态
     */
    public boolean toggleRule(Long id, boolean enabled) {
        // 模拟切换
        return true;
    }

    /**
     * 创建告警（内部使用）
     */
    public Long createAlert(Map<String, Object> alertData) {
        Long id = idGenerator.getAndIncrement();
        Map<String, Object> alert = new HashMap<>();
        alert.put("id", id);
        alert.put("type", alertData.getOrDefault("type", "RISK"));
        alert.put("level", alertData.getOrDefault("level", "MEDIUM"));
        alert.put("title", alertData.get("title"));
        alert.put("description", alertData.get("description"));
        alert.put("status", "PENDING");
        alert.put("createdAt", new Date().toString());
        alerts.put(id, alert);
        return id;
    }
}
