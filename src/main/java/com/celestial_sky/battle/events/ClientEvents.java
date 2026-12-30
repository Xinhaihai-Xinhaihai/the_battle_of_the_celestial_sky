package com.celestial_sky.battle.events;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.input.KeyMappings;
import com.celestial_sky.battle.network.Network;
import com.celestial_sky.battle.ui.AbilityConfigScreen;
import com.celestial_sky.battle.ui.SkillWheelScreen;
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

        // R：释放当前选中的斗技；蓄力斗技需按住 R 蓄力，松开发射（蓄力越久威力越大）
        var sel = ClientAbilityData.CAP.equippedAt(ClientAbilityData.selectedSlot);
        boolean chargeSkill = sel != null && sel.isCharging();
        if (chargeSkill && KeyMappings.CAST.isDown() && mc.screen == null) {
            if (ClientAbilityData.chargingTicks >= 0) ClientAbilityData.chargingTicks++;
            int need = (int) Math.round(sel.chargeSeconds * 20);
            if (ClientAbilityData.chargingTicks >= need && !ClientAbilityData.chargeReleased) {
                Network.channel.sendToServer(new Network.CastSkillPacket(ClientAbilityData.selectedSlot, 1f));
                ClientAbilityData.chargeReleased = true;
            }
        } else {
            if (ClientAbilityData.chargingTicks > 0 && !ClientAbilityData.chargeReleased) {
                // 提前松手：按已蓄比例释放
                float ratio = sel != null && sel.chargeSeconds > 0
                        ? Math.min(1f, ClientAbilityData.chargingTicks / (float) (sel.chargeSeconds * 20)) : 1f;
                if (ratio > 0.05f) Network.channel.sendToServer(new Network.CastSkillPacket(ClientAbilityData.selectedSlot, ratio));
            }
            ClientAbilityData.chargingTicks = 0;
            ClientAbilityData.chargeReleased = false;
            while (KeyMappings.CAST.consumeClick()) {
                Network.channel.sendToServer(new Network.CastSkillPacket(ClientAbilityData.selectedSlot, 1f));
            }
        }

        // V：打开斗技轮盘（鼠标指针选择斗技槽位与页数）
        while (KeyMappings.SWITCH.consumeClick()) {
            mc.setScreen(new com.celestial_sky.battle.ui.SkillWheelScreen());
        }

        // X：入定 / 退出入定
        while (KeyMappings.MEDITATE.consumeClick()) {
            Network.channel.sendToServer(new Network.ToggleMeditatePacket());
        }

        // G：打开总面板
        while (KeyMappings.PANEL.consumeClick()) {
            mc.setScreen(new AbilityConfigScreen());
        }
        com.celestial_sky.battle.client.ClientSkillVfx.tick();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientAbilityData.selectedSlot = 0;
    }

    /** 三维场景渲染斗技特效模型（在粒子阶段之后） */
    @SubscribeEvent
    public static void onRenderLevel(net.minecraftforge.client.event.RenderLevelStageEvent event) {
        if (event.getStage() != net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        com.celestial_sky.battle.client.ClientSkillVfx.render(
                event.getPoseStack(), event.getCamera().getPosition(), event.getPartialTick());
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
