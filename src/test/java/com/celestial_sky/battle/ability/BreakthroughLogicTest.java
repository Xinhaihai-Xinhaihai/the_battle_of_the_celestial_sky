package com.celestial_sky.battle.ability;

import com.celestial_sky.battle.registry.CultivationScaling;
import com.celestial_sky.battle.registry.QiForm;
import com.celestial_sky.battle.registry.Realm;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** 突破规则纯逻辑测试（2026-12-31 新增，2027-01-02 按原著重构：斗之气九段 + 斗者以上九星） */
public class BreakthroughLogicTest {
    @Test void chiNotFullCannotBreakthrough() {
        assertFalse(checkBreakthrough(50f, 100f));
    }

    @Test void chiFullCanBreakthrough() {
        assertTrue(checkBreakthrough(100f, 100f));
    }

    @Test void douZhiQiHasNineDuanNoTen() {
        assertEquals(9, Realm.DOU_ZHI_QI.stageCap());
        assertEquals("斗之气 九段", Realm.DOU_ZHI_QI.stageName(9));
        assertNotEquals("斗之气 十段", Realm.DOU_ZHI_QI.stageName(10));
    }

    @Test void douZheHasNineStars() {
        assertEquals(9, Realm.DOU_ZHE.stageCap());
        assertEquals("斗者 一星", Realm.DOU_ZHE.stageName(1));
        assertEquals("斗者 九星", Realm.DOU_ZHE.stageName(9));
    }

    @Test void nineDuanCrossesToDouZhe() {
        assertEquals(Realm.DOU_ZHE, Realm.DOU_ZHI_QI.next());
        assertEquals(Realm.DOU_DI, Realm.DOU_SHENG.next());
        assertFalse(Realm.DOU_DI.hasNext());
    }

    @Test void qiFormByRealm() {
        assertEquals(QiForm.NONE, QiForm.byRealm(Realm.DOU_ZHI_QI, 9));
        assertEquals(QiForm.VAPOR, QiForm.byRealm(Realm.DOU_ZHE, 1));
        assertEquals(QiForm.LIQUID, QiForm.byRealm(Realm.DOU_SHI, 3));
        assertEquals(QiForm.CRYSTAL, QiForm.byRealm(Realm.DA_DOU_SHI, 1));
        assertEquals(QiForm.SEA_URCHIN, QiForm.byRealm(Realm.DOU_LING, 5));
        assertEquals(QiForm.WING_READY, QiForm.byRealm(Realm.DOU_WANG, 2));
        assertEquals(QiForm.WING_TRUE, QiForm.byRealm(Realm.DOU_WANG, 6));
        assertEquals(QiForm.VOID_CAPABLE, QiForm.byRealm(Realm.DOU_HUANG, 1));
    }

    @Test void higherStarMoreChiAndRegen() {
        assertTrue(CultivationScaling.maxChi(Realm.DOU_ZHE, 9) > CultivationScaling.maxChi(Realm.DOU_ZHE, 1));
        assertTrue(CultivationScaling.regenPer20T(Realm.DOU_ZHE, 9) > CultivationScaling.regenPer20T(Realm.DOU_ZHE, 1));
        assertTrue(CultivationScaling.maxChi(Realm.DOU_SHI, 1) > CultivationScaling.maxChi(Realm.DOU_ZHE, 9));
    }

    // ---- 纯逻辑（与 CelestialSkyAbilityCapability.advanceStage 规则一致） ----
    static boolean checkBreakthrough(float chi, float maxChi) { return chi >= maxChi; }
}
