package com.celestial_sky.battle.ui;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.client.SkillIcons;
import com.celestial_sky.battle.network.Network;
import com.celestial_sky.battle.registry.Skill;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * V 键轮盘：鼠标指针出现，可悬停预览斗技，点击选择斗技槽位；
 * 左侧「上一页 / 下一页」按钮切换斗技页数。
 */
public class SkillWheelScreen extends Screen {

    private static final int SLOT = 30;
    private static final int RADIUS = 66;
    public static final int PER_PAGE = 8;

    private int page = 1;

    public SkillWheelScreen() {
        super(Component.literal("选择斗技"));
        page = ClientAbilityData.selectedSlot / PER_PAGE + 1;
    }

    private int totalPages() {
        return Math.max(1, (CelestialSkyAbilityCapability.SLOTS + PER_PAGE - 1) / PER_PAGE);
    }

    private int[] slotPos(int index, int cx, int cy) {
        double ang = -Math.PI / 2 + (2 * Math.PI * index / PER_PAGE);
        int x = cx + (int) Math.round(Math.cos(ang) * RADIUS);
        int y = cy + (int) Math.round(Math.sin(ang) * RADIUS);
        return new int[]{x - SLOT / 2, y - SLOT / 2};
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        renderBackground(gg);
        int cx = this.width / 2;
        int cy = this.height / 2;
        int tp = totalPages();
        page = Math.max(1, Math.min(tp, page));
        int start = (page - 1) * PER_PAGE;

        // 底盘
        gg.fill(cx - RADIUS - 40, cy - RADIUS - 40, cx + RADIUS + 40, cy + RADIUS + 40, 0x66000000);

        // 页数文字
        gg.drawCenteredString(this.font, "§e第 " + page + "/" + tp + " 页", cx, cy - 10, 0xFFFFFF);
        gg.drawCenteredString(this.font, "§7左键选择槽位 · ESC 关闭", cx, cy + 12, 0xAAAAAA);

        for (int i = 0; i < PER_PAGE; i++) {
            int abs = start + i;
            if (abs >= CelestialSkyAbilityCapability.SLOTS) break;
            int[] p = slotPos(i, cx, cy);
            int x = p[0], y = p[1];
            Skill s = ClientAbilityData.CAP.equippedAt(abs);
            boolean hover = mouseX >= x && mouseX < x + SLOT && mouseY >= y && mouseY < y + SLOT;
            boolean selected = abs == ClientAbilityData.selectedSlot;

            int border = s != null ? s.attr.color() : 0xFF888888;
            gg.fill(x, y, x + SLOT, y + SLOT, selected ? 0xFF2A4A2A : 0xCC101018);
            gg.renderOutline(x, y, SLOT, SLOT, selected ? 0xFFFFFFFF : border);
            if (hover) gg.renderOutline(x - 1, y - 1, SLOT + 2, SLOT + 2, 0xFFFFFFAA);

            if (s != null) {
                SkillIcons.draw(gg, s, x + 3, y + 3, SLOT - 6);
                gg.drawString(this.font, String.valueOf(abs + 1), x + 2, y + 2, 0xFFFFFF, true);
            } else {
                gg.drawCenteredString(this.font, String.valueOf(abs + 1), x + SLOT / 2, y + SLOT / 2 - 4, 0xFF666666);
            }
            if (hover) {
                String name = s != null ? "§b" + s.displayName : "§7空槽位";
                gg.drawCenteredString(this.font, name, x + SLOT / 2, y - 12, 0xFFFFFF);
            }
        }

        // 翻页按钮
        if (tp > 1) {
            gg.fill(cx - RADIUS - 30, cy - 10, cx - RADIUS - 14, cy + 10, 0xCC101018);
            gg.drawCenteredString(this.font, "<", cx - RADIUS - 22, cy - 4, 0xFFFFFF);
            gg.fill(cx + RADIUS + 14, cy - 10, cx + RADIUS + 30, cy + 10, 0xCC101018);
            gg.drawCenteredString(this.font, ">", cx + RADIUS + 22, cy - 4, 0xFFFFFF);
        }

        super.render(gg, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int cx = this.width / 2;
        int cy = this.height / 2;
        int tp = totalPages();
        if (tp > 1) {
            if (mx >= cx - RADIUS - 30 && mx <= cx - RADIUS - 14 && my >= cy - 10 && my <= cy + 10) {
                page = Math.max(1, page - 1);
                return true;
            }
            if (mx >= cx + RADIUS + 14 && mx <= cx + RADIUS + 30 && my >= cy - 10 && my <= cy + 10) {
                page = Math.min(tp, page + 1);
                return true;
            }
        }
        int start = (page - 1) * PER_PAGE;
        for (int i = 0; i < PER_PAGE; i++) {
            int abs = start + i;
            if (abs >= CelestialSkyAbilityCapability.SLOTS) break;
            int[] p = slotPos(i, cx, cy);
            if (mx >= p[0] && mx < p[0] + SLOT && my >= p[1] && my < p[1] + SLOT) {
                ClientAbilityData.selectedSlot = abs;
                Network.channel.sendToServer(new Network.SwitchPacket(ClientAbilityData.selectedSlot));
                onClose();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
