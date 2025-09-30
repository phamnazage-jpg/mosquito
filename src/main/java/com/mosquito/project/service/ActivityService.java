package com.mosquito.project.service;

import com.mosquito.project.domain.*;
import com.mosquito.project.dto.CreateActivityRequest;
import com.mosquito.project.dto.CreateApiKeyRequest;
import com.mosquito.project.dto.UpdateActivityRequest;
import com.mosquito.project.dto.ActivityStatsResponse;
import com.mosquito.project.dto.ActivityGraphResponse;
import com.mosquito.project.exception.ActivityNotFoundException;
import com.mosquito.project.exception.ApiKeyNotFoundException;
import com.mosquito.project.exception.FileUploadException;
import com.mosquito.project.exception.InvalidActivityDataException;
import com.mosquito.project.exception.UserNotAuthorizedForActivityException;
import org.springframework.cache.annotation.Cacheable;
import com.mosquito.project.persistence.entity.ActivityEntity;
import com.mosquito.project.persistence.repository.ActivityRepository;
import java.time.ZoneOffset;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ActivityService {

    private static final Logger log = LoggerFactory.getLogger(ActivityService.class);

    private static final long MAX_IMAGE_SIZE_BYTES = 30 * 1024 * 1024; // 30MB
    private static final List<String> SUPPORTED_IMAGE_TYPES = List.of("image/jpeg", "image/png");

    private final Map<Long, Activity> activities = new ConcurrentHashMap<>();
    private final AtomicLong activityIdCounter = new AtomicLong();

    private final Map<Long, ApiKey> apiKeys = new ConcurrentHashMap<>();
    private final AtomicLong apiKeyIdCounter = new AtomicLong();

    private final DelayProvider delayProvider;
    private final ActivityRepository activityRepository;

    public ActivityService(DelayProvider delayProvider, ActivityRepository activityRepository) {
        this.delayProvider = delayProvider;
        this.activityRepository = activityRepository;
    }

    public Activity createActivity(CreateActivityRequest request) {
        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new InvalidActivityDataException("活动结束时间不能早于开始时间。");
        }
        ActivityEntity entity = new ActivityEntity();
        entity.setName(request.getName());
        entity.setStartTimeUtc(request.getStartTime().withZoneSameInstant(ZoneOffset.UTC).toOffsetDateTime());
        entity.setEndTimeUtc(request.getEndTime().withZoneSameInstant(ZoneOffset.UTC).toOffsetDateTime());
        entity.setRewardCalculationMode("delta");
        entity.setStatus("draft");
        entity.setCreatedAt(java.time.OffsetDateTime.now(ZoneOffset.UTC));
        entity.setUpdatedAt(java.time.OffsetDateTime.now(ZoneOffset.UTC));
        entity = activityRepository.save(entity);

        Activity activity = new Activity();
        activity.setId(entity.getId());
        activity.setName(request.getName());
        activity.setStartTime(request.getStartTime());
        activity.setEndTime(request.getEndTime());
        activities.put(activity.getId(), activity);
        return activity;
    }

    public Activity updateActivity(Long id, UpdateActivityRequest request) {
        ActivityEntity entity = activityRepository.findById(id)
            .orElseThrow(() -> new ActivityNotFoundException("活动不存在。"));

        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new InvalidActivityDataException("活动结束时间不能早于开始时间。");
        }

        entity.setName(request.getName());
        entity.setStartTimeUtc(request.getStartTime().withZoneSameInstant(ZoneOffset.UTC).toOffsetDateTime());
        entity.setEndTimeUtc(request.getEndTime().withZoneSameInstant(ZoneOffset.UTC).toOffsetDateTime());
        entity.setUpdatedAt(java.time.OffsetDateTime.now(ZoneOffset.UTC));
        activityRepository.save(entity);

        Activity activity = new Activity();
        activity.setId(entity.getId());
        activity.setName(request.getName());
        activity.setStartTime(request.getStartTime());
        activity.setEndTime(request.getEndTime());
        activities.put(id, activity);
        return activity;
    }

    public Activity getActivityById(Long id) {
        ActivityEntity entity = activityRepository.findById(id)
            .orElseThrow(() -> new ActivityNotFoundException("活动不存在。"));
        Activity activity = new Activity();
        activity.setId(entity.getId());
        activity.setName(entity.getName());
        activity.setStartTime(entity.getStartTimeUtc().atZoneSameInstant(ZoneOffset.UTC));
        activity.setEndTime(entity.getEndTimeUtc().atZoneSameInstant(ZoneOffset.UTC));
        return activity;
    }

    public List<Activity> getAllActivities() {
        List<Activity> result = new ArrayList<>();
        for (ActivityEntity e : activityRepository.findAll()) {
            Activity a = new Activity();
            a.setId(e.getId());
            a.setName(e.getName());
            a.setStartTime(e.getStartTimeUtc().atZoneSameInstant(ZoneOffset.UTC));
            a.setEndTime(e.getEndTimeUtc().atZoneSameInstant(ZoneOffset.UTC));
            result.add(a);
        }
        return result;
    }

    public String generateApiKey(CreateApiKeyRequest request) {
        if (!activities.containsKey(request.getActivityId())) {
            throw new ActivityNotFoundException("关联的活动不存在。");
        }

        String rawApiKey = UUID.randomUUID().toString();
        byte[] salt = generateSalt();
        String keyHash = hashApiKey(rawApiKey, salt);

        ApiKey apiKey = new ApiKey();
        apiKey.setId(apiKeyIdCounter.incrementAndGet());
        apiKey.setActivityId(request.getActivityId());
        apiKey.setName(request.getName());
        apiKey.setSalt(Base64.getEncoder().encodeToString(salt));
        apiKey.setKeyHash(keyHash);

        apiKeys.put(apiKey.getId(), apiKey);

        return rawApiKey;
    }

    private byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return salt;
    }

    private String hashApiKey(String apiKey, byte[] salt) {
        // Strengthen hashing using PBKDF2WithHmacSHA256
        try {
            javax.crypto.SecretKeyFactory skf = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            javax.crypto.spec.PBEKeySpec spec = new javax.crypto.spec.PBEKeySpec(
                apiKey.toCharArray(), salt, 185000, 256
            );
            byte[] derived = skf.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(derived);
        } catch (Exception e) {
            throw new RuntimeException("无法创建API密钥哈希", e);
        }
    }

    public void accessActivity(Activity activity, User user) {
        Set<Long> targetUserIds = activity.getTargetUserIds();
        if (targetUserIds != null && !targetUserIds.isEmpty() && !targetUserIds.contains(user.getId())) {
            throw new UserNotAuthorizedForActivityException("该活动仅对部分用户开放");
        }
    }

    public void uploadCustomizationImage(Long activityId, MultipartFile imageFile) {
        if (imageFile.getSize() > MAX_IMAGE_SIZE_BYTES) {
            throw new FileUploadException("暂不支持，请重新上传");
        }

        String contentType = imageFile.getContentType();
        if (contentType == null || !SUPPORTED_IMAGE_TYPES.contains(contentType)) {
            throw new FileUploadException("暂不支持，请重新上传");
        }
    }

    public Reward calculateReward(Activity activity, int userInviteCount) {
        if (activity.getRewardTiers() == null || activity.getRewardTiers().isEmpty()) {
            return new Reward(0);
        }

        List<RewardTier> achievedTiers = activity.getRewardTiers().stream()
            .filter(tier -> userInviteCount >= tier.getThreshold())
            .sorted(Comparator.comparingInt(RewardTier::getThreshold))
            .toList();

        if (achievedTiers.isEmpty()) {
            return new Reward(0);
        }

        RewardTier highestAchievedTier = achievedTiers.get(achievedTiers.size() - 1);

        if (activity.getRewardMode() == RewardMode.CUMULATIVE) {
            return highestAchievedTier.getReward();
        } else { // DIFFERENTIAL mode
            int highestTierIndex = achievedTiers.size() - 1;
            int previousTierPoints = (highestTierIndex > 0)
                ? achievedTiers.get(highestTierIndex - 1).getReward().getPoints()
                : 0;
            int currentTierPoints = highestAchievedTier.getReward().getPoints();
            return new Reward(currentTierPoints - previousTierPoints);
        }
    }

    public Reward calculateMultiLevelReward(Activity activity, Reward originalReward, int level) {
        if (activity.getMultiLevelRewardRules() == null) {
            return new Reward(0);
        }

        return activity.getMultiLevelRewardRules().stream()
            .filter(rule -> rule.getLevel() == level)
            .findFirst()
            .map(rule -> {
                BigDecimal originalPoints = new BigDecimal(originalReward.getPoints());
                BigDecimal calculatedPoints = originalPoints.multiply(rule.getDecayCoefficient());
                return new Reward(calculatedPoints.setScale(0, RoundingMode.HALF_UP).intValue());
            })
            .orElse(new Reward(0));
    }

    public void createReward(Reward reward, boolean skipValidation) {
        if (reward.getRewardType() == RewardType.COUPON && !skipValidation) {
            boolean isValidCouponBatchId = false; 
            if (!isValidCouponBatchId) {
                throw new InvalidActivityDataException("优惠券批次ID无效。");
            }
        }
    }

    public void revokeApiKey(Long id) {
        if (apiKeys.remove(id) == null) {
            throw new ApiKeyNotFoundException("API密钥不存在。");
        }
    }

    @Cacheable(value = "leaderboards", key = "#activityId")
    public List<LeaderboardEntry> getLeaderboard(Long activityId) {
        if (!activityRepository.existsById(activityId)) {
            throw new ActivityNotFoundException("活动不存在。");
        }
        // Simulate fetching and ranking data
        log.info("正在为活动ID {} 生成排行榜...", activityId);
        try {
            delayProvider.delayMillis(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return List.of(
            new LeaderboardEntry(1L, "用户A", 1500),
            new LeaderboardEntry(2L, "用户B", 1200),
            new LeaderboardEntry(3L, "用户C", 990)
        );
    }

    public ActivityStatsResponse getActivityStats(Long activityId) {
        if (!activityRepository.existsById(activityId)) {
            throw new ActivityNotFoundException("活动不存在。");
        }

        // Mock data
        List<ActivityStatsResponse.DailyStats> dailyStats = List.of(
            new ActivityStatsResponse.DailyStats("2025-09-28", 100, 50),
            new ActivityStatsResponse.DailyStats("2025-09-29", 120, 60)
        );

        return new ActivityStatsResponse(220, 110, dailyStats);
    }

    public ActivityGraphResponse getActivityGraph(Long activityId) {
        if (!activityRepository.existsById(activityId)) {
            throw new ActivityNotFoundException("活动不存在。");
        }

        // Mock data
        List<ActivityGraphResponse.Node> nodes = List.of(
            new ActivityGraphResponse.Node("1", "User A"),
            new ActivityGraphResponse.Node("2", "User B"),
            new ActivityGraphResponse.Node("3", "User C")
        );

        List<ActivityGraphResponse.Edge> edges = List.of(
            new ActivityGraphResponse.Edge("1", "2"),
            new ActivityGraphResponse.Edge("1", "3")
        );

        return new ActivityGraphResponse(nodes, edges);
    }
}
