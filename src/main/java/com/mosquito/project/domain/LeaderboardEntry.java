package com.mosquito.project.domain;

import java.io.Serializable;

public class LeaderboardEntry implements Serializable {
    private Long userId;
    private String userName;
    private int score;

    public LeaderboardEntry(Long userId, String userName, int score) {
        this.userId = userId;
        this.userName = userName;
        this.score = score;
    }

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
