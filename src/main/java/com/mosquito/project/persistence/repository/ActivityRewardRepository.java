package com.mosquito.project.persistence.repository;

import com.mosquito.project.persistence.entity.ActivityRewardEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityRewardRepository extends JpaRepository<ActivityRewardEntity, Long> {
    List<ActivityRewardEntity> findByActivityIdOrderByInviteThresholdAsc(Long activityId);
}

