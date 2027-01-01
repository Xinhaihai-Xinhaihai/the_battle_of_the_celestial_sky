package com.celestial_sky.battle.registry;

/**
 * 斗气修炼境界（2027-01-02 按原著重构）：
 * 斗之气一~九段 → 斗者 → 斗师 → 大斗师 → 斗灵 → 斗王 → 斗皇 → 斗宗 → 斗尊 → 斗圣 → 斗帝。
 * 斗之气共 9 段（原著不存在十段，九段之后凝聚气旋即斗者）；
 * 斗者及以上每个大境界分一~九星。
 */
public enum Realm {
    DOU_ZHI_QI("斗之气", 0, "段", 9),
    DOU_ZHE("斗者", 1, "星", 9),
    DOU_SHI("斗师", 2, "星", 9),
    DA_DOU_SHI("大斗师", 3, "星", 9),
    DOU_LING("斗灵", 4, "星", 9),
    DOU_WANG("斗王", 5, "星", 9),
    DOU_HUANG("斗皇", 6, "星", 9),
    DOU_ZONG("斗宗", 7, "星", 9),
    DOU_ZUN("斗尊", 8, "星", 9),
    DOU_SHENG("斗圣", 9, "星", 9),
    DOU_DI("斗帝", 10, "星", 9);

    /** 兼容旧代码：小阶段上限（九星） */
    public static final int STAGES = 9;

    public final String title;
    public final int tier;
    /** 小阶段单位：斗之气用"段"，其余用"星" */
    public final String unit;
    /** 该境界的小阶段上限：斗之气 9 段，其余 9 星 */
    public final int maxStage;

    Realm(String title, int tier, String unit, int maxStage) {
        this.title = title;
        this.tier = tier;
        this.unit = unit;
        this.maxStage = maxStage;
    }

    /** 当前境界小阶段上限 */
    public int stageCap() { return maxStage; }

    /** 完整称号，如 斗之气 三段 / 斗者 一星 */
    public String stageName(int stage) {
        int s = Math.max(1, Math.min(maxStage, stage));
        return title + " " + toChinese(s) + unit;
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

    /** 升满后还能不能进下一大境界（斗帝封顶） */
    public boolean hasNext() { return tier < DOU_DI.tier; }

    public Realm next() { return hasNext() ? values()[tier + 1] : this; }

    /** 按名字取境界，容错返回斗之气 */
    public static Realm byName(String s) {
        if (s == null) return DOU_ZHI_QI;
        for (Realm r : values()) if (r.name().equalsIgnoreCase(s) || r.title.equals(s)) return r;
        return DOU_ZHI_QI;
    }
}
