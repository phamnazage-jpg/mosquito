package com.mosquito.project.persistence.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "processed_callbacks")
public class ProcessedCallbackEntity {
    @Id
    @Column(name = "tracking_id", length = 100)
    private String trackingId;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    public String getTrackingId() { return trackingId; }
    public void setTrackingId(String trackingId) { this.trackingId = trackingId; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}

