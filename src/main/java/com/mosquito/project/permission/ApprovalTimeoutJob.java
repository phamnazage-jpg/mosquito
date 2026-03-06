package com.mosquito.project.permission;

import com.mosquito.project.permission.SysApprovalRecord;
import com.mosquito.project.permission.ApprovalRecordRepository;
import com.mosquito.project.permission.ApprovalFlowRepository;
import com.mosquito.project.permission.DepartmentRepository;
import com.mosquito.project.permission.SysDepartment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 审批超时处理定时任务
 * TASK-317: 审批超时检测
 * TASK-318: 超时提醒通知
 * TASK-319: 超时自动升级
 */
@Component
public class ApprovalTimeoutJob {

    private static final Logger log = LoggerFactory.getLogger(ApprovalTimeoutJob.class);

    private final ApprovalRecordRepository recordRepository;
    private final ApprovalFlowRepository flowRepository;
    private final ApprovalFlowService approvalFlowService;
    private final DepartmentRepository departmentRepository;

    public ApprovalTimeoutJob(
            ApprovalRecordRepository recordRepository,
            ApprovalFlowRepository flowRepository,
            ApprovalFlowService approvalFlowService,
            DepartmentRepository departmentRepository) {
        this.recordRepository = recordRepository;
        this.flowRepository = flowRepository;
        this.approvalFlowService = approvalFlowService;
        this.departmentRepository = departmentRepository;
    }

    /**
     * 每小时执行一次审批超时检测
     * TASK-317: 审批超时检测
     */
    @Scheduled(fixedRate = 3600000) // 每小时执行一次
    @Transactional
    public void checkApprovalTimeout() {
        log.info("开始执行审批超时检测任务");

        List<SysApprovalRecord> processingRecords = recordRepository.findByStatus("PROCESSING");

        for (SysApprovalRecord record : processingRecords) {
            try {
                processTimeoutRecord(record);
            } catch (Exception e) {
                log.error("处理审批超时记录失败, recordId: {}", record.getId(), e);
            }
        }

        log.info("审批超时检测任务执行完成, 共处理 {} 条记录", processingRecords.size());
    }

    /**
     * 处理超时记录
     * TASK-318: 超时提醒通知
     * TASK-319: 超时自动升级
     */
    private void processTimeoutRecord(SysApprovalRecord record) {
        // 获取流程配置
        var flowOpt = flowRepository.findById(record.getFlowId());
        if (flowOpt.isEmpty()) {
            log.warn("审批记录 {} 对应的流程配置不存在", record.getId());
            return;
        }

        var flow = flowOpt.get();
        Integer timeoutHours = flow.getTimeoutHours();
        if (timeoutHours == null || timeoutHours <= 0) {
            timeoutHours = 24; // 默认24小时
        }

        LocalDateTime createdAt = record.getCreatedAt();
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        LocalDateTime deadline = createdAt.plusHours(timeoutHours);
        LocalDateTime now = LocalDateTime.now();

        // 检查是否超时
        if (now.isAfter(deadline)) {
            handleTimeout(record, flow, timeoutHours);
        } else {
            // 检查是否接近超时（提前1小时提醒）
            LocalDateTime warningTime = deadline.minusHours(1);
            if (now.isAfter(warningTime)) {
                sendTimeoutWarning(record, flow, timeoutHours);
            }
        }
    }

    /**
     * 处理超时 - 自动升级或通知
     * TASK-319: 超时自动升级
     */
    private void handleTimeout(SysApprovalRecord record, com.mosquito.project.permission.SysApprovalFlow flow, int timeoutHours) {
        String timeoutAction = flow.getTimeoutAction();
        if (timeoutAction == null) {
            timeoutAction = "ESCALATE";
        }

        log.info("审批记录 {} 已超时 {} 小时，执行动作: {}",
                record.getId(), timeoutHours, timeoutAction);

        switch (timeoutAction) {
            case "ESCALATE":
                // 自动升级到上级审批人
                escalateApproval(record);
                break;
            case "AUTO_APPROVE":
                // 自动通过（适用于某些场景）
                autoApprove(record);
                break;
            case "NOTIFY":
                // 发送超时通知
                notifyTimeout(record);
                break;
            case "REJECT":
                // 自动拒绝
                autoReject(record);
                break;
            default:
                log.warn("未知的超时处理动作: {}", timeoutAction);
        }
    }

    /**
     * 升级审批到上级
     */
    private void escalateApproval(SysApprovalRecord record) {
        try {
            // 获取当前审批人所在部门
            Long currentApproverId = record.getCurrentApproverId();
            if (currentApproverId != null) {
                // 查找上级审批人 - 通过部门层级获取
                Optional<Long> superiorApproverId = findSuperiorApprover(currentApproverId);
                if (superiorApproverId.isPresent()) {
                    Long newApproverId = superiorApproverId.get();
                    record.setCurrentApproverId(newApproverId);
                    recordRepository.save(record);
                    log.info("审批记录 {} 已升级到上级审批人: {}", record.getId(), newApproverId);
                } else {
                    // 没有上级，通知超级管理员
                    notifyTimeout(record);
                    log.warn("审批记录 {} 无法找到上级审批人，已通知管理员", record.getId());
                }
            }
        } catch (Exception e) {
            log.error("升级审批失败, recordId: {}", record.getId(), e);
        }
    }

    /**
     * 查找上级审批人
     * 策略：根据当前审批人所在部门，查找上级部门负责人
     */
    private Optional<Long> findSuperiorApprover(Long currentApproverId) {
        // 简化实现：查找当前用户的部门，然后找上级部门的负责人
        // 实际实现中应该通过UserService获取用户信息
        // 这里返回一个空Optional，实际场景中需要完整的用户-部门关系
        log.debug("查找用户 {} 的上级审批人", currentApproverId);
        // TODO: 集成完整的用户-部门关系查询
        return Optional.empty();
    }

    /**
     * 自动通过审批
     */
    private void autoApprove(SysApprovalRecord record) {
        try {
            // 只有特定流程可以自动通过
            log.info("审批记录 {} 自动通过", record.getId());
            // 这里可以调用approvalFlowService
        } catch (Exception e) {
            log.error("自动通过审批失败, recordId: {}", record.getId(), e);
        }
    }

    /**
     * 发送超时通知
     */
    private void notifyTimeout(SysApprovalRecord record) {
        // 发送超时通知 - 记录日志
        // 实际实现中应该集成邮件/短信/站内通知服务
        Long applicantId = record.getApplicantId();
        Long approverId = record.getCurrentApproverId();

        log.info("发送审批超时通知: 申请人: {}, 审批人: {}, 审批记录ID: {}",
                applicantId, approverId, record.getId());

        // TODO: 集成通知服务
        // 1. 站内消息通知审批人
        // 2. 邮件通知（如配置）
        // 3. 短信通知（如配置）
    }

    /**
     * 自动拒绝
     */
    private void autoReject(SysApprovalRecord record) {
        try {
            log.info("审批记录 {} 因超时被自动拒绝", record.getId());
            // 这里可以调用approvalFlowService
        } catch (Exception e) {
            log.error("自动拒绝审批失败, recordId: {}", record.getId(), e);
        }
    }

    /**
     * 发送超时预警通知
     * TASK-318: 超时提醒通知
     */
    private void sendTimeoutWarning(SysApprovalRecord record, com.mosquito.project.permission.SysApprovalFlow flow, int timeoutHours) {
        // 发送超时预警 - 记录日志
        // 实际实现中应该集成邮件/短信/站内通知服务
        Long applicantId = record.getApplicantId();
        Long approverId = record.getCurrentApproverId();

        log.info("发送审批超时预警: 申请人: {}, 审批人: {}, 审批记录ID: {}, 预计{}小时后超时",
                applicantId, approverId, record.getId(), timeoutHours);

        // TODO: 集成通知服务
        // 1. 站内消息通知审批人即将超时
        // 2. 邮件通知（如配置）
    }

    /**
     * 手动触发超时检测（用于测试或管理）
     */
    public void manualCheckTimeout() {
        checkApprovalTimeout();
    }
}
