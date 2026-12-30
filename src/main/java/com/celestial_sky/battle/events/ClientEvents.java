package com.celestial_sky.battle.events;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.input.KeyMappings;
import com.celestial_sky.battle.network.Network;
import com.celestial_sky.battle.ui.AbilityConfigScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 客户端事件：按键注册、R/V/G 响应 */
@Mod.EventBusSubscriber(modid = "the_battle_of_the_celestial_sky", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ClientEvents {

    @Mod.EventBusSubscriber(modid = "the_battle_of_the_celestial_sky", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBus {
        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            for (KeyMapping km : KeyMappings.ALL) event.register(km);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            while (KeyMappings.CAST.consumeClick()) {}
            while (KeyMappings.SWITCH.consumeClick()) {}
            while (KeyMappings.PANEL.consumeClick()) {}
            while (KeyMappings.MEDITATE.consumeClick()) {}
            return;
        }

        // R：释放当前选中的斗技
        while (KeyMappings.CAST.consumeClick()) {
            Network.channel.sendToServer(new Network.CastSkillPacket(ClientAbilityData.selectedSlot));
        }

        // V：在 4 个斗技槽之间循环切换
        while (KeyMappings.SWITCH.consumeClick()) {
            ClientAbilityData.selectedSlot = (ClientAbilityData.selectedSlot + 1) % CelestialSkyAbilityCapability.SLOTS;
            announceSwitch();
            Network.channel.sendToServer(new Network.SwitchPacket(ClientAbilityData.selectedSlot));
        }

        // X：入定 / 退出入定
        while (KeyMappings.MEDITATE.consumeClick()) {
            Network.channel.sendToServer(new Network.ToggleMeditatePacket());
        }

        // G：打开总面板
        while (KeyMappings.PANEL.consumeClick()) {
            mc.setScreen(new AbilityConfigScreen());
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientAbilityData.selectedSlot = 0;
    }

    /** 切换槽位时在物品栏上方提示当前技能名 */
    public static void announceSwitch() {
        var s = ClientAbilityData.CAP.equippedAt(ClientAbilityData.selectedSlot);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        String text = s != null
                ? "§b" + s.displayName + " §7[" + s.attr.title() + "·" + s.rank.title() + "]"
                : "§7空槽位 " + (ClientAbilityData.selectedSlot + 1);
        mc.player.displayClientMessage(net.minecraft.network.chat.Component.literal(text), true);
    }
}
