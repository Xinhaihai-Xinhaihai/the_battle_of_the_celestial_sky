package com.celestial_sky.battle.registry;

/**
 * 丹方定义（2027-01-02 更新，纯数据，不依赖 Minecraft 运行环境）。
 * 药材按顺序投入，每味有火力区间与投入窗口；全部投入后按火候偏差+灵魂操控+难度判定成丹。
 * 配方按原著《斗破苍穹》与官方手游公布的炼药材料整理。
 */
public class PillRecipe {

    /** 丹药效果类型（与原著定性一致） */
    public enum EffectType {
        /** 回血 */
        HEAL,
        /** 回斗气 */
        CHI,
        /** 移动速度增益 */
        SPEED,
        /** 攻击增益 */
        ATTACK,
        /** 防御增益 */
        DEFENSE,
        /** 突破一星（小阶段） */
        BREAKTHROUGH,
        /** 清除负面状态 */
        CURE,
        /** 灵魂淬炼进度 */
        SOUL,
        /** 寿元增益 */
        LIFE,
        /** 体魄增益 */
        BODY,
        /** 满血满斗气（救命类） */
        FULL
    }

    /** 单味药材的投入要求 */
    public static class Ingredient {
        public final String itemId;      // 物品注册名（path）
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
    /** 是否解锁（未解锁丹方显示"未解锁丹方"，多为原著仅提及、配方失传的丹药） */
    public final boolean unlocked;
    /** 成丹后产出的物品注册名（path），与丹药物品对应 */
    public final String outputId;
    /** 服用效果类型 */
    public final EffectType effectType;
    /** 效果数值 */
    public final float magnitude;
    /** 原著效果描述 */
    public final String effectDesc;

    public PillRecipe(String id, String name, int tier, float difficulty, SoulRealm requiredSoul,
                      AlchemistRank requiredRank, boolean unlocked, String outputId,
                      EffectType effectType, float magnitude, String effectDesc,
                      Ingredient... ingredients) {
        this.id = id;
        this.name = name;
        this.tier = tier;
        this.difficulty = difficulty;
        this.requiredSoul = requiredSoul;
        this.requiredRank = requiredRank;
        this.unlocked = unlocked;
        this.outputId = outputId;
        this.effectType = effectType;
        this.magnitude = magnitude;
        this.effectDesc = effectDesc;
        this.ingredients = ingredients;
    }

    /** 品阶对应的灵魂门槛（原著：凡境≤七品，灵境可八品，天境可九品，帝品可帝品） */
    public static SoulRealm requiredSoulForTier(int tier) {
        if (tier <= 7) return SoulRealm.FAN;
        if (tier == 8) return SoulRealm.LING;
        if (tier == 9) return SoulRealm.TIAN;
        return SoulRealm.DI;
    }
}
