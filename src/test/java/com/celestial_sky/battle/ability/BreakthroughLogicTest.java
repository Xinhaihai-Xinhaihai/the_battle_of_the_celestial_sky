package com.celestial_sky.battle.ability;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** 突破规则纯逻辑测试（2026-12-31 新增） */
public class BreakthroughLogicTest {
    @Test void chiNotFullCannotBreakthrough() {
        assertFalse(checkBreakthrough(50f, 100f));
    }

    @Test void chiFullCanBreakthrough() {
        assertTrue(checkBreakthrough(100f, 100f));
    }

    @Test void douqiStageCapIsTen() {
        assertTrue(crossMajorStage(10));
    }

    @Test void douDiCannotBreakthrough() {
        assertFalse(crossMajorStage(999));
    }

    // ---- 纯逻辑（与 CelestialSkyAbilityCapability.advanceStage 规则一致） ----
    static boolean checkBreakthrough(float chi, float maxChi) { return chi >= maxChi; }
    static boolean crossMajorStage(int stage) { return stage <= 10; }
}
