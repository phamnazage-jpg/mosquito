package com.mosquito.project.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 批量操作请求DTO
 */
@Data
public class BatchOperationRequest {

    @NotEmpty(message = "活动ID列表不能为空")
    @Size(min = 1, max = 100, message = "批量操作最多支持100个活动")
    private List<Long> activityIds;

    /**
     * 操作类型
     */
    private String operation;
}
