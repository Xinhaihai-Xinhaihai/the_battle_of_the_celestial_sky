package com.celestial_sky.battle.registry;

/**
 * 炼药成丹判定（2027-01-02 新增，纯逻辑，不依赖 Minecraft 运行环境，便于单元测试）。
 * 服务端状态机每次投入药材时调用 fireInWindow/deviation，全部投入后调用 judge。
 */
public class AlchemyLogic {

    public enum Outcome { FAILED, HALF, SUCCESS }

    public static class CraftResult {
        public final Outcome outcome;
        public final PillQuality quality;
        public final int tier;
        public final float score;
        public final String reason;

        public CraftResult(Outcome outcome, PillQuality quality, int tier, float score, String reason) {
            this.outcome = outcome;
            this.quality = quality;
            this.tier = tier;
            this.score = score;
            this.reason = reason;
        }
    }

    /** 火候是否落在该药材的火力区间内 */
    public static boolean fireInWindow(PillRecipe.Ingredient ing, float fire) {
        return fire >= ing.fireMin && fire <= ing.fireMax;
    }

    /** 火候偏差（0~1，超出区间越多越大；区间内为 0） */
    public static float fireDeviation(PillRecipe.Ingredient ing, float fire) {
        if (fire < ing.fireMin) return Math.min(1f, (ing.fireMin - fire) / 100f);
        if (fire > ing.fireMax) return Math.min(1f, (fire - ing.fireMax) / 100f);
        return 0f;
    }

    /**
     * 成丹判定。
     *
     * @param recipe         丹方
     * @param fireDeviation  所有药材累计的火候偏差（0~1，越大越糟）
     * @param soul           玩家灵魂境界
     * @param fire           玩家当前火种
     * @param flameQualityBonus 异火带来的品质上限修正（0~3）
     */
    public static CraftResult judge(PillRecipe recipe, float fireDeviation, SoulRealm soul,
                                    FireSource fire, int flameQualityBonus) {
        if (recipe == null) return new CraftResult(Outcome.FAILED, PillQuality.HALF, 0, 0f, "丹方无效");
        // 灵魂境界硬门槛（原著：八品需灵境、九品需天境、帝品需帝境）
        if (soul == null || soul.tier < recipe.requiredSoul.tier) {
            return new CraftResult(Outcome.FAILED, PillQuality.HALF, recipe.tier, 0f, "灵魂境界不足");
        }
        float dev = Math.max(0f, Math.min(1f, fireDeviation));
        float stability = fire == null ? FireSource.QI_FLAME.stability : fire.stability;
        float score = 1f - dev * recipe.difficulty
                + stability * 0.3f
                + soul.tier * 0.08f
                - (recipe.difficulty - 1f) * 0.15f;
        score = Math.max(0f, Math.min(1f, score));

        if (score < 0.5f) {
            return new CraftResult(Outcome.FAILED, PillQuality.HALF, recipe.tier, score, "火候失控，丹药报废");
        }
        if (score < 0.72f) {
            return new CraftResult(Outcome.HALF, PillQuality.HALF, recipe.tier, score, "成丹不完整，得到半成品");
        }
        // 成功：按分数分层次，再加火种品质上限修正
        PillQuality q;
        if (score >= 0.95f) q = PillQuality.PEAK;
        else if (score >= 0.88f) q = PillQuality.HIGH;
        else if (score >= 0.8f) q = PillQuality.MID;
        else q = PillQuality.LOW;
        int lv = Math.min(4, q.level + Math.max(0, flameQualityBonus));
        return new CraftResult(Outcome.SUCCESS, PillQuality.values()[lv], recipe.tier, score, "成丹成功");
    }

    /** 异火收服规则：未修焚诀且已有异火时拒绝收第二簇 */
    public static boolean canCapture(boolean hasFenJue, int ownedCount) {
        if (ownedCount == 0) return true;
        return hasFenJue;
    }

    /** 异火融合判定：属性冲突越强，所需引导时间越长、消耗越大；失败则不写入 */
    public static boolean fusionSuccess(HeavenlyFlame.FlameDef existing, HeavenlyFlame.FlameDef incoming,
                                        SoulRealm soul, float chi) {
        int conflict = existing == null ? 0 : existing.conflictWith(incoming);
        float need = 40f + conflict * 30f;      // 所需斗气
        float chance = 0.55f + soul.tier * 0.12f - conflict * 0.08f;
        return chi >= need && chance >= 0.5f;
    }
}
