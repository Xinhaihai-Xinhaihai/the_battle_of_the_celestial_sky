package com.celestial_sky.battle.ability;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.registry.AlchemyLogic;
import com.celestial_sky.battle.registry.HeavenlyFlame;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 异火收服 / 融合服务端状态机（2027-01-02 新增）。
 * 规则：
 *  - 未修焚诀且已有异火 → 拒绝收第二簇，提示"体内火焰相斥"；
 *  - 修焚诀 → 允许收服，但每次新收服必须经融合判定，属性冲突越强引导越长、消耗越大；
 *  - 融合失败则新异火被销毁，不写入列表。
 */
public class FlameManager {

    private static final org.apache.logging.log4j.Logger LOGGER = TheBattleOfTheCelestialSky.LOGGER;

    public static class CaptureState {
        public String flameId;
        public int ticksLeft;       // 剩余引导 tick
        public float chiCost;       // 消耗斗气
        public boolean active;
    }

    private static final Map<UUID, CaptureState> STATES = new HashMap<>();

    public static CaptureState state(ServerPlayer p) {
        return STATES.computeIfAbsent(p.getUUID(), k -> new CaptureState());
    }

    /** 开始收服引导（服务端状态机） */
    public static boolean startCapture(ServerPlayer p, String flameId) {
        var cap = ServerAbilityData.get(p);
        HeavenlyFlame.FlameDef f = HeavenlyFlame.byId(flameId);
        if (f == null || !f.available) { LOGGER.warn("[flame] 未知/未现世异火 {} from {}", flameId, p.getName().getString()); return false; }
        if (cap.hasFlame(flameId)) { p.displayClientMessage(Component.literal("§c你已收服此异火"), false); return false; }
        // 多异火硬约束：未修焚诀且已有异火 → 拒绝
        if (!AlchemyLogic.canCapture(cap.hasFenJue(), cap.ownedFlames.size())) {
            p.displayClientMessage(Component.literal("§c体内火焰相斥，未修《焚诀》无法容纳第二簇异火"), false);
            LOGGER.info("[flame] 拒绝收第二异火（无焚诀）player={}", p.getName().getString());
            return false;
        }
        // 斗气不足则引导中断
        float needChi = 30f + cap.ownedFlames.size() * 20f;
        if (cap.chi < needChi) {
            p.displayClientMessage(Component.literal("§c斗气不足，无法引导炼化异火"), false);
            return false;
        }
        CaptureState st = state(p);
        st.flameId = flameId;
        st.active = true;
        st.chiCost = needChi;
        st.ticksLeft = 60 + cap.ownedFlames.size() * 40; // 引导时间（tick）
        p.displayClientMessage(Component.literal("§6开始炼化 " + f.name + "，引导中……"), false);
        return true;
    }

    /** 每 tick 推进引导（由服务端事件调用）；异火狂暴：期间消耗斗气并受持续伤害 */
    public static void tick(ServerPlayer p) {
        CaptureState st = STATES.get(p.getUUID());
        if (st == null || !st.active) return;
        var cap = ServerAbilityData.get(p);
        if (cap.chi < 1f) { // 斗气不足中断
            st.active = false;
            p.displayClientMessage(Component.literal("§c斗气耗尽，炼化中断"), false);
            LOGGER.info("[flame] 引导中断（斗气不足）player={}", p.getName().getString());
            return;
        }
        cap.chi -= 0.5f;
        if (p.tickCount % 20 == 0) p.hurt(p.damageSources().magic(), 1.0f); // 异火狂暴持续伤害
        st.ticksLeft--;
        if (st.ticksLeft <= 0) finish(p, st, cap);
    }

    private static void finish(ServerPlayer p, CaptureState st, com.celestial_sky.battle.ability.CelestialSkyAbilityCapability cap) {
        st.active = false;
        HeavenlyFlame.FlameDef incoming = HeavenlyFlame.byId(st.flameId);
        if (incoming == null) return;
        if (cap.ownedFlames.isEmpty()) {
            // 第一簇异火直接写入
            cap.ownedFlames.add(incoming.id);
            cap.activeFlameId = incoming.id;
            cap.activeFireSource = com.celestial_sky.battle.registry.FireSource.HEAVENLY_FLAME;
            p.displayClientMessage(Component.literal("§a收服成功：" + incoming.name), false);
        } else {
            // 融合判定
            HeavenlyFlame.FlameDef existing = HeavenlyFlame.byId(cap.activeFlameId);
            boolean ok = AlchemyLogic.fusionSuccess(existing, incoming, cap.soulRealm, cap.chi);
            if (ok) {
                cap.ownedFlames.add(incoming.id);
                p.displayClientMessage(Component.literal("§a融合成功，焚诀进化，可容纳 " + incoming.name), false);
            } else {
                p.displayClientMessage(Component.literal("§c融合失败，新异火消散"), false);
                LOGGER.info("[flame] 融合失败 player={} existing={} incoming={}", p.getName().getString(),
                        existing == null ? "-" : existing.name, incoming.name);
            }
        }
        ServerAbilityData.save(p);
    }

    public static boolean isCapturing(ServerPlayer p) {
        CaptureState st = STATES.get(p.getUUID());
        return st != null && st.active;
    }
}
