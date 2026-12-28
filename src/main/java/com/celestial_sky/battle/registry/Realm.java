package com.celestial_sky.battle.registry;

/**
 * 斗气修炼境界：共 10 个大境界（斗之气～斗帝），每个大境界再分 10 个小阶段。
 * 小阶段用 1~10 表示，满 10 段后晋升下一境界。
 * 斗之气 1~9 段后满 10 段即晋升斗者。
 */
public enum Realm {
    DOU_ZHI_QI("斗之气", 0, "九段"),
    DOU_ZHE("斗者", 1, "一星"),
    DOU_SHI("斗师", 2, "一星"),
    DA_DOU_SHI("大斗师", 3, "一星"),
    DOU_LING("斗灵", 4, "一星"),
    DOU_WANG("斗王", 5, "一星"),
    DOU_HUANG("斗皇", 6, "一星"),
    DOU_ZONG("斗宗", 7, "一星"),
    DOU_ZUN("斗尊", 8, "一星"),
    DOU_SHENG("斗圣", 9, "一星"),
    DOU_DI("斗帝", 10, "一星");

    /** 每个大境界的小阶段数 */
    public static final int STAGES = 10;

    public final String title;
    public final int tier;
    public final String stageTitle;

    Realm(String title, int tier, String stageTitle) {
        this.title = title;
        this.tier = tier;
        this.stageTitle = stageTitle;
    }

    public static Realm[] all() { return values(); }

    /** 大境界 + 小阶段（1~10）→ 完整称号，如 斗之气 3 段 */
    public String stageName(int stage) {
        int s = Math.max(1, Math.min(STAGES, stage));
        if (this == DOU_ZHI_QI) {
            return title + " " + toChinese(s) + "段";
        }
        return title + " " + toChinese(s) + "星";
    }

    /** 数字转中文（1~10） */
    public static String toChinese(int n) {
        switch (n) {
            case 1: return "一";
            case 2: return "二";
            case 3: return "三";
            case 4: return "四";
            case 5: return "五";
            case 6: return "六";
            case 7: return "七";
            case 8: return "八";
            case 9: return "九";
            case 10: return "十";
            default: return String.valueOf(n);
        }
    }

    /** 升满后能到下一个境界，斗帝已是巅峰 */
    public boolean hasNext() { return tier < DOU_DI.tier; }

    public Realm next() { return hasNext() ? values()[tier + 1] : this; }

    /** 按大境界名 + 阶段取境界 */
    public static Realm byName(String s) {
        for (Realm r : values()) if (r.name().equalsIgnoreCase(s)) return r;
        throw new IllegalArgumentException("Unknown realm: " + s);
    }
}
