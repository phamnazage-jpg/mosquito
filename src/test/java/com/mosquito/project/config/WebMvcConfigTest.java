package com.mosquito.project.config;

import com.mosquito.project.persistence.repository.ApiKeyRepository;
import com.mosquito.project.security.UserIntrospectionService;
import com.mosquito.project.web.ApiKeyAuthInterceptor;
import com.mosquito.project.web.ApiResponseWrapperInterceptor;
import com.mosquito.project.web.UserAuthInterceptor;
import com.mosquito.project.web.PermissionInterceptor;
import com.mosquito.project.permission.PermissionCheckService;
import com.mosquito.project.service.AuditService;
import com.mosquito.project.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.handler.MappedInterceptor;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.data.redis.core.StringRedisTemplate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class WebMvcConfigTest {

    @Test
    @DisplayName("/api/v1/me 需要 API Key + 用户态鉴权")
    void shouldProtectMeEndpoints_withApiKeyAndUserAuth() {
        ApiKeyRepository apiKeyRepository = mock(ApiKeyRepository.class);
        MockEnvironment environment = new MockEnvironment();
        ApiResponseWrapperInterceptor responseWrapperInterceptor = new ApiResponseWrapperInterceptor();
        UserIntrospectionService introspectionService = new UserIntrospectionService(
            new RestTemplateBuilder(),
            new AppConfig(),
            Optional.empty()
        );

        AppConfig appConfig = new AppConfig();
        PermissionCheckService permissionCheckService = mock(PermissionCheckService.class);
        AuditService auditService = mock(AuditService.class);
        AuthService authService = new AuthService();
        ApiKeyAuthInterceptor apiKeyAuthInterceptor = mock(ApiKeyAuthInterceptor.class);
        UserAuthInterceptor userAuthInterceptor = mock(UserAuthInterceptor.class);

        WebMvcConfig config = new WebMvcConfig(
            apiKeyRepository,
            environment,
            Optional.<StringRedisTemplate>empty(),
            responseWrapperInterceptor,
            introspectionService,
            appConfig,
            permissionCheckService,
            auditService,
            authService,
            apiKeyAuthInterceptor,
            userAuthInterceptor
        );

        TestInterceptorRegistry registry = new TestInterceptorRegistry();
        config.addInterceptors(registry);

        List<MappedInterceptor> mappedInterceptors = registry.getMappedInterceptors();
        MappedInterceptor apiKeyInterceptor = findMapped(mappedInterceptors, ApiKeyAuthInterceptor.class);
        MappedInterceptor userAuthMappedInterceptor = findMapped(mappedInterceptors, UserAuthInterceptor.class);
        MappedInterceptor permissionInterceptor = findMapped(mappedInterceptors, PermissionInterceptor.class);

        assertNotNull(apiKeyInterceptor);
        assertNotNull(userAuthMappedInterceptor);
        assertNotNull(permissionInterceptor);
        // API Key拦截器只保护外部用户端API
        assertTrue(containsPattern(apiKeyInterceptor.getPathPatterns(), "/api/v1/callback/**"));
        assertTrue(containsPattern(apiKeyInterceptor.getPathPatterns(), "/api/v1/share/**"));
        // 用户认证拦截器保护用户端和管理后台API
        assertTrue(containsPattern(userAuthMappedInterceptor.getPathPatterns(), "/api/v1/me/**"));
        assertTrue(containsPattern(userAuthMappedInterceptor.getPathPatterns(), "/api/v1/activities/**"));
        assertTrue(containsPattern(userAuthMappedInterceptor.getPathPatterns(), "/api/v1/keys/**"));
        assertTrue(containsPattern(userAuthMappedInterceptor.getPathPatterns(), "/api/v1/share/**"));
        // 管理后台API
        assertTrue(containsPattern(userAuthMappedInterceptor.getPathPatterns(), "/api/v1/roles/**"));
        assertTrue(containsPattern(userAuthMappedInterceptor.getPathPatterns(), "/api/v1/departments/**"));
        assertTrue(containsPattern(userAuthMappedInterceptor.getPathPatterns(), "/api/v1/approval/**"));
        // 权限拦截器
        assertTrue(containsPattern(permissionInterceptor.getPathPatterns(), "/api/v1/roles/**"));
        assertTrue(containsPattern(permissionInterceptor.getPathPatterns(), "/api/v1/permissions/**"));
    }

    private static MappedInterceptor findMapped(List<MappedInterceptor> interceptors, Class<?> type) {
        return interceptors.stream()
            .filter(interceptor -> type.isInstance(interceptor.getInterceptor()))
            .findFirst()
            .orElse(null);
    }

    private static boolean containsPattern(String[] patterns, String expected) {
        if (patterns == null) {
            return false;
        }
        return Arrays.asList(patterns).contains(expected);
    }

    private static class TestInterceptorRegistry extends InterceptorRegistry {
        List<MappedInterceptor> getMappedInterceptors() {
            return super.getInterceptors().stream()
                .filter(interceptor -> interceptor instanceof MappedInterceptor)
                .map(interceptor -> (MappedInterceptor) interceptor)
                .toList();
        }
    }
}
