package com.celestial_sky.battle.registry;

/**
 * 丹药品质层次（2027-01-02 新增）：一品至九品每品分低/中/高/巅峰，另有不入品的半成品。
 */
public enum PillQuality {
    HALF("半成品", 0),
    LOW("低级", 1),
    MID("中级", 2),
    HIGH("高级", 3),
    PEAK("巅峰", 4);

    public final String title;
    public final int level;

    PillQuality(String title, int level) { this.title = title; this.level = level; }
}
