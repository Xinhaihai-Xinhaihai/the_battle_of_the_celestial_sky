package com.celestial_sky.battle.registry;

/**
 * 丹方定义（2027-01-02 新增，纯数据，不依赖 Minecraft 运行环境）。
 * 药材按顺序投入，每味有火力区间与投入窗口；全部投入后按火候偏差+灵魂操控+难度判定成丹。
 */
public class PillRecipe {

    /** 单味药材的投入要求 */
    public static class Ingredient {
        public final String itemId;      // 物品注册名
        public final int amount;
        /** 火力区间（0~100），投入时火候须落在 [fireMin, fireMax] */
        public final float fireMin, fireMax;
        /** 投入窗口（秒），超过窗口则药材报废 */
        public final float windowSeconds;

        public Ingredient(String itemId, int amount, float fireMin, float fireMax, float windowSeconds) {
            this.itemId = itemId;
            this.amount = amount;
            this.fireMin = fireMin;
            this.fireMax = fireMax;
            this.windowSeconds = windowSeconds;
        }
    }

    public final String id;             // 丹方 id，如 "zhixue_dan"
    public final String name;           // 丹药名
    public final int tier;              // 品阶 1~9，帝品=10
    public final float difficulty;      // 难度系数 1.0 起，越高越难
    /** 所需灵魂境界（品阶硬门槛：八品→灵境，九品→天境，帝品→帝境） */
    public final SoulRealm requiredSoul;
    /** 所需炼药师等级（最低） */
    public final AlchemistRank requiredRank;
    public final Ingredient[] ingredients;
    /** 是否解锁（未解锁丹方显示"未解锁丹方"） */
    public final boolean unlocked;

    public PillRecipe(String id, String name, int tier, float difficulty, SoulRealm requiredSoul,
                      AlchemistRank requiredRank, boolean unlocked, Ingredient... ingredients) {
        this.id = id;
        this.name = name;
        this.tier = tier;
        this.difficulty = difficulty;
        this.requiredSoul = requiredSoul;
        this.requiredRank = requiredRank;
        this.unlocked = unlocked;
        this.ingredients = ingredients;
    }

    /** 品阶对应的灵魂门槛（原著：凡境≤七品，灵境可八品，天境可九品，帝境可帝品） */
    public static SoulRealm requiredSoulForTier(int tier) {
        if (tier <= 7) return SoulRealm.FAN;
        if (tier == 8) return SoulRealm.LING;
        if (tier == 9) return SoulRealm.TIAN;
        return SoulRealm.DI;
    }
}
