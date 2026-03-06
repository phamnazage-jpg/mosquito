package com.mosquito.project.controller;

import com.mosquito.project.dto.ApiResponse;
import com.mosquito.project.service.RewardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 奖励管理控制器
 */
@RestController
@RequestMapping("/api/rewards")
public class RewardController {

    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    /**
     * 获取奖励列表
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRewards(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String rewardType) {

        Map<String, Object> data = rewardService.getRewards(page, size, status, rewardType);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    /**
     * 获取单个奖励详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRewardById(@PathVariable Long id) {
        Map<String, Object> data = rewardService.getRewardById(id);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    /**
     * 申请奖励
     */
    @PostMapping("/apply")
    public ResponseEntity<ApiResponse<Long>> applyReward(@RequestBody Map<String, Object> request) {
        Long id = rewardService.applyReward(request);
        return ResponseEntity.ok(ApiResponse.success(id, "奖励申请已提交"));
    }

    /**
     * 审批奖励
     */
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<Void>> approveReward(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        boolean success = rewardService.approveReward(id, request);
        if (success) {
            return ResponseEntity.ok(ApiResponse.success(null, "审批完成"));
        }
        return ResponseEntity.ok(ApiResponse.error(400, "审批失败"));
    }

    /**
     * 发放奖励
     */
    @PostMapping("/{id}/grant")
    public ResponseEntity<ApiResponse<Void>> grantReward(@PathVariable Long id) {
        boolean success = rewardService.grantReward(id);
        if (success) {
            return ResponseEntity.ok(ApiResponse.success(null, "奖励发放成功"));
        }
        return ResponseEntity.ok(ApiResponse.error(400, "奖励发放失败"));
    }

    /**
     * 批量发放奖励
     */
    @SuppressWarnings("unchecked")
    @PostMapping("/batch-grant")
    public ResponseEntity<ApiResponse<Integer>> batchGrantRewards(@RequestBody Map<String, Object> request) {
        List<Long> ids = (List<Long>) request.get("ids");
        int count = rewardService.batchGrantRewards(ids);
        return ResponseEntity.ok(ApiResponse.success(count, "批量发放成功"));
    }

    /**
     * 取消奖励
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancelReward(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        String reason = request.get("reason");
        boolean success = rewardService.cancelReward(id, reason);
        if (success) {
            return ResponseEntity.ok(ApiResponse.success(null, "奖励已取消"));
        }
        return ResponseEntity.ok(ApiResponse.error(400, "取消失败"));
    }

    /**
     * 获取待审批奖励数量
     */
    @GetMapping("/pending-count")
    public ResponseEntity<ApiResponse<Long>> getPendingCount() {
        long count = rewardService.getPendingCount();
        return ResponseEntity.ok(ApiResponse.success(count));
    }

    /**
     * 奖励对账
     */
    @GetMapping("/reconcile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> reconcile(
            @RequestParam String startDate,
            @RequestParam String endDate) {

        Map<String, Object> result = rewardService.reconcile(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
}
