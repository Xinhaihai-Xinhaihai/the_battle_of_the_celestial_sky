package com.celestial_sky.battle.ability;

import com.celestial_sky.battle.registry.AlchemyLogic;
import com.celestial_sky.battle.registry.FireSource;
import com.celestial_sky.battle.registry.PillQuality;
import com.celestial_sky.battle.registry.PillRecipe;
import com.celestial_sky.battle.registry.PillRecipes;
import com.celestial_sky.battle.registry.SoulRealm;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 炼药成丹 / 异火规则纯逻辑测试（2027-01-02 新增，不依赖 Minecraft 运行环境）。
 * 覆盖：灵魂不足拒绝炼八品丹、未修焚诀拒绝收第二异火、火候超窗导致成丹失败。
 */
public class AlchemyLogicTest {

    @Test void soulInsufficientRejectsEightTierPill() {
        // 八品丹需灵境；凡境玩家应被拒绝
        PillRecipe r8 = new PillRecipe("test8", "测试八品丹", 8, 1.0f, SoulRealm.LING,
                com.celestial_sky.battle.registry.AlchemistRank.BA_ZONG, true, "test8",
                PillRecipe.EffectType.HEAL, 10f, "测试", new PillRecipe.Ingredient[0]);
        AlchemyLogic.CraftResult res = AlchemyLogic.judge(r8, 0f, SoulRealm.FAN, FireSource.QI_FLAME, 0);
        assertEquals(AlchemyLogic.Outcome.FAILED, res.outcome);
        assertEquals("灵魂境界不足", res.reason);
    }

    @Test void soulLingAllowsEightTier() {
        PillRecipe r8 = new PillRecipe("test8", "测试八品丹", 8, 1.0f, SoulRealm.LING,
                com.celestial_sky.battle.registry.AlchemistRank.BA_ZONG, true, "test8",
                PillRecipe.EffectType.HEAL, 10f, "测试", new PillRecipe.Ingredient[0]);
        AlchemyLogic.CraftResult res = AlchemyLogic.judge(r8, 0f, SoulRealm.LING, FireSource.QI_FLAME, 0);
        assertNotEquals(AlchemyLogic.Outcome.FAILED, res.outcome);
    }

    @Test void noFenJueRejectsSecondFlame() {
        // 未修焚诀（false）且已有 1 簇异火 → 拒绝收第二簇
        assertFalse(AlchemyLogic.canCapture(false, 1));
        assertTrue(AlchemyLogic.canCapture(false, 0));
        assertTrue(AlchemyLogic.canCapture(true, 1));
    }

    @Test void fireOverWindowFailsCraft() {
        // 火候严重超窗 → 成丹失败
        PillRecipe r = PillRecipes.ZHIXUE_DAN;
        AlchemyLogic.CraftResult res = AlchemyLogic.judge(r, 1.0f, SoulRealm.FAN, FireSource.QI_FLAME, 0);
        assertEquals(AlchemyLogic.Outcome.FAILED, res.outcome);
    }

    @Test void fireInWindowIsZeroDeviation() {
        PillRecipe.Ingredient ing = PillRecipes.ZHIXUE_DAN.ingredients[0];
        assertTrue(AlchemyLogic.fireInWindow(ing, 30f));
        assertEquals(0f, AlchemyLogic.fireDeviation(ing, 30f), 0.001f);
    }

    @Test void goodCraftGivesQuality() {
        PillRecipe r = PillRecipes.ZHIXUE_DAN;
        AlchemyLogic.CraftResult res = AlchemyLogic.judge(r, 0f, SoulRealm.FAN, FireSource.QI_FLAME, 0);
        assertEquals(AlchemyLogic.Outcome.SUCCESS, res.outcome);
        assertTrue(res.quality.level >= 1);
    }

    @Test void halfProductBetweenFailAndSuccess() {
        PillRecipe r = PillRecipes.ZHIXUE_DAN;
        // 中等偏差 → 半成品
        AlchemyLogic.CraftResult res = AlchemyLogic.judge(r, 0.6f, SoulRealm.FAN, FireSource.QI_FLAME, 0);
        assertTrue(res.outcome == AlchemyLogic.Outcome.HALF || res.outcome == AlchemyLogic.Outcome.FAILED);
    }

    @Test void allRecipesReferenceRegisteredMaterials() {
        // 所有丹方的药材都必须在材料表中（防手误）
        for (PillRecipe r : PillRecipes.all()) {
            for (PillRecipe.Ingredient ing : r.ingredients) {
                assertNotNull(com.celestial_sky.battle.registry.AlchemyMaterials.byId(ing.itemId),
                        r.name + " 引用了未注册材料 " + ing.itemId);
            }
        }
    }

    @Test void pillDefsAndRecipesConsistent() {
        // 每个丹方都必须有对应丹药定义
        for (PillRecipe r : PillRecipes.all()) {
            assertNotNull(com.celestial_sky.battle.registry.PillDefs.byId(r.id), "缺少丹药定义 " + r.id);
        }
    }

    @Test void tierRequiresSoulMapping() {
        assertEquals(SoulRealm.FAN, PillRecipe.requiredSoulForTier(7));
        assertEquals(SoulRealm.LING, PillRecipe.requiredSoulForTier(8));
        assertEquals(SoulRealm.TIAN, PillRecipe.requiredSoulForTier(9));
        assertEquals(SoulRealm.DI, PillRecipe.requiredSoulForTier(10));
    }
}
