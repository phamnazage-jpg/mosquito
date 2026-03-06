package com.mosquito.project.service;

import com.mosquito.project.persistence.entity.UserRewardEntity;
import com.mosquito.project.persistence.repository.UserRewardRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 奖励管理服务
 */
@Service
public class RewardService {

    private final UserRewardRepository userRewardRepository;

    public RewardService(UserRewardRepository userRewardRepository) {
        this.userRewardRepository = userRewardRepository;
    }

    /**
     * 获取奖励列表
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getRewards(Integer page, Integer size, String status, String rewardType) {
        int pageNum = page != null && page > 0 ? page - 1 : 0;
        int pageSize = size != null && size > 0 ? size : 10;
        Pageable pageable = PageRequest.of(pageNum, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<UserRewardEntity> rewardPage;
        if (status != null && !status.isEmpty()) {
            rewardPage = userRewardRepository.findByStatus(status, pageable);
        } else if (rewardType != null && !rewardType.isEmpty()) {
            rewardPage = userRewardRepository.findByType(rewardType, pageable);
        } else {
            rewardPage = userRewardRepository.findAll(pageable);
        }

        List<Map<String, Object>> rewards = rewardPage.getContent().stream()
                .map(this::convertToMap)
                .toList();

        Map<String, Object> result = new HashMap<>();
        result.put("data", rewards);
        result.put("total", rewardPage.getTotalElements());
        result.put("page", pageNum + 1);
        result.put("size", pageSize);
        result.put("totalPages", rewardPage.getTotalPages());

        return result;
    }

    /**
     * 获取奖励详情
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getRewardById(Long id) {
        return userRewardRepository.findById(id)
                .map(this::convertToMap)
                .orElse(null);
    }

    /**
     * 申请奖励
     */
    @Transactional
    public Long applyReward(Map<String, Object> request) {
        UserRewardEntity reward = new UserRewardEntity();
        reward.setActivityId(getLongValue(request, "activityId"));
        reward.setUserId(getLongValue(request, "userId"));
        reward.setType(getStringValue(request, "type", "POINTS"));
        reward.setPoints(getIntValue(request, "points", 0));
        reward.setStatus("PENDING");
        reward.setCreatedAt(OffsetDateTime.now(ZoneOffset.ofHours(8)));

        UserRewardEntity saved = userRewardRepository.save(reward);
        return saved.getId();
    }

    /**
     * 审批奖励
     */
    @Transactional
    public boolean approveReward(Long id, Map<String, Object> request) {
        return userRewardRepository.findById(id)
                .map(reward -> {
                    String action = getStringValue(request, "action", "approve");
                    if ("approve".equals(action)) {
                        reward.setStatus("APPROVED");
                    } else {
                        reward.setStatus("REJECTED");
                    }
                    userRewardRepository.save(reward);
                    return true;
                })
                .orElse(false);
    }

    /**
     * 发放奖励
     */
    @Transactional
    public boolean grantReward(Long id) {
        return userRewardRepository.findById(id)
                .map(reward -> {
                    if (!"APPROVED".equals(reward.getStatus())) {
                        return false;
                    }
                    reward.setStatus("GRANTED");
                    userRewardRepository.save(reward);
                    return true;
                })
                .orElse(false);
    }

    /**
     * 批量发放奖励
     */
    @Transactional
    public int batchGrantRewards(List<Long> ids) {
        int count = 0;
        for (Long id : ids) {
            if (grantReward(id)) {
                count++;
            }
        }
        return count;
    }

    /**
     * 取消奖励
     */
    @Transactional
    public boolean cancelReward(Long id, String reason) {
        return userRewardRepository.findById(id)
                .map(reward -> {
                    reward.setStatus("CANCELLED");
                    userRewardRepository.save(reward);
                    return true;
                })
                .orElse(false);
    }

    /**
     * 获取待审批奖励数量
     */
    @Transactional(readOnly = true)
    public long getPendingCount() {
        return userRewardRepository.countByStatus("PENDING");
    }

    /**
     * 奖励对账
     */
    @Transactional(readOnly = true)
    public Map<String, Object> reconcile(String startDate, String endDate) {
        long totalCount = userRewardRepository.count();
        long approvedCount = userRewardRepository.countByStatus("APPROVED");
        long grantedCount = userRewardRepository.countByStatus("GRANTED");
        long rejectedCount = userRewardRepository.countByStatus("REJECTED");
        long cancelledCount = userRewardRepository.countByStatus("CANCELLED");

        Long totalPoints = userRewardRepository.sumPointsByStatus("GRANTED");
        Long pendingPoints = userRewardRepository.sumPointsByStatus("APPROVED");

        Map<String, Object> result = new HashMap<>();
        result.put("totalAmount", totalPoints != null ? totalPoints : 0);
        result.put("totalCount", totalCount);
        result.put("successCount", grantedCount);
        result.put("failCount", rejectedCount + cancelledCount);
        result.put("pendingCount", approvedCount);
        result.put("pendingAmount", pendingPoints != null ? pendingPoints : 0);

        return result;
    }

    private Map<String, Object> convertToMap(UserRewardEntity reward) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", reward.getId());
        map.put("activityId", reward.getActivityId());
        map.put("userId", reward.getUserId());
        map.put("type", reward.getType());
        map.put("points", reward.getPoints());
        map.put("status", reward.getStatus());
        map.put("createdAt", reward.getCreatedAt() != null ? reward.getCreatedAt().toString() : null);
        return map;
    }

    private Long getLongValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return Long.parseLong(value.toString());
    }

    private Integer getIntValue(Map<String, Object> map, String key, int defaultValue) {
        Object value = map.get(key);
        if (value == null) return defaultValue;
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return Integer.parseInt(value.toString());
    }

    private String getStringValue(Map<String, Object> map, String key, String defaultValue) {
        Object value = map.get(key);
        return value != null ? value.toString() : defaultValue;
    }
}
