package com.celestial_sky.battle.ability;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.registry.SoulRealm;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 灵魂淬炼服务端逻辑（2027-01-02 新增）。
 * 灵魂修炼极其困难，不做挂机涨进度：
 *  - 需机缘式触发（特殊物品/事件后开启短时淬炼窗口）；
 *  - 窗口内消耗资源或完成小游戏式操作，成功推进 soulProgress；
 *  - 失败不降级，但进入冷却。
 */
public class SoulManager {

    private static final org.apache.logging.log4j.Logger LOGGER = TheBattleOfTheCelestialSky.LOGGER;

    private static final Map<UUID, Long> COOLDOWN_UNTIL = new HashMap<>();

    /** 是否在淬炼冷却中 */
    public static boolean onCooldown(ServerPlayer p, long now) {
        return COOLDOWN_UNTIL.getOrDefault(p.getUUID(), 0L) > now;
    }

    /** 机缘式淬炼：成功推进 soulProgress（+25），失败进入冷却 */
    public static boolean attemptRefine(ServerPlayer p, float chiCost) {
        var cap = ServerAbilityData.get(p);
        long now = System.currentTimeMillis();
        if (onCooldown(p, now)) {
            p.displayClientMessage(Component.literal("§c灵魂淬炼冷却中"), false);
            return false;
        }
        if (cap.chi < chiCost) {
            p.displayClientMessage(Component.literal("§c斗气不足，无法进行灵魂淬炼"), false);
            return false;
        }
        cap.chi -= chiCost;
        // 小游戏式判定：以灵魂境界+火候稳定度决定成功率
        float chance = 0.45f + cap.soulRealm.tier * 0.15f + cap.fireStability() * 0.2f;
        boolean ok = p.getRandom().nextFloat() < chance;
        if (ok) {
            cap.soulProgress = Math.min(100f, cap.soulProgress + 25f);
            if (cap.soulProgress >= 100f && cap.soulRealm == SoulRealm.FAN) {
                cap.soulRealm = SoulRealm.LING;
                cap.soulSubStage = 0;
                cap.soulProgress = 0f;
                p.displayClientMessage(Component.literal("§d灵魂突破：进入灵境（可炼制八品丹药）"), false);
                LOGGER.info("[soul] 突破灵境 player={}", p.getName().getString());
            } else {
                p.displayClientMessage(Component.literal("§d灵魂淬炼成功，进度 " + (int) cap.soulProgress + "/100"), false);
            }
        } else {
            COOLDOWN_UNTIL.put(p.getUUID(), now + 60_000L);
            p.displayClientMessage(Component.literal("§c灵魂淬炼失败，进入冷却"), false);
            LOGGER.info("[soul] 淬炼失败 player={}", p.getName().getString());
        }
        ServerAbilityData.save(p);
        return ok;
    }

    /** 灵境以上先锁定（避免空转），仅凡境→灵境可突破 */
    public static boolean canBreakFurther(SoulRealm r) {
        return r == SoulRealm.FAN;
    }
}
