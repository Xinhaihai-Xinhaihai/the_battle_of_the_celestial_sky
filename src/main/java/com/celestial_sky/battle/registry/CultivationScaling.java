package com.celestial_sky.battle.registry;

/**
 * 斗气容量与恢复系数表（2027-01-02 新增，统一可配置，不散落在技能里）。
 * 按原著"星数越高越强"：同一大境界内每升 1 段/星，容量与恢复按系数线性增长；
 * 大境界之间按大境界基数倍增。恢复频率固定每 20 tick 一次（由调用方控制开销）。
 */
public class CultivationScaling {

    /** 斗之气基础斗气容量 */
    public static final float BASE_CHI = 100f;
    /** 每大境界容量基数倍率（斗之气=1，斗者=2，斗师=4 …） */
    public static final float TIER_MULTIPLIER = 2.5f;
    /** 同境界内每升 1 段/星，容量 +15% */
    public static final float STAGE_CHI_STEP = 0.10f;
    /** 斗之气每段容量系数 */
    public static final float DOU_ZHI_QI_STAGE_STEP = 0.10f;
    /** 基础每 20tick 恢复量 */
    public static final float BASE_REGEN_PER_20T = 2.0f;
    /** 每升 1 段/星恢复量 +10% */
    public static final float STAGE_REGEN_STEP = 0.10f;

    private CultivationScaling() {}

    /** 该境界该阶段的斗气容量 */
    public static float maxChi(Realm realm, int stage) {
        if (realm == null) realm = Realm.DOU_ZHI_QI;
        int s = Math.max(1, Math.min(realm.stageCap(), stage));
        float tierBase = (float) Math.pow(TIER_MULTIPLIER, realm.tier);
        float step = realm == Realm.DOU_ZHI_QI ? DOU_ZHI_QI_STAGE_STEP : STAGE_CHI_STEP;
        return BASE_CHI * tierBase * (1f + (s - 1) * step);
    }

    /** 该境界该阶段每 20 tick 的斗气恢复量 */
    public static float regenPer20T(Realm realm, int stage) {
        if (realm == null) realm = Realm.DOU_ZHI_QI;
        int s = Math.max(1, Math.min(realm.stageCap(), stage));
        float tierBase = (float) Math.pow(1.6f, realm.tier);
        return BASE_REGEN_PER_20T * tierBase * (1f + (s - 1) * STAGE_REGEN_STEP);
    }

    /** 突破所需斗气（= 该阶段容量上限） */
    public static float breakthroughNeed(Realm realm, int stage) {
        return maxChi(realm, stage);
    }

    /** 伤害倍率：每大境界 +15%，每小阶段 +1%（沿用 v1.0.3 公式） */
    public static float damageMultiplier(Realm realm, int stage) {
        if (realm == null) realm = Realm.DOU_ZHI_QI;
        return 1f + realm.tier * 0.15f + Math.max(0, stage - 1) * 0.01f;
    }
}
