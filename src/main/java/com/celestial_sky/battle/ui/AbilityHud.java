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

    private static final int SLOT = 24;       // 槽位尺寸
    private static final int GAP = 4;         // 槽间距
    private static final int CORNER = 5;      // 圆角半径

    private static final ResourceLocation TEX =
            new ResourceLocation(TheBattleOfTheCelestialSky.MOD_ID, "textures/gui/hud.png");

    public static final IGuiOverlay OVERLAY = (gui, gg, partialTick, width, height) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (mc.screen instanceof AbilityConfigScreen) return; // 面板打开时不重复画

        CelestialSkyAbilityCapability cap = ClientAbilityData.CAP;
        long now = mc.level == null ? 0 : mc.level.getGameTime();

        int totalW = CelestialSkyAbilityCapability.SLOTS * SLOT + (CelestialSkyAbilityCapability.SLOTS - 1) * GAP;
        int cx = width / 2;
        int y = height - 52;
        int x0 = cx - totalW / 2;

        // ===== 背景半透明底板 =====
        fillRounded(gg, x0 - 8, y - 8, totalW + 16, SLOT + 16, 8, 0x66000000);

        // ===== 4 个斗技槽 =====
        for (int i = 0; i < CelestialSkyAbilityCapability.SLOTS; i++) {
            int x = x0 + i * (SLOT + GAP);
            Skill s = cap.equippedAt(i);
            int borderColor = s != null ? s.attr.color() : 0xFF888888;
            boolean selected = i == ClientAbilityData.selectedSlot;

            // 槽底
            fillRounded(gg, x, y, SLOT, SLOT, CORNER, 0xAA101018);
            // 边框（选中加亮）
            if (selected) {
                drawRoundedOutline(gg, x - 1, y - 1, SLOT + 2, SLOT + 2, CORNER + 1, borderColor);
            }
            drawRoundedOutline(gg, x, y, SLOT, SLOT, CORNER, selected ? 0xFFFFFFFF : withAlpha(borderColor, 0xFF));

            if (s != null) {
                // 技能图标
                com.celestial_sky.battle.client.SkillIcons.draw(gg, s, x + 2, y + 2, SLOT - 4);
                // 冷却遮罩
                long left = cap.remainingCooldownTicks(s.key, now);
                long total = (long) (cap.cooldownSeconds(s) * 20.0);
                if (total > 0 && left > 0) {
                    float frac = left / (float) total;
                    int maskH = (int) (SLOT * frac);
                    fillRounded(gg, x, y + SLOT - maskH, SLOT, maskH, Math.min(CORNER, maskH / 2), 0x88000000);
                    // 冷却剩余秒数
                    float secs = left / 20f;
                    gg.drawCenteredString(mc.font, String.format("%.1f", secs), x + SLOT / 2, y + SLOT / 2 - 4, 0xFFFFFF55);
                }

                // 斗气不足时整体变暗
                if (cap.chi < cap.cost(s)) {
                    gg.fill(x, y, x + SLOT, y + SLOT, 0x55000000);
                }
            } else {
                gg.drawCenteredString(mc.font, String.valueOf(i + 1), x + SLOT / 2, y + (SLOT - 8) / 2, 0xFF666666);
            }
        }

        // ===== 选中槽上方小三角 =====
        int sx = x0 + ClientAbilityData.selectedSlot * (SLOT + GAP) + SLOT / 2;
        for (int d = 0; d < 4; d++) {
            gg.fill(sx - d, y - 9 + d, sx + d + 1, y - 8 + d, 0xFFFFFF88);
        }

        // ===== 左侧斗气条 =====
        int barW = 8, barH = SLOT + 16;
        int bx = x0 - 24, by = y - 8;
        fillRounded(gg, bx, by, barW, barH, 4, 0x88000000);
        float frac = cap.chiPercent();
        int fillH = (int) ((barH - 4) * frac);
        // 渐变：低血偏暗红，高满偏青蓝
        int col = lerpColor(0xFFB03050, 0xFF4AD8F0, frac);
        fillRounded(gg, bx + 2, by + 2 + (barH - 4 - fillH), barW - 4, fillH, 2, col);

        // 斗气数字
        gg.drawCenteredString(mc.font, String.format("%.0f", cap.chi), bx + barW / 2, by + barH + 2, 0xFF9FE8FF);

        // ===== 右侧当前修炼功法 =====
        Skill passive = cap.activePassiveSkill();
        String passiveText = passive != null
                ? "§6功法§f: " + passive.displayName + " §7(" + passive.rank.title() + ")"
                : "§7未修炼功法";
        gg.drawString(mc.font, passiveText, x0 + totalW + 14, y + 2, 0xFFFFFF, true);
        // 下一槽位提示
        gg.drawString(mc.font, "§7[R释放] [V切换] [G面板]", x0 + totalW + 14, y + 14, 0xFFAAAAAA, true);
        // 境界显示
        gg.drawString(mc.font, "§e境界 §f" + cap.realmName(), x0 + totalW + 14, y + 26, 0xFFFFFF, true);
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
