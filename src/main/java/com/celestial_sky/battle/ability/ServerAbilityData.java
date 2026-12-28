package com.celestial_sky.battle.ability;

import com.celestial_sky.battle.registry.Skill;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 服务端玩家技能数据仓库：UUID -> 能力数据。
 * 落盘借玩家 persistentData（随存档保存），登入时载入、登出时写回。
 */
public class ServerAbilityData {
    private static final String TAG_KEY = "CelestialSkyAbility";
    private static final Map<UUID, CelestialSkyAbilityCapability> DATA = new HashMap<>();

    public static CelestialSkyAbilityCapability get(Player player) {
        UUID id = player.getUUID();
        CelestialSkyAbilityCapability cap = DATA.get(id);
        if (cap == null) {
            cap = new CelestialSkyAbilityCapability();
            CompoundTag saved = player.getPersistentData().getCompound(TAG_KEY);
            if (!saved.isEmpty()) cap.load(saved);
            cap.refreshMaxChi();
            DATA.put(id, cap);
        }
        return cap;
    }

    /** 仅读取已载入的数据（不存在返回 null） */
    public static CelestialSkyAbilityCapability peek(UUID id) {
        return DATA.get(id);
    }

    public static void save(Player player) {
        CelestialSkyAbilityCapability cap = DATA.get(player.getUUID());
        if (cap == null) return;
        player.getPersistentData().put(TAG_KEY, cap.save());
    }

    public static void unload(Player player) {
        save(player);
        DATA.remove(player.getUUID());
    }

    /** 尝试使用技能（内部判定冷却与斗气） */
    public static boolean tryUse(Player player, int slot, long now) {
        CelestialSkyAbilityCapability cap = get(player);
        Skill s = cap.equippedAt(slot);
        if (s == null) return false;
        boolean ok = cap.use(s, now);
        if (ok) save(player);
        return ok;
    }
}
