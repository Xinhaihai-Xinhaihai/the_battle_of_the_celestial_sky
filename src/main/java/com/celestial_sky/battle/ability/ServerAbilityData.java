package com.celestial_sky.battle.ability;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.registry.Attr;
import com.celestial_sky.battle.registry.ModItems;
import com.celestial_sky.battle.registry.Realm;
import com.celestial_sky.battle.registry.Skill;
import net.minecraft.server.level.ServerPlayer;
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
    private static final org.apache.logging.log4j.Logger LOGGER = TheBattleOfTheCelestialSky.LOGGER;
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

    /** 事务式突破（2027-01-02 按原著重构）：
     *  - 斗之气一~八段：斗气满即可升段
     *  - 斗之气九段 → 斗者：需斗气满 + 背包里有"凝气丹"（气旋凝聚条件）
     *  - 斗者及以上：小阶段（星）突破满斗气即可；大境界突破需满斗气 + 对应品阶突破丹药
     *  - 校验全过才写入，任何一步失败不改任何字段
     */
    public static boolean breakthrough(ServerPlayer player) {
        CelestialSkyAbilityCapability cap = get(player);
        // ---- 1. 斗气满 ----
        if (cap.chi < cap.maxChi) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("§c斗气不足，无法突破"), true);
            return false;
        }
        // ---- 2. 斗帝封顶 ----
        if (!cap.realm.hasNext() && cap.realmStage >= cap.realm.stageCap()) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("§6已达斗帝，无法再突破"), true);
            return false;
        }
        // ---- 3. 计算所需材料 ----
        boolean toDouZhe = cap.realm == Realm.DOU_ZHI_QI && cap.realmStage >= cap.realm.stageCap();
        boolean major = cap.isMajorBreakthrough();
        net.minecraft.world.item.Item needItem = null;
        String needName = null;
        if (toDouZhe) {
            needItem = ModItems.PILLS.get(Attr.FIRE).get(); // 凝气丹占位：斗之气九段聚气成旋
            needName = "凝气丹";
        } else if (major) {
            if (cap.identityChosen && cap.cultivationAttr != Attr.NONE) {
                var ro = ModItems.PILLS.get(cap.cultivationAttr);
                if (ro != null) { needItem = ro.get(); needName = cap.cultivationAttr.title() + "元丹"; }
            }
        }
        if (needItem != null && !hasItem(player, needItem)) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "§c突破需要一枚 " + needName + "（背包里没有）"), true);
            return false;
        }
        // ---- 4. 原子写入：校验全过后才动数据 ----
        boolean oldSitting = cap.sitting;
        try {
            boolean ok = cap.advanceStage();
            if (!ok) return false;
            if (needItem != null) consumeItem(player, needItem);
            cap.chi = 0f;
            cap.refreshMaxChi();
            save(player);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "§b突破成功！当前境界：§e" + cap.realmName() + " §7（斗气形态：" + cap.qiForm().title + "）"), false);
            return true;
        } catch (RuntimeException e) {
            LOGGER.error("breakthrough 失败", e);
            return false;
        }
    }

    private static boolean hasItem(ServerPlayer p, net.minecraft.world.item.Item item) {
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(item)) return true;
        return false;
    }

    private static boolean consumeItem(ServerPlayer p, net.minecraft.world.item.Item item) {
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var st = inv.getItem(i);
            if (st.is(item)) { st.shrink(1); return true; }
        }
        return false;
    }

    /** 尝试使用技能（内部判定冷却与斗气） */
    public static boolean tryUse(Player player, int slot, long now) {
        CelestialSkyAbilityCapability cap = get(player);
        Skill s = cap.equippedAt(slot);
        if (s == null) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("§c该斗技槽还没装配斗技"), true);
            return false;
        }
        boolean ok = cap.use(s, now);
        if (ok) save(player);
        return ok;
    }
}
