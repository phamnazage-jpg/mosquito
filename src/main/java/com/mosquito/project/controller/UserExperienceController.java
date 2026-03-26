package com.mosquito.project.controller;

import com.mosquito.project.dto.ShortenResponse;
import com.mosquito.project.dto.ApiResponse;
import com.mosquito.project.persistence.entity.UserInviteEntity;
import com.mosquito.project.service.ShortLinkService;
import com.mosquito.project.service.PosterRenderService;
import com.mosquito.project.service.ShareConfigService;
import com.mosquito.project.service.ActivityService;
import com.mosquito.project.persistence.repository.UserInviteRepository;
import com.mosquito.project.persistence.repository.ActivityRepository;
import com.mosquito.project.persistence.entity.ActivityEntity;
import com.mosquito.project.domain.Activity;
import com.mosquito.project.domain.User;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/me")
public class UserExperienceController {

    private static final Logger log = LoggerFactory.getLogger(UserExperienceController.class);

    private final ShortLinkService shortLinkService;
    private final UserInviteRepository userInviteRepository;
    private final PosterRenderService posterRenderService;
    private final ShareConfigService shareConfigService;
    private final ActivityService activityService;
    private final ActivityRepository activityRepository;
    private final com.mosquito.project.persistence.repository.UserRewardRepository userRewardRepository;

    public UserExperienceController(ShortLinkService shortLinkService, UserInviteRepository userInviteRepository,
                                    PosterRenderService posterRenderService, ShareConfigService shareConfigService,
                                    ActivityService activityService,
                                    ActivityRepository activityRepository,
                                    com.mosquito.project.persistence.repository.UserRewardRepository userRewardRepository) {
        this.shortLinkService = shortLinkService;
        this.userInviteRepository = userInviteRepository;
        this.posterRenderService = posterRenderService;
        this.shareConfigService = shareConfigService;
        this.activityService = activityService;
        this.activityRepository = activityRepository;
        this.userRewardRepository = userRewardRepository;
    }

    /**
     * 校验用户是否有权访问目标用户群活动
     * 若活动配置了目标用户群但用户不在其中，抛出异常
     */
    private void validateTargetUserAccess(Long activityId, Long userId) {
        Activity activity = activityService.getActivityById(activityId);
        if (activity != null) {
            User user = new User(userId, null);
            activityService.accessActivity(activity, user);
        }
    }

    /**
     * 获取当前登录用户ID
     * 优先从token中获取，若无则返回null（用于SDK兼容场景的降级判断）
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        if (userIdObj instanceof Long) {
            return (Long) userIdObj;
        } else if (userIdObj instanceof Integer) {
            return ((Integer) userIdObj).longValue();
        }
        return null;
    }

    /**
     * 获取活动列表（用户态）
     * 不需要管理员权限，返回所有进行中的活动
     * 用于H5用户端获取活动上下文
     */
    @GetMapping("/activities")
    public ResponseEntity<ApiResponse<List<ActivitySummaryDto>>> getActivities(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size) {
        int p = Math.max(0, page);
        int s = Math.max(1, Math.min(size, 100));
        var pageable = org.springframework.data.domain.PageRequest.of(p, s,
            org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt"));
        var entityPage = activityRepository.findByStatus("RUNNING", pageable);

        List<ActivitySummaryDto> list = entityPage.getContent().stream()
            .map(e -> new ActivitySummaryDto(
                e.getId(),
                e.getName(),
                e.getStartTimeUtc() != null ? e.getStartTimeUtc().toInstant().atZone(ZoneId.systemDefault()).toString() : null,
                e.getEndTimeUtc() != null ? e.getEndTimeUtc().toInstant().atZone(ZoneId.systemDefault()).toString() : null
            ))
            .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(list));
    }

    public static class ActivitySummaryDto {
        private Long id;
        private String name;
        private String startTime;
        private String endTime;

        public ActivitySummaryDto(Long id, String name, String startTime, String endTime) {
            this.id = id;
            this.name = name;
            this.startTime = startTime;
            this.endTime = endTime;
        }

        public Long getId() { return id; }
        public String getName() { return name; }
        public String getStartTime() { return startTime; }
        public String getEndTime() { return endTime; }
    }

    @GetMapping("/invitation-info")
    public ResponseEntity<ApiResponse<ShortenResponse>> getInvitationInfo(
        @RequestParam Long activityId,
        @RequestParam(required = false) Long userIdParam,
        @RequestParam(required = false, defaultValue = "default") String template,
        HttpServletRequest request
    ) {
        // 必须使用token中的用户ID，禁止参数降级
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(401, "无法获取用户身份"));
        }

        // 校验目标用户群访问权限
        validateTargetUserAccess(activityId, userId);

        String shareUrl = shareConfigService.buildShareUrl(activityId, userId, template, null);
        var e = shortLinkService.create(shareUrl);
        ShortenResponse payload = new ShortenResponse(e.getCode(), "/r/" + e.getCode(), e.getOriginalUrl(), e.getTrackingId());
        return ResponseEntity.ok(ApiResponse.success(payload));
    }

    /**
     * SDK兼容接口：share-url
     * 与 invitation-info 等效，支持SDK调用
     */
    @GetMapping("/share-url")
    public ResponseEntity<ApiResponse<ShortenResponse>> getShareUrl(
        @RequestParam Long activityId,
        @RequestParam(required = false) Long userIdParam,
        @RequestParam(required = false, defaultValue = "default") String template,
        HttpServletRequest request
    ) {
        // 复用 invitation-info 的逻辑
        return getInvitationInfo(activityId, userIdParam, template, request);
    }

    @GetMapping("/share-meta")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getShareMeta(
        @RequestParam Long activityId,
        @RequestParam(required = false) Long userIdParam,
        @RequestParam(required = false, defaultValue = "default") String template,
        HttpServletRequest request
    ) {
        // 必须使用token中的用户ID，禁止参数降级
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(401, "无法获取用户身份"));
        }

        // 校验目标用户群访问权限
        validateTargetUserAccess(activityId, userId);

        Map<String, Object> meta = shareConfigService.getShareMeta(activityId, userId, template);
        return ResponseEntity.ok(ApiResponse.success(meta));
    }

    @GetMapping("/invited-friends")
    public ResponseEntity<ApiResponse<List<FriendDto>>> getInvitedFriends(
        @RequestParam Long activityId,
        @RequestParam(required = false) Long userIdParam,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        HttpServletRequest request
    ) {
        // 必须使用token中的用户ID，禁止参数降级
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(401, "无法获取用户身份"));
        }

        List<UserInviteEntity> all = userInviteRepository.findByActivityIdAndInviterUserId(activityId, userId);
        int from = Math.max(0, page * Math.max(1, size));
        if (from >= all.size()) {
            return ResponseEntity.ok(ApiResponse.success(List.of()));
        }
        int to = Math.min(all.size(), from + size);
        List<FriendDto> result = all.subList(from, to).stream()
            .map(e -> new FriendDto("用户" + e.getInviteeUserId(), maskPhone("1380000" + String.format("%04d", e.getInviteeUserId() % 10000)), e.getStatus()))
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping(value = "/poster/image", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getPosterImage(
        @RequestParam Long activityId,
        @RequestParam(required = false) Long userIdParam,
        @RequestParam(required = false, defaultValue = "default") String template,
        HttpServletRequest request
    ) {
        // 优先使用token中的用户ID，防止越权
        Long userId = getCurrentUserId(request);
        // 如果token中没有用户ID，才使用请求参数（SDK兼容场景）
        if (userId == null) {
            userId = userIdParam;
        }
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // 校验目标用户群访问权限
        validateTargetUserAccess(activityId, userId);

        try {
            byte[] image = posterRenderService.renderPoster(activityId, userId, template);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            headers.setCacheControl("max-age=3600");
            return new ResponseEntity<>(image, headers, HttpStatus.OK);
        } catch (Exception ex) {
            log.error("Failed to generate poster image", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping(value = "/poster/html", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> getPosterHtml(
        @RequestParam Long activityId,
        @RequestParam(required = false) Long userIdParam,
        @RequestParam(required = false, defaultValue = "default") String template,
        HttpServletRequest request
    ) {
        // 优先使用token中的用户ID，防止越权
        Long userId = getCurrentUserId(request);
        // 如果token中没有用户ID，才使用请求参数（SDK兼容场景）
        if (userId == null) {
            userId = userIdParam;
        }
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // 校验目标用户群访问权限
        validateTargetUserAccess(activityId, userId);

        try {
            String html = posterRenderService.renderPosterHtml(activityId, userId, template);
            return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .header("Cache-Control", "max-age=3600")
                .body(html);
        } catch (Exception ex) {
            log.error("Failed to generate poster HTML", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping(value = "/poster/config")
    public ResponseEntity<ApiResponse<PosterConfigDto>> getPosterConfig(
        @RequestParam(required = false, defaultValue = "default") String template
    ) {
        PosterConfigDto config = new PosterConfigDto();
        config.setTemplate(template);
        config.setImageUrl("/api/v1/me/poster/image?activityId={activityId}&userId={userId}&template=" + template);
        config.setHtmlUrl("/api/v1/me/poster/html?activityId={activityId}&userId={userId}&template=" + template);
        return ResponseEntity.ok(ApiResponse.success(config));
    }

    @GetMapping("/rewards")
    public ResponseEntity<ApiResponse<List<RewardDto>>> getRewards(
        @RequestParam Long activityId,
        @RequestParam(required = false) Long userIdParam,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        HttpServletRequest request
    ) {
        // 优先使用token中的用户ID，防止越权
        Long userId = getCurrentUserId(request);
        // 如果token中没有用户ID，才使用请求参数（SDK兼容场景）
        if (userId == null) {
            userId = userIdParam;
        }
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(401, "无法获取用户身份"));
        }

        var all = userRewardRepository.findByActivityIdAndUserIdOrderByCreatedAtDesc(activityId, userId);
        int from = Math.max(0, page * Math.max(1, size));
        if (from >= all.size()) {
            return ResponseEntity.ok(ApiResponse.success(java.util.List.of()));
        }
        int to = Math.min(all.size(), from + size);
        var list = all.subList(from, to).stream()
            .map(e -> new RewardDto(e.getType(), e.getPoints(), e.getCreatedAt().toString()))
            .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    public static class FriendDto {
        private String nickname;
        private String maskedPhone;
        private String status;

        public FriendDto(String nickname, String maskedPhone, String status) {
            this.nickname = nickname;
            this.maskedPhone = maskedPhone;
            this.status = status;
        }
        public String getNickname() { return nickname; }
        public String getMaskedPhone() { return maskedPhone; }
        public String getStatus() { return status; }
    }

    public static class RewardDto {
        private String type;
        private int points;
        private String createdAt;

        public RewardDto(String type, int points, String createdAt) {
            this.type = type;
            this.points = points;
            this.createdAt = createdAt;
        }
        public String getType() { return type; }
        public int getPoints() { return points; }
        public String getCreatedAt() { return createdAt; }
    }

    public static class PosterConfigDto {
        private String template;
        private String imageUrl;
        private String htmlUrl;

        public String getTemplate() { return template; }
        public void setTemplate(String template) { this.template = template; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public String getHtmlUrl() { return htmlUrl; }
        public void setHtmlUrl(String htmlUrl) { this.htmlUrl = htmlUrl; }
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) return "**********";
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
