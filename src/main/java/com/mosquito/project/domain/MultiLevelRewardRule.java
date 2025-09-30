package com.mosquito.project.domain;

import java.math.BigDecimal;

// 代表多级奖励规则的类
public class MultiLevelRewardRule {
    private int level;
    private BigDecimal decayCoefficient; // 衰减系数 (e.g., 0.5 for 50%)

    public MultiLevelRewardRule(int level, BigDecimal decayCoefficient) {
        this.level = level;
        this.decayCoefficient = decayCoefficient;
    }

    public int getLevel() {
        return level;
    }

    public BigDecimal getDecayCoefficient() {
        return decayCoefficient;
    }
}
