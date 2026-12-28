package com.celestial_sky.battle.events;

import com.celestial_sky.battle.ability.ServerAbilityData;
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

    @SubscribeEvent
    public static void onTick(net.minecraftforge.event.TickEvent.PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.level().isClientSide) return;
        var cap = ServerAbilityData.get(player);
        float regen = cap.chiRegenPerTick();
        if (regen > 0 && cap.chi < cap.maxChi) {
            cap.chi = Math.min(cap.maxChi, cap.chi + regen);
        }
    }
}
