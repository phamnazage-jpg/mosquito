package com.mosquito.project.dto;

import jakarta.validation.constraints.NotBlank;

public class RegisterCallbackRequest {
    @NotBlank
    private String trackingId;
    private String externalUserId;
    private Long timestamp;

    public String getTrackingId() { return trackingId; }
    public void setTrackingId(String trackingId) { this.trackingId = trackingId; }
    public String getExternalUserId() { return externalUserId; }
    public void setExternalUserId(String externalUserId) { this.externalUserId = externalUserId; }
    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
}

