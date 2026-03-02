package com.mosquito.project.persistence.repository;

import com.mosquito.project.persistence.entity.ProcessedCallbackEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedCallbackRepository extends JpaRepository<ProcessedCallbackEntity, String> {
}

