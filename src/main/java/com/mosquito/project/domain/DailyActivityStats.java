package com.mosquito.project.domain;

import java.time.LocalDate;

public class DailyActivityStats {
    private Long id;
    private Long activityId;
    private LocalDate statDate;
    private int views;
    private int uniqueVisitors;
    private int shares;
    private int newRegistrations;
    private int conversions;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getActivityId() {
        return activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }

    public LocalDate getStatDate() {
        return statDate;
    }

    public void setStatDate(LocalDate statDate) {
        this.statDate = statDate;
    }

    public int getViews() {
        return views;
    }

    public void setViews(int views) {
        this.views = views;
    }

    public int getUniqueVisitors() {
        return uniqueVisitors;
    }

    public void setUniqueVisitors(int uniqueVisitors) {
        this.uniqueVisitors = uniqueVisitors;
    }

    public int getShares() {
        return shares;
    }

    public void setShares(int shares) {
        this.shares = shares;
    }

    public int getNewRegistrations() {
        return newRegistrations;
    }

    public void setNewRegistrations(int newRegistrations) {
        this.newRegistrations = newRegistrations;
    }

    public int getConversions() {
        return conversions;
    }

    public void setConversions(int conversions) {
        this.conversions = conversions;
    }
}
