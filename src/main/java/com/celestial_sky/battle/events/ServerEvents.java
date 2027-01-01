package com.celestial_sky.battle.events;

import com.celestial_sky.battle.ability.ServerAbilityData;
import com.celestial_sky.battle.blocks.CushionBlock;
import com.celestial_sky.battle.network.Network;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 服务端事件：玩家登入同步、登出落盘、每 tick 回斗气 */
@Mod.EventBusSubscriber(modid = "the_battle_of_the_celestial_sky", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ServerEvents {

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Network.clearSeq(player);
            Network.syncTo(player);
        }
    }

    /** 重生/换维度后主动重推一次完整数据，避免面板显示旧值（2026-12-31） */
    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Network.clearSeq(player);
            // 死亡重生不继承打坐状态，防止被旧蒲团坐标锁回原地（2027-01-01）
            var cap = ServerAbilityData.get(player);
            if (cap.sitting || cap.meditating) {
                cap.sitting = false;
                cap.meditating = false;
                ServerAbilityData.save(player);
            }
            Network.syncTo(player);
        }
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Network.clearSeq(player);
            // 换维度同理，不带着旧蒲团坐标跨维度锁人（2027-01-01）
            var cap = ServerAbilityData.get(player);
            if (cap.sitting || cap.meditating) {
                cap.sitting = false;
                cap.meditating = false;
                ServerAbilityData.save(player);
            }
            Network.syncTo(player);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerAbilityData.unload(player);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        // 死亡/换维度时把数据带过去
        if (event.getOriginal() instanceof ServerPlayer oldPlayer && event.getEntity() instanceof ServerPlayer newPlayer) {
            ServerAbilityData.save(oldPlayer);
            var cap = ServerAbilityData.get(newPlayer);
            cap.load(oldPlayer.getPersistentData().getCompound("CelestialSkyAbility"));
            ServerAbilityData.save(newPlayer);
        }
    }

    /** 打坐中受到击退/推挤时保持原位（2026-12-31 心海海要求） */
    @SubscribeEvent
    public static void onKnockback(net.minecraftforge.event.entity.living.LivingKnockBackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.level().isClientSide) return;
        var cap = ServerAbilityData.get(player);
        if (cap.sitting) {
            event.setCanceled(true);
            player.setDeltaMovement(0, 0, 0);
        }
    }

    /** 魂修：击杀敌人或灵兽时攥取魂魄，累积魂力（2026-12-31 新增） */
    @SubscribeEvent
    public static void onLivingDeath(net.minecraftforge.event.entity.living.LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (event.getEntity() instanceof ServerPlayer) return;
        var cap = ServerAbilityData.get(player);
        float gain = 0.5f;
        if (event.getEntity() instanceof net.minecraft.world.entity.monster.Enemy) gain = 1f;
        if (event.getEntity().getMaxHealth() >= 40f) gain *= 2f;
        gain *= cap.identitySoulGainMultiplier(); // 魂修天才 / 魂殿
        cap.soulPower += gain;
        if (cap.identitySoulDrain()) cap.chi = Math.min(cap.maxChi, cap.chi + gain * 5f); // 噬灵之体：击杀回气
        cap.refreshMaxChi();
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                "§d攥取魂魄 +" + String.format("%.1f", gain) + "（魂力 " + String.format("%.1f", cap.soulPower) + "）"), true);
    }

    @SubscribeEvent
    public static void onTick(net.minecraftforge.event.TickEvent.PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.level().isClientSide) return; // 斗气回复等状态推进只在服务端做
        if (player.level().isClientSide) return;
        var cap = ServerAbilityData.get(player);

        // 打坐：座位实体（骑乘）把玩家钉在蒲团中心，只有按住 Shift 才能下来（2027-01-01 参考洪荒修仙录）
        if (cap.sitting) {
            boolean ridingSeat = player.getVehicle() instanceof com.celestial_sky.battle.entity.SeatEntity;
            if (!ridingSeat) {
                // 座位没了（蒲团被拆、被传送等）：状态复位，避免幽灵打坐
                cap.sitting = false;
                cap.meditating = false;
                player.setPose(net.minecraft.world.entity.Pose.STANDING);
            } else if (player.isShiftKeyDown()) {
                player.stopRiding();
                cap.sitting = false;
                cap.meditating = false;
                player.setPose(net.minecraft.world.entity.Pose.STANDING);
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("§7已起身"), true);
                ServerAbilityData.save(player);
                Network.syncTo(player);
            } else {
                player.setDeltaMovement(0, 0, 0);
                player.fallDistance = 0f;
            }
        }

        // 药浴倒计时
        if (cap.yaoyuTicks > 0) cap.yaoyuTicks--;

        // 寿元消耗：1 年 = 24000 tick；入定时 ×5
        float lifeDrain = (cap.meditating ? 5f : 1f) / 24000f;
        cap.lifespanYears = Math.max(0f, cap.lifespanYears - lifeDrain);
        // 寿元耗尽：缓慢掉血并打断入定
        if (cap.lifespanYears <= 0f) {
            if (cap.meditating) cap.meditating = false;
            if (++cap.lifespanDamageTimer >= 100) {
                cap.lifespanDamageTimer = 0;
                player.hurt(player.damageSources().starve(), 2.0f);
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("§c寿元耗尽，身体正在衰败…"), true);
            }
        } else {
            cap.lifespanDamageTimer = 0;
        }

        // 斗气回复：每 20 tick 结算一次（攒够一次回），客户端只收同步结果
        if (cap.chi < cap.maxChi) {
            cap.chiRegenAccum += cap.chiRegenPerTick() * 20f;
            if (player.tickCount % 20 == 0) {
                cap.chi = Math.min(cap.maxChi, cap.chi + cap.chiRegenAccum);
                cap.chiRegenAccum = 0f;
            }
        } else {
            cap.chiRegenAccum = 0f;
        }
    }
}
