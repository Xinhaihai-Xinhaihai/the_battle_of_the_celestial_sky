package com.celestial_sky.battle.ui;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.registry.Attr;
import com.celestial_sky.battle.registry.Skill;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * HUD 技能栏：屏幕中下方一排 4 个圆角方槽
 *  - 每个槽画属性色边框 + 技能名首字
 *  - 冷却时用深色遮罩从上往下收
 *  - 选中槽发亮 + 上方小三角
 *  - 左侧画斗气条（渐变色）
 *  - 右上角小字显示当前修炼功法
 */
@Mod.EventBusSubscriber(modid = TheBattleOfTheCelestialSky.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class AbilityHud {

    private static final int SLOT = 32;       // 槽位尺寸
    private static final int GAP = 4;         // 槽间距
    private static final int CORNER = 6;      // 圆角半径

    private static final ResourceLocation TEX =
            new ResourceLocation(TheBattleOfTheCelestialSky.MOD_ID, "textures/gui/hud.png");

    /** 轮盘半径（槽心到中心） */
    private static final int WHEEL_R = 68;
    /** 每页槽数 */
    public static final int PER_PAGE = 8;

    public static final IGuiOverlay OVERLAY = (gui, gg, partialTick, width, height) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (mc.screen instanceof AbilityConfigScreen) return; // 面板打开时不重复画\n        if (mc.screen instanceof SkillWheelScreen) return; // 轮盘(V)打开时不重复画

        CelestialSkyAbilityCapability cap = ClientAbilityData.CAP;
        long now = mc.level == null ? 0 : mc.level.getGameTime();

        int slots = CelestialSkyAbilityCapability.SLOTS;
        int totalPages = Math.max(1, (slots + PER_PAGE - 1) / PER_PAGE);
        int page = Math.min(totalPages, ClientAbilityData.selectedSlot / PER_PAGE + 1);
        int pageStart = (page - 1) * PER_PAGE;
        int count = Math.min(PER_PAGE, slots - pageStart);

        // ===== 轮盘中心：屏幕中下 =====
        int cx = width / 2;
        int cy = height - 112;

        // 半透明圆底盘
        for (int dy = -WHEEL_R - SLOT / 2 - 6; dy <= WHEEL_R + SLOT / 2 + 6; dy++) {
            int w = (int) Math.sqrt(Math.max(0, (WHEEL_R + SLOT / 2 + 6) * (WHEEL_R + SLOT / 2 + 6) - dy * dy));
            gg.fill(cx - w, cy + dy, cx + w, cy + dy + 1, 0x44000000);
        }

        // ===== 轮盘槽位：从正上方顺时针排 =====
        for (int i = 0; i < count; i++) {
            int abs = pageStart + i;
            double ang = -Math.PI / 2 + (2 * Math.PI * i / count);
            int x = cx + (int) Math.round(Math.cos(ang) * WHEEL_R) - SLOT / 2;
            int y = cy + (int) Math.round(Math.sin(ang) * WHEEL_R) - SLOT / 2;
            Skill s = cap.equippedAt(abs);
            int borderColor = s != null ? s.attr.color() : 0xFF888888;
            boolean selected = abs == ClientAbilityData.selectedSlot;

            fillRounded(gg, x, y, SLOT, SLOT, CORNER, 0xCC101018);
            drawRoundedOutline(gg, x, y, SLOT, SLOT, CORNER, selected ? 0xFFFFFFFF : withAlpha(borderColor, 0xFF));
            if (selected) drawRoundedOutline(gg, x - 1, y - 1, SLOT + 2, SLOT + 2, CORNER + 1, 0xFFFFFFAA);

            if (s != null) {
                com.celestial_sky.battle.client.SkillIcons.draw(gg, s, x + 2, y + 2, SLOT - 4);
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
            // 槽位序号
            gg.drawString(mc.font, String.valueOf(abs + 1), x + 2, y - 1, 0xCCCCCC, false);
        }

        // 中心：当前选中斗技名 + 页数
        Skill sel = cap.equippedAt(ClientAbilityData.selectedSlot);
        gg.drawCenteredString(mc.font, "§e第 " + page + "/" + totalPages + " 页", cx, cy - 10, 0xFFFFFF);
        gg.drawCenteredString(mc.font, sel != null ? "§b" + sel.displayName : "§7空槽", cx, cy + 1, 0xFFFFFF);

        // 蓄力条
        if (sel != null && sel.isCharging()) {
            if (ClientAbilityData.chargingTicks < 0) ClientAbilityData.chargingTicks = 0;
            int need = (int) Math.round(sel.chargeSeconds * 20);
            float ratio = need <= 0 ? 1f : Math.min(1f, Math.max(0, ClientAbilityData.chargingTicks) / (float) need);
            int barW = 70, barH = 5;
            int bx = cx - barW / 2, by = cy + 14;
            gg.fill(bx, by, bx + barW, by + barH, 0xAA000000);
            gg.fill(bx, by, bx + (int) (barW * ratio), by + barH, ratio >= 1f ? 0xFFFFD84A : 0xFF4AD8F0);
            gg.drawCenteredString(mc.font, ratio >= 1f ? "§e蓄力完成！松开释放" : "§b蓄力中…", cx, by + 7, 0xFFFFFF);
        }

        // ===== 左侧：斗气条 + 页数页码 =====
        int barW = 8, barH = SLOT + 16;
        int bx = cx - WHEEL_R - SLOT - 36, by = cy - barH / 2;
        fillRounded(gg, bx, by, barW, barH, 4, 0x88000000);
        float frac = cap.chiPercent();
        int fillH = (int) ((barH - 4) * frac);
        int col = lerpColor(0xFFB03050, 0xFF4AD8F0, frac);
        fillRounded(gg, bx + 2, by + 2 + (barH - 4 - fillH), barW - 4, fillH, 2, col);
        gg.drawCenteredString(mc.font, String.format("%.0f", cap.chi), bx + barW / 2, by + barH + 2, 0xFF9FE8FF);

        // 页码（左侧竖排：第几页 / 共几页）
        int px = bx - 26;
        gg.drawString(mc.font, "§7第", px, cy - 14, 0xFFFFFF, true);
        gg.drawString(mc.font, "§f" + page, px + 2, cy - 4, 0xFFFFFF, true);
        gg.drawString(mc.font, "§7页", px, cy + 7, 0xFFFFFF, true);
        gg.drawString(mc.font, "§8/" + totalPages, px, cy + 17, 0x888888, true);

        // ===== 右侧信息 =====
        int rx = cx + WHEEL_R + SLOT / 2 + 24;
        Skill passive = cap.activePassiveSkill();
        String passiveText = passive != null
                ? "§6功法§f: " + passive.displayName
                : "§7未修炼功法";
        gg.drawString(mc.font, passiveText, rx, cy - 26, 0xFFFFFF, true);
        gg.drawString(mc.font, "§e境界 §f" + cap.realmName(), rx, cy - 14, 0xFFFFFF, true);
        gg.drawString(mc.font, "§a寿元 §f" + String.format("%.1f", cap.lifespanYears) + " §7年", rx, cy - 2, 0xFFFFFF, true);
        gg.drawString(mc.font, "§c体魄 §f" + (int) cap.bodyStrength + " 级", rx, cy + 10, 0xFFFFFF, true);
        if (cap.yaoyuTicks > 0) gg.drawString(mc.font, "§b药浴 §f" + (cap.yaoyuTicks / 20) + "s", rx, cy + 22, 0xFFFFFF, true);
        else if (cap.meditating) gg.drawString(mc.font, "§d入定中", rx, cy + 22, 0xFFFFFF, true);
        else if (cap.sitting) gg.drawString(mc.font, "§d打坐中", rx, cy + 22, 0xFFFFFF, true);
        gg.drawString(mc.font, "§7[R释放] [V轮盘] [X入定] [G面板]", cx - WHEEL_R - SLOT - 30, cy + barH / 2 + 20, 0xFFAAAAAA, true);
    };

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("ability_hud", OVERLAY);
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

    /** 画一个实心圆角矩形（逐行近似） */
    private static void fillRounded(GuiGraphics gg, int x, int y, int w, int h, int r, int argb) {
        if (w <= 0 || h <= 0) return;
        r = Math.min(r, Math.min(w / 2, h / 2));
        // 中间矩形
        gg.fill(x + r, y, x + w - r, y + h, argb);
        gg.fill(x, y + r, x + r, y + h - r, argb);
        gg.fill(x + w - r, y + r, x + w, y + h - r, argb);
        // 四角（用小阶梯近似圆弧）
        for (int i = 0; i < r; i++) {
            int inset = r - (int) Math.round(Math.sqrt((double) r * r - (double) (r - i - 0.5) * (r - i - 0.5)));
            // 上左
            gg.fill(x + r - inset - i, y + i, x + r, y + i + 1, argb);
            // 上右
            gg.fill(x + w - r, y + i, x + w - r + inset + i, y + i + 1, argb);
            // 下左
            gg.fill(x + r - inset - i, y + h - i - 1, x + r, y + h - i, argb);
            // 下右
            gg.fill(x + w - r, y + h - i - 1, x + w - r + inset + i, y + h - i, argb);
        }
    }

    /** 画圆角描边（外实内空，简单画法：先画实色，再挖中间） */
    private static void drawRoundedOutline(GuiGraphics gg, int x, int y, int w, int h, int r, int argb) {
        r = Math.min(r, Math.min(w / 2, h / 2));
        // 上下横边
        gg.fill(x + r, y, x + w - r, y + 1, argb);
        gg.fill(x + r, y + h - 1, x + w - r, y + h, argb);
        // 左右竖边
        gg.fill(x, y + r, x + 1, y + h - r, argb);
        gg.fill(x + w - 1, y + r, x + w, y + h - r, argb);
        // 四角弧线
        for (int i = 0; i < r; i++) {
            int off = r - (int) Math.round(Math.sqrt((double) r * r - (double) (r - i - 0.5) * (r - i - 0.5)));
            gg.fill(x + r - off - i, y + i, x + r - off - i + 1, y + i + 1, argb);
            gg.fill(x + w - r + off + i - 1, y + i, x + w - r + off + i, y + i + 1, argb);
            gg.fill(x + r - off - i, y + h - i - 1, x + r - off - i + 1, y + h - i, argb);
            gg.fill(x + w - r + off + i - 1, y + h - i - 1, x + w - r + off + i, y + h - i, argb);
        }
    }
}
