package com.celestial_sky.battle.registry;

/**
 * 炼药师等级（2027-01-02 新增）：
 * 一至七品每品分初/中/高三级（七品称大师），八品宗师，九品分宝丹/玄丹/金丹宗师，帝品。
 */
public enum AlchemistRank {
    NONE(0, "无", "凡人"),
    YI_CHU(1, "一品初级炼药师", "一品·初"),
    YI_ZHONG(1, "一品中级炼药师", "一品·中"),
    YI_GAO(1, "一品高级炼药师", "一品·高"),
    ER_CHU(2, "二品初级炼药师", "二品·初"),
    ER_ZHONG(2, "二品中级炼药师", "二品·中"),
    ER_GAO(2, "二品高级炼药师", "二品·高"),
    SAN_CHU(3, "三品初级炼药师", "三品·初"),
    SAN_ZHONG(3, "三品中级炼药师", "三品·中"),
    SAN_GAO(3, "三品高级炼药师", "三品·高"),
    SI_CHU(4, "四品初级炼药师", "四品·初"),
    SI_ZHONG(4, "四品中级炼药师", "四品·中"),
    SI_GAO(4, "四品高级炼药师", "四品·高"),
    WU_CHU(5, "五品初级炼药师", "五品·初"),
    WU_ZHONG(5, "五品中级炼药师", "五品·中"),
    WU_GAO(5, "五品高级炼药师", "五品·高"),
    LIU_CHU(6, "六品初级炼药师", "六品·初"),
    LIU_ZHONG(6, "六品中级炼药师", "六品·中"),
    LIU_GAO(6, "六品高级炼药师", "六品·高"),
    QI_CHU(7, "七品初级炼药师", "七品·初"),
    QI_ZHONG(7, "七品中级炼药师", "七品·中"),
    QI_GAO(7, "七品炼药大师", "七品·高"),
    BA_ZONG(8, "八品炼药宗师", "八品·宗师"),
    JIU_BAO(9, "九品宝丹宗师", "九品·宝丹"),
    JIU_XUAN(9, "九品玄丹宗师", "九品·玄丹"),
    JIU_JIN(9, "九品金丹宗师", "九品·金丹"),
    DI_PIN(10, "帝品炼药师", "帝品");

    /** 该等级能炼制的最高丹药品阶（1~9，帝品=10） */
    public final int pillTier;
    public final String title;
    public final String shortTitle;

    AlchemistRank(int pillTier, String title, String shortTitle) {
        this.pillTier = pillTier;
        this.title = title;
        this.shortTitle = shortTitle;
    }

    public boolean canCraft(int tier) { return pillTier >= tier; }

    /** 升级到下一级：返回 null 表示已到顶 */
    public AlchemistRank next() {
        AlchemistRank[] v = values();
        int i = ordinal();
        return i + 1 < v.length ? v[i + 1] : null;
    }

    public static AlchemistRank byName(String s) {
        if (s == null) return NONE;
        for (AlchemistRank r : values()) if (r.name().equalsIgnoreCase(s)) return r;
        return NONE;
    }
}
