package com.mosquito.project.persistence.repository;

import com.mosquito.project.persistence.entity.UserRewardEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRewardRepository extends JpaRepository<UserRewardEntity, Long> {
    List<UserRewardEntity> findByActivityIdAndUserIdOrderByCreatedAtDesc(Long activityId, Long userId);

    Page<UserRewardEntity> findByStatus(String status, Pageable pageable);

    Page<UserRewardEntity> findByType(String type, Pageable pageable);

    @Query("SELECT COUNT(r) FROM UserRewardEntity r WHERE r.status = :status")
    long countByStatus(@Param("status") String status);

    @Query("SELECT SUM(r.points) FROM UserRewardEntity r WHERE r.status = :status")
    Long sumPointsByStatus(@Param("status") String status);

    Page<UserRewardEntity> findByUserId(Long userId, Pageable pageable);
}

