package com.celestial_sky.battle.registry;

/** 功法品阶：天、地、玄、黄，每阶再分低/中/高三级 */
public enum Rank {
    TIAN_LOW(0, 1), TIAN_MID(0, 2), TIAN_HIGH(0, 3),
    DI_LOW(1, 1), DI_MID(1, 2), DI_HIGH(1, 3),
    XU_LOW(2, 1), XU_MID(2, 2), XU_HIGH(2, 3),
    HUANG_LOW(3, 1), HUANG_MID(3, 2), HUANG_HIGH(3, 3);

    private final int tier;   // 0=天 1=地 2=玄 3=黄
    private final int level;  // 1=低 2=中 3=高

    Rank(int tier, int level) {
        this.tier = tier;
        this.level = level;
    }

    public int tier() { return tier; }
    public int level() { return level; }

    public static Rank[] all() { return values(); }

    /** 按 品阶名 + 等级 取枚举，如 of("HUANG", 1) → 黄阶低级 */
    public static Rank of(String tierName, int level) {
        String prefix;
        switch (tierName.toUpperCase()) {
            case "TIAN": case "天": case "天阶": prefix = "TIAN"; break;
            case "DI": case "地": case "地阶": prefix = "DI"; break;
            case "XU": case "玄": case "玄阶": prefix = "XU"; break;
            case "HUANG": case "黄": case "黄阶": prefix = "HUANG"; break;
            default: throw new IllegalArgumentException("Unknown rank: " + tierName);
        }
        String suffix = level <= 1 ? "LOW" : level == 2 ? "MID" : "HIGH";
        return valueOf(prefix + "_" + suffix);
    }

    public String tierTitle() {
        switch (tier) {
            case 0: return "天阶";
            case 1: return "地阶";
            case 2: return "玄阶";
            default: return "黄阶";
        }
    }

    public String levelTitle() {
        switch (level) {
            case 1: return "低级";
            case 2: return "中级";
            default: return "高级";
        }
    }

    public String title() { return tierTitle() + levelTitle(); }

    /** 品阶品质色（天=金白 / 地=紫 / 玄=蓝 / 黄=绿） */
    public int color() {
        switch (tier) {
            case 0: return 0xFFD9A6;
            case 1: return 0xB57BFF;
            case 2: return 0x4AA5E8;
            default: return 0x55C04A;
        }
    }

    public double powerMultiplier() {
        double base;
        switch (tier) {
            case 0: base = 1.0; break;
            case 1: base = 1.4; break;
            case 2: base = 1.9; break;
            default: base = 2.6; break;
        }
        return base * (0.85 + 0.15 * level);
    }

    public double costMultiplier() {
        double base;
        switch (tier) {
            case 0: base = 1.0; break;
            case 1: base = 1.3; break;
            case 2: base = 1.8; break;
            default: base = 2.4; break;
        }
        return base * (0.9 + 0.1 * level);
    }
}
