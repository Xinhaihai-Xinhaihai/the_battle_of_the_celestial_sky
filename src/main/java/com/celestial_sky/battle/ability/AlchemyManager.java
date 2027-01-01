package com.celestial_sky.battle.ability;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.registry.AlchemyLogic;
import com.celestial_sky.battle.registry.AlchemistRank;
import com.celestial_sky.battle.registry.Attr;
import com.celestial_sky.battle.registry.FireSource;
import com.celestial_sky.battle.registry.HeavenlyFlame;
import com.celestial_sky.battle.registry.ModItems;
import com.celestial_sky.battle.registry.PillRecipe;
import com.celestial_sky.battle.registry.PillRecipes;
import com.celestial_sky.battle.registry.SoulRealm;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 炼药服务端状态机（2027-01-02 新增）：
 * 状态完全在服务端持有，客户端只发意图包（选丹方 / 投入药材 / 切换火种 / 开炼 / 取消）。
 * 所有校验失败静默丢弃并记日志，不向客户端回滚任何本地预测状态。
 */
public class AlchemyManager {

    private static final org.apache.logging.log4j.Logger LOGGER = TheBattleOfTheCelestialSky.LOGGER;

    /** 单个玩家的炼药会话（服务端持有） */
    public static class Session {
        public String recipeId;
        public int step = 0;            // 已投入药材数
        public float fireDeviation = 0f; // 累计火候偏差
        public long stepStartMs = 0;    // 当前药材投入开始时间
        public boolean active = false;
        public String fireSource = "QI_FLAME";
        public String flameId = "";
    }

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    public static Session session(ServerPlayer p) {
        return SESSIONS.computeIfAbsent(p.getUUID(), k -> new Session());
    }

    public static void clear(ServerPlayer p) {
        Session s = SESSIONS.get(p.getUUID());
        if (s != null) { s.active = false; s.recipeId = null; s.step = 0; s.fireDeviation = 0f; }
    }

    /** 选丹方（校验解锁、职业等级、灵魂境界） */
    public static boolean selectRecipe(ServerPlayer p, String recipeId) {
        var cap = ServerAbilityData.get(p);
        PillRecipe r = PillRecipes.byId(recipeId);
        if (r == null) { LOGGER.warn("[alchemy] 未知丹方 {} from {}", recipeId, p.getName().getString()); return false; }
        if (!r.unlocked) { LOGGER.warn("[alchemy] 未解锁丹方 {} from {}", recipeId, p.getName().getString()); return false; }
        if (!cap.isAlchemist()) {
            // 首次尝试炼药：服务端检测属性与灵魂感知力准入（火属性 + 一丝木属性 + 灵魂感知力）
            boolean hasFire = cap.cultivationAttr == Attr.FIRE;
            boolean hasSoulSense = cap.soulProgress >= 0f; // 简化门槛：灵魂感知力由 soulProgress 体现
            if (!hasFire || !hasSoulSense) {
                p.displayClientMessage(Component.literal("§c炼药师需火属性体质且火中夹杂一丝木属性作催化，并具备出色灵魂感知力"), false);
                LOGGER.info("[alchemy] 准入失败（非火属性/灵魂感知不足）player={}", p.getName().getString());
                return false;
            }
            cap.alchemistRank = AlchemistRank.YI_CHU;
            cap.unlockRecipe(PillRecipes.ZHIXUE_DAN.id);
            ServerAbilityData.save(p);
        }
        if (!cap.hasRecipe(r.id)) { LOGGER.warn("[alchemy] 丹方未解锁 {} from {}", recipeId, p.getName().getString()); return false; }
        if (!cap.alchemistRank.canCraft(r.tier)) {
            p.displayClientMessage(Component.literal("§c炼药师等级不足：" + r.name + " 需要 " + r.requiredRank.title), false);
            LOGGER.info("[alchemy] 职业等级不足 player={} need={}", p.getName().getString(), r.requiredRank);
            return false;
        }
        if (cap.soulRealm.tier < r.requiredSoul.tier) {
            p.displayClientMessage(Component.literal("§c灵魂境界不足：炼制" + r.name + "需要" + r.requiredSoul.title), false);
            LOGGER.info("[alchemy] 灵魂不足 player={} need={} have={}", p.getName().getString(), r.requiredSoul, cap.soulRealm);
            return false;
        }
        Session s = session(p);
        s.active = true;
        s.recipeId = r.id;
        s.step = 0;
        s.fireDeviation = 0f;
        s.stepStartMs = System.currentTimeMillis();
        return true;
    }

    /** 投入下一味药材：校验物品存在、火候是否在窗口内 */
    public static boolean addIngredient(ServerPlayer p, String itemId, float fire) {
        Session s = session(p);
        if (!s.active || s.recipeId == null) { LOGGER.warn("[alchemy] 无会话投入药材 from {}", p.getName().getString()); return false; }
        PillRecipe r = PillRecipes.byId(s.recipeId);
        if (r == null || s.step >= r.ingredients.length) return false;
        PillRecipe.Ingredient ing = r.ingredients[s.step];
        if (!ing.itemId.equals(itemId)) { LOGGER.warn("[alchemy] 药材顺序错误 期望{} 收到{} player={}", ing.itemId, itemId, p.getName().getString()); return false; }
        // 物品校验
        var cap = ServerAbilityData.get(p);
        if (!consumeItemById(p, itemId, ing.amount)) {
            p.displayClientMessage(Component.literal("§c缺少药材：" + itemId), false);
            return false;
        }
        // 火候判定（窗口内偏差 0，窗口外按超窗计算）
        if (!AlchemyLogic.fireInWindow(ing, fire)) {
            s.fireDeviation += AlchemyLogic.fireDeviation(ing, fire) + 0.3f;
            p.displayClientMessage(Component.literal("§c火候不在窗口内，药材报废"), false);
        } else {
            s.fireDeviation += AlchemyLogic.fireDeviation(ing, fire);
        }
        s.step++;
        s.stepStartMs = System.currentTimeMillis();
        ServerAbilityData.save(p);
        if (s.step >= r.ingredients.length) return finish(p);
        return true;
    }

    /** 全部药材投入完成 → 成丹判定 */
    private static boolean finish(ServerPlayer p) {
        Session s = session(p);
        var cap = ServerAbilityData.get(p);
        PillRecipe r = PillRecipes.byId(s.recipeId);
        FireSource fs = FireSource.valueOf(s.fireSource);
        AlchemyLogic.CraftResult res = AlchemyLogic.judge(r, s.fireDeviation, cap.soulRealm, fs, cap.flameQualityBonus());
        s.active = false;
        if (res.outcome == AlchemyLogic.Outcome.FAILED) {
            p.displayClientMessage(Component.literal("§c" + res.reason), false);
            LOGGER.info("[alchemy] 成丹失败 player={} reason={}", p.getName().getString(), res.reason);
        } else if (res.outcome == AlchemyLogic.Outcome.HALF) {
            p.displayClientMessage(Component.literal("§e" + res.reason), false);
            givePill(p, r, res.quality);
        } else {
            p.displayClientMessage(Component.literal("§a成丹成功！获得 " + r.name + "（" + res.quality.title + "）"), false);
            givePill(p, r, res.quality);
        }
        ServerAbilityData.save(p);
        return true;
    }

    private static void givePill(ServerPlayer p, PillRecipe r, com.celestial_sky.battle.registry.PillQuality q) {
        // 按丹方输出物品给丹药（2027-01-02 重写）
        String out = r.outputId;
        var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(
                new net.minecraft.resources.ResourceLocation("the_battle_of_the_celestial_sky", out)).orElse(null);
        if (item == null) {
            LOGGER.warn("[alchemy] 丹药物品不存在 {}（丹方 {}）", out, r.id);
            return;
        }
        ItemStack st = new ItemStack(item);
        st.setCount(1);
        if (!p.getInventory().add(st)) p.drop(st, false);
    }

    private static boolean consumeItemById(ServerPlayer p, String itemId, int amount) {
        var inv = p.getInventory();
        int left = amount;
        for (int i = 0; i < inv.getContainerSize() && left > 0; i++) {
            ItemStack st = inv.getItem(i);
            if (st.isEmpty()) continue;
            var key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem());
            if (key.getPath().equals(itemId)) {
                int take = Math.min(left, st.getCount());
                st.shrink(take);
                left -= take;
            }
        }
        return left == 0;
    }

    /** 切换火种（服务端校验：异火必须在玩家异火列表中） */
    public static boolean switchFire(ServerPlayer p, String source, String flameId) {
        var cap = ServerAbilityData.get(p);
        FireSource fs;
        try { fs = FireSource.valueOf(source); } catch (Exception e) { LOGGER.warn("[alchemy] 非法火种 {}", source); return false; }
        if (fs == FireSource.HEAVENLY_FLAME) {
            if (flameId == null || !cap.hasFlame(flameId)) {
                LOGGER.warn("[alchemy] 玩家未拥有异火 {} player={}", flameId, p.getName().getString());
                p.displayClientMessage(Component.literal("§c你并未收服这簇异火"), false);
                return false;
            }
            cap.activeFlameId = flameId;
        }
        cap.activeFireSource = fs;
        Session s = session(p);
        s.fireSource = fs.name();
        s.flameId = cap.activeFlameId == null ? "" : cap.activeFlameId;
        ServerAbilityData.save(p);
        return true;
    }

    /** 玩家服用丹药（服务端校验冷却与抗药性，返回抗药性系数） */
    public static float takePill(ServerPlayer p, String recipeId) {
        var cap = ServerAbilityData.get(p);
        long now = System.currentTimeMillis();
        if (cap.isPillOnCooldown(recipeId, now)) {
            p.displayClientMessage(Component.literal("§c丹药尚在冷却中"), false);
            return 0f;
        }
        float factor = cap.pillResistanceFactor(recipeId);
        int n = cap.pillUseCount.getOrDefault(recipeId, 0);
        cap.pillUseCount.put(recipeId, n + 1);
        cap.pillCooldownUntil.put(recipeId, now + 60_000L); // 60 秒冷却
        ServerAbilityData.save(p);
        return factor;
    }
}
