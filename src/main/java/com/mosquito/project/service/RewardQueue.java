package com.mosquito.project.service;

public interface RewardQueue {
    void enqueueReward(String trackingId, String externalUserId, String payloadJson);
}

