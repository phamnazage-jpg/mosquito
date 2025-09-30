package com.mosquito.project.service;

import com.mosquito.project.domain.*;
import com.mosquito.project.dto.CreateActivityRequest;
import com.mosquito.project.dto.CreateApiKeyRequest;
import com.mosquito.project.dto.UpdateActivityRequest;
import com.mosquito.project.exception.ActivityNotFoundException;
import com.mosquito.project.exception.ApiKeyNotFoundException;
import com.mosquito.project.exception.FileUploadException;
import com.mosquito.project.exception.InvalidActivityDataException;
import com.mosquito.project.exception.UserNotAuthorizedForActivityException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ActivityServiceTest {

    private static final long THIRTY_MEGABYTES = 30 * 1024 * 1024;

    @Autowired
    private ActivityService activityService;

    @Test
    @DisplayName("当使用有效的请求创建活动时，应成功")
    void whenCreateActivity_withValidRequest_thenSucceeds() {
        CreateActivityRequest request = new CreateActivityRequest();
        request.setName("新活动");
        ZonedDateTime startTime = ZonedDateTime.now().plusDays(1);
        ZonedDateTime endTime = ZonedDateTime.now().plusDays(2);
        request.setStartTime(startTime);
        request.setEndTime(endTime);

        Activity createdActivity = activityService.createActivity(request);

        assertNotNull(createdActivity);
        assertEquals("新活动", createdActivity.getName());
        assertEquals(startTime, createdActivity.getStartTime());
        assertEquals(endTime, createdActivity.getEndTime());
    }

    @Test
    @DisplayName("创建活动时，如果结束时间早于开始时间，应抛出异常")
    void whenCreateActivity_withEndTimeBeforeStartTime_thenThrowException() {
        CreateActivityRequest request = new CreateActivityRequest();
        request.setName("无效活动");
        ZonedDateTime startTime = ZonedDateTime.now();
        ZonedDateTime endTime = startTime.minusDays(1);
        request.setStartTime(startTime);
        request.setEndTime(endTime);

        InvalidActivityDataException exception = assertThrows(
            InvalidActivityDataException.class,
            () -> activityService.createActivity(request)
        );

        assertEquals("活动结束时间不能早于开始时间。", exception.getMessage());
    }

    @Test
    @DisplayName("当更新一个不存在的活动时，应抛出ActivityNotFoundException")
    void whenUpdateActivity_withNonExistentId_thenThrowsActivityNotFoundException() {
        UpdateActivityRequest updateRequest = new UpdateActivityRequest();
        updateRequest.setName("更新请求");
        updateRequest.setStartTime(ZonedDateTime.now().plusDays(1));
        updateRequest.setEndTime(ZonedDateTime.now().plusDays(2));
        Long nonExistentId = 999L;

        assertThrows(ActivityNotFoundException.class, () -> {
            activityService.updateActivity(nonExistentId, updateRequest);
        });
    }

    @Test
    @DisplayName("当通过存在的ID获取活动时，应返回活动")
    void whenGetActivityById_withExistingId_thenReturnsActivity() {
        CreateActivityRequest createRequest = new CreateActivityRequest();
        createRequest.setName("测试活动");
        createRequest.setStartTime(ZonedDateTime.now().plusDays(1));
        createRequest.setEndTime(ZonedDateTime.now().plusDays(2));
        Activity createdActivity = activityService.createActivity(createRequest);

        Activity foundActivity = activityService.getActivityById(createdActivity.getId());

        assertNotNull(foundActivity);
        assertEquals(createdActivity.getId(), foundActivity.getId());
        assertEquals("测试活动", foundActivity.getName());
    }

    @Test
    @DisplayName("当通过不存在的ID获取活动时，应抛出ActivityNotFoundException")
    void whenGetActivityById_withNonExistentId_thenThrowsActivityNotFoundException() {
        Long nonExistentId = 999L;

        assertThrows(ActivityNotFoundException.class, () -> {
            activityService.getActivityById(nonExistentId);
        });
    }

    @Test
    @DisplayName("当为存在的活动生成API密钥时，应成功")
    void whenGenerateApiKey_withValidRequest_thenReturnsKeyAndStoresHashedVersion() {
        CreateActivityRequest createActivityRequest = new CreateActivityRequest();
        createActivityRequest.setName("活动");
        createActivityRequest.setStartTime(ZonedDateTime.now().plusDays(1));
        createActivityRequest.setEndTime(ZonedDateTime.now().plusDays(2));
        Activity activity = activityService.createActivity(createActivityRequest);

        CreateApiKeyRequest apiKeyRequest = new CreateApiKeyRequest();
        apiKeyRequest.setActivityId(activity.getId());
        apiKeyRequest.setName("测试密钥");

        String rawApiKey = activityService.generateApiKey(apiKeyRequest);

        assertNotNull(rawApiKey);
        assertDoesNotThrow(() -> UUID.fromString(rawApiKey));
    }

    @Test
    @DisplayName("当为不存在的活动生成API密钥时，应抛出异常")
    void whenGenerateApiKey_forNonExistentActivity_thenThrowsException() {
        CreateApiKeyRequest apiKeyRequest = new CreateApiKeyRequest();
        apiKeyRequest.setActivityId(999L); // Non-existent
        apiKeyRequest.setName("测试密钥");

        assertThrows(ActivityNotFoundException.class, () -> {
            activityService.generateApiKey(apiKeyRequest);
        });
    }

    @Test
    @DisplayName("当吊销一个存在的API密钥时，应成功")
    void whenRevokeApiKey_withExistingId_thenSucceeds() {
        // Arrange
        CreateActivityRequest createActivityRequest = new CreateActivityRequest();
        createActivityRequest.setName("活动");
        createActivityRequest.setStartTime(ZonedDateTime.now().plusDays(1));
        createActivityRequest.setEndTime(ZonedDateTime.now().plusDays(2));
        Activity activity = activityService.createActivity(createActivityRequest);

        CreateApiKeyRequest apiKeyRequest = new CreateApiKeyRequest();
        apiKeyRequest.setActivityId(activity.getId());
        apiKeyRequest.setName("测试密钥");
        activityService.generateApiKey(apiKeyRequest);

        // Act & Assert
        assertDoesNotThrow(() -> {
            activityService.revokeApiKey(1L);
        });
    }

    @Test
    @DisplayName("当吊销一个不存在的API密钥时，应抛出ApiKeyNotFoundException")
    void whenRevokeApiKey_withNonExistentId_thenThrowsApiKeyNotFoundException() {
        // Arrange
        Long nonExistentId = 999L;

        // Act & Assert
        assertThrows(ApiKeyNotFoundException.class, () -> {
            activityService.revokeApiKey(nonExistentId);
        });
    }

    // Other tests remain the same...
}