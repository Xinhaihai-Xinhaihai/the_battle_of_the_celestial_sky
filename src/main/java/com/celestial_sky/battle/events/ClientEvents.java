package com.celestial_sky.battle.events;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.input.KeyMappings;
import com.celestial_sky.battle.network.Network;
import com.celestial_sky.battle.ui.CultivationMainScreen;
import com.celestial_sky.battle.ui.SkillWheelScreen;
import com.celestial_sky.battle.ui.SkillWheelRenderer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.common.Mod;
import com.celestial_sky.battle.client.ClientSkillVfx;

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
        // 打坐状态由服务端同步驱动：骑在座位上就不做任何速度干预（骑乘本身锁位），
        // 只有「sitting 但没骑座位」这种残留状态才按服务端下一次同步自动纠正（2027-01-01 v1.2.2 修移速变慢）
        if (mc.player != null && ClientAbilityData.CAP.sitting && mc.player.getVehicle() == null) {
            mc.player.fallDistance = 0f;
        }
        if (mc.player == null || mc.screen != null) {
            // 打开其他界面时若轮盘还开着，恢复鼠标抓取
            if (ClientAbilityData.wheelOpen) {
                ClientAbilityData.wheelOpen = false;
                ClientAbilityData.grabMouseAfterWheel(mc);
            }
            while (KeyMappings.CAST.consumeClick()) {}
            while (KeyMappings.SWITCH.consumeClick()) {}
            while (KeyMappings.PANEL.consumeClick()) {}
            while (KeyMappings.MEDITATE.consumeClick()) {}
            return;
        }

        // R：释放当前选中的斗技；蓄力斗技需按住 R 蓄力，松开发射（蓄力越久威力越大）
        // 未选身份时只拦截 R/X，不要拦截 V 轮盘和 G 面板（2026-12-31 修“轮盘也打不开了”）
        // 未选身份时 R 要给出提示，不能静默吞掉（否则玩家以为放不出来）
        var sel = ClientAbilityData.identityReady()
                ? ClientAbilityData.CAP.equippedAt(ClientAbilityData.selectedSlot) : null;
        boolean chargeSkill = sel != null && sel.isCharging();
        if (!chargeSkill) ClientAbilityData.chargeRingSent = false;
        if (chargeSkill && KeyMappings.CAST.isDown() && mc.screen == null) {
            Vec3 origin = mc.player.position();
            Vec3 aim = mc.player.getEyePosition().add(mc.player.getLookAngle().scale(8.0));
            // 蓄力开始：按技能分发（万剑归宗围剑 / 佛怒火莲掌心火旋涡）
            if (!ClientAbilityData.chargeRingSent) {
                ClientAbilityData.chargeRingSent = true;
                if ("flame_lotus_fury".equals(sel.key)) ClientSkillVfx.spawnFlameLotusCharge(origin, aim, 0f, true);
                else ClientSkillVfx.spawnWanJian(origin, aim, 0f, true);
            }
            // 蓄力期间：每隔几秒补一拨技能专属粒子/剑，蓄力越久越强
            if (ClientAbilityData.chargingTicks % 6 == 0) {
                float p = sel.chargeSeconds > 0
                        ? Math.min(1f, ClientAbilityData.chargingTicks / (float) (sel.chargeSeconds * 20)) : 1f;
                if ("flame_lotus_fury".equals(sel.key)) ClientSkillVfx.spawnFlameLotusCharge(origin, aim, p, false);
                else ClientSkillVfx.spawnWanJian(origin, aim, p, false);
            }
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
            ClientAbilityData.chargeRingSent = false;
            while (KeyMappings.CAST.consumeClick()) {
                if (ClientAbilityData.identityReady()) {
                    Network.channel.sendToServer(new Network.CastSkillPacket(ClientAbilityData.selectedSlot, 1f));
                } else {
                    mc.player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                            "§c请先用轮回罗盘选好身份，再释放斗技（可随时重选）"), true);
                }
            }
        }

        // V：按住显示斗技轮盘；按住期间释放鼠标，镜头不跟着动，用鼠标指针选技能
        boolean vDown = KeyMappings.SWITCH.isDown();
        if (vDown && !ClientAbilityData.wheelOpen) {
            ClientAbilityData.wheelOpen = true;
            ClientAbilityData.wheelOpenTime = System.currentTimeMillis();
            ClientAbilityData.wheelPage = ClientAbilityData.selectedSlot / SkillWheelRenderer.PER_PAGE + 1;
            ClientAbilityData.releaseMouseForWheel(mc);
        } else if (!vDown && ClientAbilityData.wheelOpen) {
            ClientAbilityData.wheelOpen = false;
            // 关键顺序：先算鼠标悬停槽位，再抓回鼠标。
            // 先 grabMouse 会把光标重置回屏幕中心，hoveredSlot 永远算成 -1，导致选不中/切不了槽（2026-12-31 修）
            int hover = -1;
            if (System.currentTimeMillis() - ClientAbilityData.wheelOpenTime >= 100) {
                var w = mc.getWindow();
                hover = SkillWheelRenderer.hoveredSlot(mc, w.getGuiScaledWidth(), w.getGuiScaledHeight());
            }
            ClientAbilityData.grabMouseAfterWheel(mc);
            if (hover >= 0) {
                ClientAbilityData.selectedSlot = hover;
                Network.channel.sendToServer(new Network.SwitchPacket(ClientAbilityData.selectedSlot));
                announceSwitch();
            }
        }
        while (KeyMappings.SWITCH.consumeClick()) {}

        // X：入定 / 退出入定（未选身份不响应）
        while (KeyMappings.MEDITATE.consumeClick()) {
            if (ClientAbilityData.identityReady()) {
                Network.channel.sendToServer(new Network.ToggleMeditatePacket());
            }
        }

        // G：打开总面板（没选身份也能开，但只读）
        while (KeyMappings.PANEL.consumeClick()) {
            mc.setScreen(new CultivationMainScreen());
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

    /** 按住 V 时在 HUD 层画轮盘 */
    @SubscribeEvent
    public static void onRenderOverlay(net.minecraftforge.client.event.RenderGuiOverlayEvent.Post event) {
        if (ClientAbilityData.wheelOpen) {
            var w = event.getWindow();
            SkillWheelRenderer.render(event.getGuiGraphics(), Minecraft.getInstance(),
                    w.getGuiScaledWidth(), w.getGuiScaledHeight());
        }
    }

    /** 轮盘打开时滚轮翻页 */
    @SubscribeEvent
    public static void onScroll(net.minecraftforge.client.event.InputEvent.MouseScrollingEvent event) {
        if (!ClientAbilityData.wheelOpen) return;
        ClientAbilityData.wheelScroll += event.getScrollDelta();
        if (Math.abs(ClientAbilityData.wheelScroll) >= 1.0) {
            int totalPages = Math.max(1, (CelestialSkyAbilityCapability.SLOTS + SkillWheelRenderer.PER_PAGE - 1) / SkillWheelRenderer.PER_PAGE);
            ClientAbilityData.wheelPage = Math.max(1, Math.min(totalPages,
                    ClientAbilityData.wheelPage + (ClientAbilityData.wheelScroll > 0 ? 1 : -1)));
            ClientAbilityData.wheelScroll = 0;
        }
        event.setCanceled(true);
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
