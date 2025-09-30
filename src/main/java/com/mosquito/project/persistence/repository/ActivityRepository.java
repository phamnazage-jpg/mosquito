package com.mosquito.project.persistence.repository;

import com.mosquito.project.persistence.entity.ActivityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityRepository extends JpaRepository<ActivityEntity, Long> {
}

