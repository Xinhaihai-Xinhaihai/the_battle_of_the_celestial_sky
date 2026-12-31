package com.celestial_sky.battle.ui;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.client.SkillIcons;
import com.celestial_sky.battle.registry.Skill;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * 按住 V 显示的斗技轮盘（不打开 Screen，不暂停、不抢 ESC）：
 * 鼠标指向某个槽位即高亮，松开 V 时选中，松开就消失。
 */
public final class SkillWheelRenderer {

    /** 一页 16 槽（56 槽分 4 页），环形排布 */
    public static final int PER_PAGE = 16;
    private static final int SLOT = 28;
    private static final int RADIUS = 92;

    private SkillWheelRenderer() {}

    /** 计算鼠标当前悬停的绝对槽位，-1 表示没指到 */
    public static int hoveredSlot(Minecraft mc, int width, int height) {
        int cx = width / 2, cy = height / 2;
        double mx = mc.mouseHandler.xpos() * width / (double) mc.getWindow().getScreenWidth();
        double my = mc.mouseHandler.ypos() * height / (double) mc.getWindow().getScreenHeight();
        int page = Math.max(1, ClientAbilityData.wheelPage);
        // 先判中心空位（中心圆内不选中）
        double dc = Math.hypot(mx - cx, my - cy);
        if (dc < RADIUS * 0.35) return -1;
        int start = (page - 1) * PER_PAGE;
        for (int i = 0; i < PER_PAGE; i++) {
            int abs = start + i;
            if (abs >= CelestialSkyAbilityCapability.SLOTS) break;
            double ang = -Math.PI / 2 + (2 * Math.PI * i / PER_PAGE);
            double x = cx + Math.cos(ang) * RADIUS, y = cy + Math.sin(ang) * RADIUS;
            if (mx >= x - SLOT / 2 && mx < x + SLOT / 2 && my >= y - SLOT / 2 && my < y + SLOT / 2) {
                return abs;
            }
        }
        return -1;
    }

    public static void render(GuiGraphics gg, Minecraft mc, int width, int height) {
        int cx = width / 2, cy = height / 2;
        int slots = CelestialSkyAbilityCapability.SLOTS;
        int totalPages = Math.max(1, (slots + PER_PAGE - 1) / PER_PAGE);
        int page = Math.max(1, Math.min(totalPages, ClientAbilityData.wheelPage));
        int start = (page - 1) * PER_PAGE;
        int hover = hoveredSlot(mc, width, height);

        // 半透明底盘：外圈金边，中心留空
        int outer = RADIUS + SLOT / 2 + 12;
        gg.fill(cx - outer, cy - outer, cx + outer, cy + outer, 0x77000000);
        gg.renderOutline(cx - outer, cy - outer, outer * 2, outer * 2, 0xAA8A6A3A);
        gg.renderOutline(cx - outer + 1, cy - outer + 1, outer * 2 - 2, outer * 2 - 2, 0x553A2E1A);
        // 中心圆
        gg.fill(cx - 34, cy - 34, cx + 34, cy + 34, 0xCC101018);
        gg.renderOutline(cx - 34, cy - 34, 68, 68, 0xFFD6B06A);
        gg.drawCenteredString(mc.font, "§e" + page + "/" + totalPages, cx, cy - 10, 0xFFFFFF);
        gg.drawCenteredString(mc.font, "§7滚轮翻页", cx, cy + 2, 0xAAAAAA);

        for (int i = 0; i < PER_PAGE; i++) {
            int abs = start + i;
            if (abs >= slots) break;
            double ang = -Math.PI / 2 + (2 * Math.PI * i / PER_PAGE);
            int x = cx + (int) Math.round(Math.cos(ang) * RADIUS) - SLOT / 2;
            int y = cy + (int) Math.round(Math.sin(ang) * RADIUS) - SLOT / 2;
            Skill s = ClientAbilityData.CAP.equippedAt(abs);
            boolean isHover = abs == hover;
            boolean selected = abs == ClientAbilityData.selectedSlot;
            int border = s != null ? s.attr.color() : 0xFF888888;

            gg.fill(x, y, x + SLOT, y + SLOT, isHover ? 0xFF2A4A2A : 0xCC101018);
            gg.renderOutline(x, y, SLOT, SLOT, selected ? 0xFFFFFFFF : border);
            if (isHover) gg.renderOutline(x - 1, y - 1, SLOT + 2, SLOT + 2, 0xFFFFFFAA);

            if (s != null) {
                SkillIcons.draw(gg, s, x + 3, y + 3, SLOT - 6);
                gg.drawString(mc.font, String.valueOf(abs + 1), x + 2, y + 2, 0xFFFFFF, true);
            } else {
                gg.drawCenteredString(mc.font, String.valueOf(abs + 1), x + SLOT / 2, y + SLOT / 2 - 4, 0xFF666666);
            }
        }

        // 悬停名字（放在中心圆下方，不挡槽位）
        if (hover >= 0) {
            Skill hs = ClientAbilityData.CAP.equippedAt(hover);
            gg.drawCenteredString(mc.font, hs != null ? "§b" + hs.displayName : "§7空槽位", cx, cy + 40, 0xFFFFFF);
        }
    }
}
