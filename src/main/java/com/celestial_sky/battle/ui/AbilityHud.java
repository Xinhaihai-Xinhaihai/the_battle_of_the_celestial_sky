package com.celestial_sky.battle.ui;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.client.SkillIcons;
import com.celestial_sky.battle.registry.Skill;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 常驻 HUD：屏幕下方一排 8 个圆角方槽（当前页），左侧斗气条。
 * 斗技轮盘不常驻，只在按住 V 时由 SkillWheelScreen 显示。
 */
@Mod.EventBusSubscriber(modid = TheBattleOfTheCelestialSky.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class AbilityHud {

    /** 常驻修炼 HUD 开关（2026-12-31 心海海要求默认不显示） */
    public static boolean enabled = false;

    public static final int PER_PAGE = 8;
    private static final int SLOT = 24;
    private static final int GAP = 4;
    private static final int CORNER = 5;

    public static final IGuiOverlay OVERLAY = (gui, gg, partialTick, width, height) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (mc.screen != null) return; // 任何界面（含 V 轮盘）打开时不画常驻 HUD
        if (ClientAbilityData.wheelOpen) return; // V 轮盘显示时不画 HUD，避免轮盘被盖住

        CelestialSkyAbilityCapability cap = ClientAbilityData.CAP;
        long now = mc.level == null ? 0 : mc.level.getGameTime();

        int slots = CelestialSkyAbilityCapability.SLOTS;
        int totalPages = Math.max(1, (slots + PER_PAGE - 1) / PER_PAGE);
        int page = Math.min(totalPages, ClientAbilityData.selectedSlot / PER_PAGE + 1);
        int pageStart = (page - 1) * PER_PAGE;
        int count = Math.min(PER_PAGE, slots - pageStart);

        int rowW = count * SLOT + (count - 1) * GAP;
        int cx = width / 2;
        int y = height - 46;
        int x0 = cx - rowW / 2;

        // 半透明底
        fillRounded(gg, x0 - 6, y - 6, rowW + 12, SLOT + 12, 6, 0x55000000);

        for (int i = 0; i < count; i++) {
            int abs = pageStart + i;
            int x = x0 + i * (SLOT + GAP);
            Skill s = cap.equippedAt(abs);
            boolean selected = abs == ClientAbilityData.selectedSlot;
            int borderColor = s != null ? s.attr.color() : 0xFF888888;

            fillRounded(gg, x, y, SLOT, SLOT, CORNER, selected ? 0xFF2A3A2A : 0xCC101018);
            drawRoundedOutline(gg, x, y, SLOT, SLOT, CORNER, selected ? 0xFFFFFFFF : withAlpha(borderColor, 0xFF));
            if (selected) drawRoundedOutline(gg, x - 1, y - 1, SLOT + 2, SLOT + 2, CORNER + 1, 0xFFFFFFAA);

            if (s != null) {
                SkillIcons.draw(gg, s, x + 2, y + 2, SLOT - 4);
                long left = cap.remainingCooldownTicks(s.key, now);
                long total = (long) (cap.cooldownSeconds(s) * 20.0);
                if (total > 0 && left > 0) {
                    float frac = left / (float) total;
                    int maskH = (int) (SLOT * frac);
                    fillRounded(gg, x, y + SLOT - maskH, SLOT, maskH, Math.min(CORNER, maskH / 2), 0x88000000);
                    gg.drawCenteredString(mc.font, String.format("%.1f", left / 20f), x + SLOT / 2, y + SLOT / 2 - 4, 0xFFFFFF55);
                }
                if (cap.chi < cap.cost(s)) gg.fill(x, y, x + SLOT, y + SLOT, 0x55000000);
            } else {
                gg.drawCenteredString(mc.font, String.valueOf(abs + 1), x + SLOT / 2, y + (SLOT - 8) / 2, 0xFF666666);
            }
            gg.drawString(mc.font, String.valueOf(abs + 1), x + 2, y + 1, 0xCCCCCC, false);
        }

        // 选中斗技名
        Skill sel = cap.equippedAt(ClientAbilityData.selectedSlot);
        gg.drawCenteredString(mc.font, (sel != null ? "§b" + sel.displayName : "§7空槽") + " §7(" + page + "/" + totalPages + "页)", cx, y - 14, 0xFFFFFF);

        // 蓄力条
        if (sel != null && sel.isCharging()) {
            if (ClientAbilityData.chargingTicks < 0) ClientAbilityData.chargingTicks = 0;
            int need = (int) Math.round(sel.chargeSeconds * 20);
            float ratio = need <= 0 ? 1f : Math.min(1f, Math.max(0, ClientAbilityData.chargingTicks) / (float) need);
            int barW = 70, barH = 5;
            int bx = cx - barW / 2, by = y + SLOT + 6;
            gg.fill(bx, by, bx + barW, by + barH, 0xAA000000);
            gg.fill(bx, by, bx + (int) (barW * ratio), by + barH, ratio >= 1f ? 0xFFFFD84A : 0xFF4AD8F0);
        }

        // 左侧斗气条
        int barW = 8, barH = SLOT + 8;
        int bx = x0 - 6 - 8 - 6, by = y - 4;
        fillRounded(gg, bx, by, barW, barH, 4, 0x88000000);
        float frac = cap.chiPercent();
        int fillH = (int) ((barH - 4) * frac);
        int col = lerpColor(0xFFB03050, 0xFF4AD8F0, frac);
        fillRounded(gg, bx + 2, by + 2 + (barH - 4 - fillH), barW - 4, fillH, 2, col);
        gg.drawCenteredString(mc.font, String.format("%.0f", cap.chi), bx + barW / 2, by - 10, 0xFF9FE8FF);

        // 右侧信息
        int rx = x0 + rowW + 14;
        Skill passive = cap.activePassiveSkill();
        gg.drawString(mc.font, passive != null ? "§6功法§f: " + passive.displayName : "§7未修炼功法", rx, y - 4, 0xFFFFFF, true);
        gg.drawString(mc.font, "§e境界 §f" + cap.realmName(), rx, y + 8, 0xFFFFFF, true);
        gg.drawString(mc.font, "§a寿元 §f" + String.format("%.1f", cap.lifespanYears) + " §7年", rx, y + 20, 0xFFFFFF, true);
        if (cap.yaoyuTicks > 0) gg.drawString(mc.font, "§b药浴 §f" + (cap.yaoyuTicks / 20) + "s", rx, y + 32, 0xFFFFFF, true);
        else if (cap.meditating || cap.sitting) gg.drawString(mc.font, "§d打坐中", rx, y + 32, 0xFFFFFF, true);

        gg.drawString(mc.font, "§7[R释放] [V轮盘] [X入定] [G面板]", cx - rowW / 2, y + SLOT + 16, 0xFFAAAAAA, true);
    };

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        if (enabled) event.registerAboveAll("ability_hud", OVERLAY);
    }

    // ===== 绘制辅助 =====

    private static int withAlpha(int rgb, int a) {
        return (a << 24) | (rgb & 0x00FFFFFF);
    }

    private static int lerpColor(int from, int to, float t) {
        t = Mth.clamp(t, 0f, 1f);
        int ar = (from >> 16) & 0xFF, ag = (from >> 8) & 0xFF, ab = from & 0xFF;
        int br = (to >> 16) & 0xFF, bg = (to >> 8) & 0xFF, bb = to & 0xFF;
        int r = (int) (ar + (br - ar) * t), g = (int) (ag + (bg - ag) * t), b = (int) (ab + (bb - ab) * t);
        return (r << 16) | (g << 8) | b;
    }

    private static void fillRounded(GuiGraphics gg, int x, int y, int w, int h, int r, int argb) {
        if (w <= 0 || h <= 0) return;
        r = Math.min(r, Math.min(w / 2, h / 2));
        gg.fill(x + r, y, x + w - r, y + h, argb);
        gg.fill(x, y + r, x + r, y + h - r, argb);
        gg.fill(x + w - r, y + r, x + w, y + h - r, argb);
        for (int i = 0; i < r; i++) {
            int inset = r - (int) Math.round(Math.sqrt((double) r * r - (double) (r - i - 0.5) * (r - i - 0.5)));
            gg.fill(x + r - inset - i, y + i, x + r, y + i + 1, argb);
            gg.fill(x + w - r, y + i, x + w - r + inset + i, y + i + 1, argb);
            gg.fill(x + r - inset - i, y + h - i - 1, x + r, y + h - i, argb);
            gg.fill(x + w - r, y + h - i - 1, x + w - r + inset + i, y + h - i, argb);
        }
    }

    private static void drawRoundedOutline(GuiGraphics gg, int x, int y, int w, int h, int r, int argb) {
        r = Math.min(r, Math.min(w / 2, h / 2));
        gg.fill(x + r, y, x + w - r, y + 1, argb);
        gg.fill(x + r, y + h - 1, x + w - r, y + h, argb);
        gg.fill(x, y + r, x + 1, y + h - r, argb);
        gg.fill(x + w - 1, y + r, x + w, y + h - r, argb);
        for (int i = 0; i < r; i++) {
            int off = r - (int) Math.round(Math.sqrt((double) r * r - (double) (r - i - 0.5) * (r - i - 0.5)));
            gg.fill(x + r - off - i, y + i, x + r - off - i + 1, y + i + 1, argb);
            gg.fill(x + w - r + off + i - 1, y + i, x + w - r + off + i, y + i + 1, argb);
            gg.fill(x + r - off - i, y + h - i - 1, x + r - off - i + 1, y + h - i, argb);
            gg.fill(x + w - r + off + i - 1, y + h - i - 1, x + w - r + off + i, y + h - i, argb);
        }
    }
}
