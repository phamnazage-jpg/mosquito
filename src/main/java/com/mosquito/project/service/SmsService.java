package com.mosquito.project.service;

/**
 * 短信服务接口
 * 用于发送各类通知短信
 */
public interface SmsService {

    /**
     * 发送短信
     * @param phone 收件人手机号
     * @param content 短信内容
     * @return 是否发送成功
     */
    boolean send(String phone, String content);

    /**
     * 发送审批超时通知短信
     * @param phone 收件人手机号
     * @param approverName 审批人姓名
     * @param recordId 审批记录ID
     * @return 是否发送成功
     */
    boolean sendApprovalTimeoutSms(String phone, String approverName, Long recordId);
}
