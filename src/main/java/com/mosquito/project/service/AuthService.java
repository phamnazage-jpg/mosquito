package com.mosquito.project.service;

import com.mosquito.project.dto.LoginResponse;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 认证服务 - 独立登录认证
 * 支持用户名密码登录和JWT Token生成
 */
@Service
public class AuthService {

    // 用户存储 (模拟数据库，实际应从数据库读取)
    private final Map<String, UserInfo> users = new ConcurrentHashMap<>();
    // Token存储
    private final Map<String, TokenInfo> tokens = new ConcurrentHashMap<>();

    public AuthService() {
        // 初始化默认用户
        initDefaultUsers();
    }

    private void initDefaultUsers() {
        // 超级管理员
        users.put("admin", new UserInfo(1L, "admin", "admin", "超级管理员",
            Arrays.asList("super_admin"), Arrays.asList("*")));
        // 运营经理
        users.put("operator", new UserInfo(2L, "operator", "password", "运营经理",
            Arrays.asList("operation_manager"), Arrays.asList("dashboard.*", "activity.*", "user.*")));
        // 市场专员
        users.put("marketing", new UserInfo(3L, "marketing", "password", "市场专员",
            Arrays.asList("marketing_specialist"), Arrays.asList("dashboard.view", "activity.*")));
        // 审计员
        users.put("auditor", new UserInfo(4L, "auditor", "password", "审计员",
            Arrays.asList("auditor"), Arrays.asList("audit.*", "system.config.view")));
    }

    /**
     * 用户登录
     */
    public LoginResponse login(String username, String password) {
        UserInfo user = users.get(username);
        if (user == null) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        String hashedPassword = hashPassword(password);
        if (!hashedPassword.equals(user.passwordHash)) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        // 生成Token
        String token = generateToken(user);
        Instant expiresAt = Instant.now().plus(24, ChronoUnit.HOURS);

        // 存储Token
        tokens.put(token, new TokenInfo(user.id, expiresAt));

        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setTokenType("Bearer");
        response.setExpiresIn(86400L); // 24小时
        response.setUserId(user.id);
        response.setUsername(user.username);
        response.setDisplayName(user.displayName);
        response.setRoles(user.roles);
        response.setPermissions(user.permissions);

        return response;
    }

    /**
     * 验证Token
     */
    public TokenInfo validateToken(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }

        // 移除Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        TokenInfo info = tokens.get(token);
        if (info == null) {
            return null;
        }

        // 检查是否过期
        if (info.expiresAt.isBefore(Instant.now())) {
            tokens.remove(token);
            return null;
        }

        return info;
    }

    /**
     * 登出
     */
    public void logout(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        tokens.remove(token);
    }

    /**
     * 获取用户信息
     */
    public UserInfo getUserById(Long userId) {
        for (UserInfo user : users.values()) {
            if (user.id.equals(userId)) {
                return user;
            }
        }
        return null;
    }

    private String generateToken(UserInfo user) {
        String data = user.id + ":" + user.username + ":" + Instant.now().toEpochMilli();
        return Base64.getUrlEncoder().withoutPadding().encodeToString(
            data.getBytes(StandardCharsets.UTF_8));
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }

    /**
     * 用户信息
     */
    public static class UserInfo {
        public Long id;
        public String username;
        public String passwordHash;
        public String displayName;
        public List<String> roles;
        public List<String> permissions;

        public UserInfo(Long id, String username, String passwordHash, String displayName,
                       List<String> roles, List<String> permissions) {
            this.id = id;
            this.username = username;
            this.passwordHash = passwordHash;
            this.displayName = displayName;
            this.roles = roles;
            this.permissions = permissions;
        }
    }

    /**
     * Token信息
     */
    public static class TokenInfo {
        public Long userId;
        public Instant expiresAt;

        public TokenInfo(Long userId, Instant expiresAt) {
            this.userId = userId;
            this.expiresAt = expiresAt;
        }
    }
}
