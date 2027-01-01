package com.celestial_sky.battle.ui;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.client.SkillIcons;
import com.celestial_sky.battle.network.Network;
import com.celestial_sky.battle.registry.Skill;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** 功法页面：当前功法详情 + 已拥有功法列表 + 升级/修习/卸下 */
public class CultivationPage {

    private final CultivationMainScreen main;
    private int x, y, w, h;
    private int selected = 0;
    private double scroll = 0;

    private static final int GOLD = 0xFFFFD24A;
    private static final int GOLD_DIM = 0xFF8A6A3A;
    private static final int GLASS = 0xCC_0E1A30;
    private static final int TEXT_DIM = 0xFF9AA6BE;

    public CultivationPage(CultivationMainScreen main) { this.main = main; }

    public void layout(int x, int y, int w, int h) {
        this.x = x; this.y = y; this.w = w; this.h = h;
    }

    private List<Skill> learned() {
        return ClientAbilityData.CAP.learnedPassiveSkills();
    }

    public void render(GuiGraphics gg, int mouseX, int mouseY) {
        var cap = ClientAbilityData.CAP;
        List<Skill> list = learned();
        if (selected >= list.size()) selected = Math.max(0, list.size() - 1);
        Skill sel = list.isEmpty() ? null : list.get(selected);

        // ===== 上半：当前功法详情 =====
        int detailH = (int) (h * 0.52);
        int dx = x, dy = y, dw = w, dh = detailH;

        gg.fill(dx, dy, dx + dw, dy + dh, GLASS);
        gg.renderOutline(dx, dy, dw, dh, GOLD_DIM);
        gg.fill(dx, dy, dx + dw, dy + 1, 0xAA_FFD24A);
        gg.drawString(main.font(), "§6§l◈ 功法详情", dx + 8, dy + 4, 0xFFFFFF, true);

        if (sel == null) {
            gg.drawString(main.font(), "§7还没有修习任何功法，去下方列表选一门修习", dx + 12, dy + 26, 0xFFAAAAAA, false);
        } else {
            int iconSize = Math.min(64, (int) (dh * 0.45));
            int ix = dx + 12, iy = dy + 20;
            gg.fill(ix - 2, iy - 2, ix + iconSize + 2, iy + iconSize + 2, 0xCC_101A2E);
            gg.renderOutline(ix - 2, iy - 2, iconSize + 4, iconSize + 4, sel.attr.color());
            SkillIcons.draw(gg, sel, ix, iy, iconSize);

            // 名称 + 品阶
            int tx = ix + iconSize + 12;
            int ty = dy + 20;
            gg.drawString(main.font(), "§f§l" + sel.displayName, tx, ty, 0xFFFFFF, true);
            gg.drawString(main.font(), "§6" + sel.rank.title(), tx + main.font().width(sel.displayName) + 8, ty, 0xFFFFFF, true);
            ty += 12;
            gg.drawString(main.font(), "§7属性 §f" + sel.attr.title() + "系  §7等级 §f" + cap.skillLevel(sel.key) + "级", tx, ty, 0xFFFFFF, false);
            ty += 11;
            gg.drawString(main.font(), String.format("§7斗气恢复 §a+%.1f§7/20t  修炼速度 §a×%.1f", (float) (sel.power * 2), 1.0f + cap.skillLevel(sel.key) * 0.05f), tx, ty, 0xFFFFFF, false);
            ty += 11;
            gg.drawString(main.font(), "§7修炼效果 §f" + sel.description, tx, ty, 0xFFDDDDDD, false);

            // 右侧：下一等级提升效果 + 升级按钮
            int rx = dx + dw - (int) (dw * 0.30);
            int ry = dy + 20;
            gg.drawString(main.font(), "§6✦ 下一等级效果", rx, ry, 0xFFFFFF, true);
            ry += 12;
            int lv = cap.skillLevel(sel.key);
            if (lv >= 10) {
                gg.drawString(main.font(), "§e已满级", rx, ry, 0xFFFFFF, false);
            } else {
                gg.drawString(main.font(), String.format("§7修炼速度 §a×%.2f", 1.0f + (lv + 1) * 0.05f), rx, ry, 0xFFFFFF, false);
                ry += 10;
                gg.drawString(main.font(), String.format("§7斗气恢复 §a+%.1f§7/20t", (float) (sel.power * 2 * (1.0f + (lv + 1) * 0.05f))), rx, ry, 0xFFFFFF, false);
                ry += 10;
                gg.drawString(main.font(), String.format("§7升级消耗 §b%d 斗气", upgradeCost(sel)), rx, ry, 0xFFFFFF, false);
            }

            // 升级按钮
            int btnW = (int) (dw * 0.14), btnH = 20;
            int bx = dx + dw - btnW - 12, by = dy + dh - btnH - 10;
            boolean canUp = lv < 10 && cap.chi >= upgradeCost(sel);
            drawButton(gg, bx, by, btnW, btnH, "§6§l升级功法", canUp);

            // 修习/卸下按钮
            int bx2 = bx - btnW - 8;
            boolean owned = cap.has(sel);
            drawButton(gg, bx2, by, btnW, btnH, owned ? "§7卸下功法" : "§a修习功法", true);
        }

        // ===== 下半：已拥有功法列表 =====
        int ly = y + detailH + 8;
        int lh = h - detailH - 8;
        gg.fill(x, ly, x + w, ly + lh, GLASS);
        gg.renderOutline(x, ly, w, lh, GOLD_DIM);
        gg.drawString(main.font(), "§6§l◈ 已拥有功法 (" + list.size() + "/" + CelestialSkyAbilityCapability.MAX_PASSIVE + ")", x + 8, ly + 4, 0xFFFFFF, true);

        int gridTop = ly + 18;
        int cardW = Math.max(90, (w - 16) / 5);
        int cardH = Math.max(42, (int) (lh * 0.32));
        int cols = Math.max(1, (w - 16) / cardW);
        int totalRows = (list.size() + cols - 1) / cols;
        int maxScroll = Math.max(0, totalRows * (cardH + 6) - (lh - 22));
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        gg.enableScissor(x, gridTop, x + w, ly + lh);
        for (int i = 0; i < list.size(); i++) {
            Skill s = list.get(i);
            int cx = x + 8 + (i % cols) * cardW;
            int cy = gridTop + (i / cols) * (cardH + 6) - (int) scroll;
            if (cy + cardH < gridTop || cy > ly + lh) continue;
            boolean isSel = i == selected;
            gg.fill(cx, cy, cx + cardW - 6, cy + cardH, isSel ? 0xCC_2A3A2A : 0xCC_101A2E);
            gg.renderOutline(cx, cy, cardW - 6, cardH, isSel ? GOLD : s.rank.color());
            SkillIcons.draw(gg, s, cx + 4, cy + 4, Math.min(28, cardH - 10));
            gg.drawString(main.font(), "§f" + s.displayName, cx + 36, cy + 4, 0xFFFFFF, false);
            gg.drawString(main.font(), "§6" + s.rank.title() + " §7· §f" + cap.skillLevel(s.key) + "级", cx + 36, cy + 16, 0xFFFFFF, false);
            gg.drawString(main.font(), "§7" + s.attr.title() + "系", cx + 36, cy + 28, 0xFFFFFF, false);
        }
        gg.disableScissor();

        if (list.isEmpty()) {
            gg.drawString(main.font(), "§7暂无已修功法，使用功法卷轴学习后显示在这里", x + 12, gridTop + 6, 0xFF888888, false);
        }
    }

    private int upgradeCost(Skill s) {
        return 30 * ClientAbilityData.CAP.skillLevel(s.key);
    }

    private void drawButton(GuiGraphics gg, int bx, int by, int bw, int bh, String text, boolean enabled) {
        gg.fill(bx, by, bx + bw, by + bh, enabled ? 0xCC_6A5020 : 0xCC_20242E);
        gg.renderOutline(bx, by, bw, bh, enabled ? GOLD : 0xFF3A3A48);
        if (enabled) gg.renderOutline(bx + 1, by + 1, bw - 2, bh - 2, 0x66_FFE9A0);
        int tw = main.font().width(text.replaceAll("§.", ""));
        gg.drawString(main.font(), text, bx + (bw - tw) / 2, by + (bh - 8) / 2, enabled ? 0xFFFFFF : 0xFF888888, true);
    }

    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        var cap = ClientAbilityData.CAP;
        List<Skill> list = learned();
        if (selected >= list.size()) selected = Math.max(0, list.size() - 1);
        Skill sel = list.isEmpty() ? null : list.get(selected);

        // 详情区按钮
        int detailH = (int) (h * 0.52);
        int dy = y, dh = detailH;
        if (sel != null) {
            int btnW = (int) (w * 0.14), btnH = 20;
            int bx = x + w - btnW - 12, by = dy + dh - btnH - 10;
            int bx2 = bx - btnW - 8;
            if (mx >= bx && mx <= bx + btnW && my >= by && my <= by + btnH) {
                // 升级功法
                Network.channel.sendToServer(new Network.UpgradeSkillPacket(sel.key));
                return true;
            }
            if (mx >= bx2 && mx <= bx2 + btnW && my >= by && my <= by + btnH) {
                // 修习/卸下
                Network.channel.sendToServer(new Network.TogglePassivePacket(sel.key));
                return true;
            }
        }

        // 列表点击
        int ly = y + detailH + 8;
        int gridTop = ly + 18;
        if (my >= gridTop) {
            int cardW = Math.max(90, (w - 16) / 5);
            int cardH = Math.max(42, (int) ((h - detailH - 8) * 0.32));
            int cols = Math.max(1, (w - 16) / cardW);
            int col = (int) ((mx - x - 8) / cardW);
            int row = (int) ((my - gridTop + scroll) / (cardH + 6));
            int idx = row * cols + col;
            if (col >= 0 && col < cols && idx >= 0 && idx < list.size()) {
                selected = idx;
                return true;
            }
        }
        return false;
    }

    public boolean mouseScrolled(double mx, double my, double delta) {
        int detailH = (int) (h * 0.52);
        if (my >= y + detailH + 8) {
            scroll -= delta * 24;
            return true;
        }
        return false;
    }
}
