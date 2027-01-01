package com.celestial_sky.battle.registry;

/**
 * 灵魂境界（2027-01-02 新增，独立于斗气境界的第二成长轴）。
 * 原著：凡境→灵境→天境→帝境；每境细分初/中/高/大圆满（等级 0~3）。
 * 炼药上限：凡境≤七品，灵境可八品（赋灵），天境可九品，帝境可帝品。
 */
public enum SoulRealm {
    FAN("凡境", 0),
    LING("灵境", 1),
    TIAN("天境", 2),
    DI("帝境", 3);

    /** 每境细分：初/中/高/大圆满 */
    public static final String[] SUB_STAGE = {"初", "中", "高", "大圆满"};

    public final String title;
    public final int tier;

    SoulRealm(String title, int tier) { this.title = title; this.tier = tier; }

    /** 能炼制的最高丹药品阶（1~9，帝品=10） */
    public int maxPillTier() {
        switch (this) {
            case FAN: return 7;
            case LING: return 8;
            case TIAN: return 9;
            default: return 10;
        }
    }

    public static SoulRealm byName(String s) {
        if (s == null) return FAN;
        for (SoulRealm r : values()) if (r.name().equalsIgnoreCase(s)) return r;
        return FAN;
    }

    /** 展示用：如 "灵境·中" */
    public String label(int subStage) {
        int s = Math.max(0, Math.min(3, subStage));
        return title + "·" + SUB_STAGE[s];
    }
}
