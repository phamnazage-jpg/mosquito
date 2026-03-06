package com.mosquito.project.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 审计日志服务
 */
@Service
public class AuditService {

    private final Map<Long, Map<String, Object>> auditLogs = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    /**
     * 获取审计日志列表
     */
    public Map<String, Object> getAuditLogs(Integer page, Integer size, String keyword, String operation, String user) {
        int pageNum = page != null && page > 0 ? page - 1 : 0;
        int pageSize = size != null && size > 0 ? size : 10;

        List<Map<String, Object>> filtered = auditLogs.values().stream()
                .filter(log -> operation == null || operation.isEmpty() || operation.equals(log.get("operation")))
                .filter(log -> user == null || user.isEmpty() || user.equals(log.get("userId")))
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
     * 获取单个审计日志详情
     */
    public Map<String, Object> getAuditLogById(Long id) {
        return auditLogs.get(id);
    }

    /**
     * 记录审计日志（内部使用）
     */
    public Long recordAuditLog(Map<String, Object> logData) {
        Long id = idGenerator.getAndIncrement();
        Map<String, Object> log = new HashMap<>();
        log.put("id", id);
        log.put("userId", logData.get("userId"));
        log.put("operation", logData.get("operation"));
        log.put("resource", logData.get("resource"));
        log.put("details", logData.get("details"));
        log.put("ipAddress", logData.get("ipAddress"));
        log.put("timestamp", new Date().toString());
        auditLogs.put(id, log);
        return id;
    }
}
