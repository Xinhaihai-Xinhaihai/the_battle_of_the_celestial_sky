package com.celestial_sky.battle.ui;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.registry.Skill;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 当前选中斗技查看面板（2026-12-31 心海海要求）。
 * 画在物品栏左侧，不重叠、位置和宽度随屏幕自适应。
 */
@Mod.EventBusSubscriber(modid = TheBattleOfTheCelestialSky.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CurrentSkillPanel {

    /** 原版物品栏宽 182、高 22（9 格 × 20 + 上下 1px） */
    private static final int INV_W = 182;
    private static final int INV_H = 22;
    private static final int PAD = 6;

    /** 默认打开：进游戏就在物品栏左侧显示当前选中斗技（2026-12-31 心海海要求） */
    private static boolean open = true;
    private static long openedAt = 0;

    public static boolean isOpen() { return open; }
    public static void open(Minecraft mc) { open = true; openedAt = System.currentTimeMillis(); }
    public static void close() { open = false; }

    public static final IGuiOverlay OVERLAY = (gui, gg, partialTick, width, height) -> {
        Minecraft mc = Minecraft.getInstance();
        if (!open) return;
        if (mc.player == null || mc.options.hideGui) return;

        Skill s = ClientAbilityData.CAP.equippedAt(ClientAbilityData.selectedSlot);
        int invX = (width - INV_W) / 2;
        int invY = height - INV_H;

        // 自适应宽度：按最长文字量出来，最少 70，最多 160
        String line1 = s != null ? s.displayName : "空槽位";
        String line2 = s != null ? s.attr.title() + "·" + s.rank.title() : "未装配斗技";
        String line3 = s != null ? "耗斗气 " + (int) ClientAbilityData.CAP.cost(s) : "";
        String line4 = "";
        if (s != null) {
            long now = mc.level == null ? 0 : mc.level.getGameTime();
            long left = ClientAbilityData.CAP.remainingCooldownTicks(s.key, now);
            if (left > 0) line4 = String.format("冷却 %.1fs", left / 20f);
        }
        int w = Math.max(mc.font.width(line1), mc.font.width(line2)) + PAD * 2;
        w = Math.max(w, 70);
        w = Math.min(w, 160);
        if (mc.font.width(line3) + PAD * 2 > w) w = Math.min(160, mc.font.width(line3) + PAD * 2);
        int h = PAD * 2 + mc.font.lineHeight * 2 + (s != null ? mc.font.lineHeight + 2 : 0);
        if (!line4.isEmpty()) h += mc.font.lineHeight + 2;

        // 默认贴在物品栏左侧、底部与物品栏上沿对齐（不再贴屏幕最底，避免被物品栏/底部导航栏挡住）
        // 左边放不下就挪到物品栏正上方，保证不重叠（2026-12-31 修被导航栏挡住）
        int x = invX - w - 4;
        int y = invY - h - 2;
        if (x < 2) {
            x = Math.max(2, (width - w) / 2);
            y = invY - h - 4;
        }
        if (y < 2) y = 2;

        gg.fill(x, y, x + w, y + h, 0xAA000000);
        gg.renderOutline(x, y, w, h, 0xAA8A6A3A);
        int ty = y + PAD;
        gg.drawString(mc.font, "§7当前斗技", x + PAD, ty, 0xFFFFFF, false);
        ty += mc.font.lineHeight;
        gg.drawString(mc.font, (s != null ? "§b" + line1 : "§7" + line1), x + PAD, ty, 0xFFFFFF, false);
        ty += mc.font.lineHeight;
        gg.drawString(mc.font, "§8" + line2, x + PAD, ty, 0xFFFFFF, false);
        if (s != null) {
            ty += mc.font.lineHeight + 2;
            gg.drawString(mc.font, "§e" + line3, x + PAD, ty, 0xFFFFFF, false);
            if (!line4.isEmpty()) {
                ty += mc.font.lineHeight + 2;
                gg.drawString(mc.font, "§6" + line4, x + PAD, ty, 0xFFFFFF, false);
            }
        }
    };

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("current_skill_panel", OVERLAY);
    }
}
