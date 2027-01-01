package com.celestial_sky.battle.ui;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.client.SkillIcons;
import com.celestial_sky.battle.network.Network;
import com.celestial_sky.battle.registry.Skill;
import com.celestial_sky.battle.registry.Skills;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** 斗技页面：装备槽 + 斗技详情 + 已拥有斗技列表 */
public class SkillPage {

    private final CultivationMainScreen main;
    private int x, y, w, h;
    private int selected = 0;
    private int page = 0;
    private double scroll = 0;

    private static final int GOLD = 0xFFFFD24A;
    private static final int GOLD_DIM = 0xFF8A6A3A;
    private static final int GLASS = 0xCC_0E1A30;
    private static final int SLOTS_PER_PAGE = 12;

    public SkillPage(CultivationMainScreen main) { this.main = main; }

    public void layout(int x, int y, int w, int h) {
        this.x = x; this.y = y; this.w = w; this.h = h;
    }

    private List<Skill> owned() {
        var cap = ClientAbilityData.CAP;
        List<Skill> out = new ArrayList<>();
        for (String k : cap.learned) {
            Skill s = Skills.get(k);
            if (s != null && !s.isPassive()) out.add(s);
        }
        return out;
    }

    public void render(GuiGraphics gg, int mouseX, int mouseY) {
        var cap = ClientAbilityData.CAP;
        List<Skill> list = owned();
        if (selected >= list.size()) selected = Math.max(0, list.size() - 1);
        Skill sel = list.isEmpty() ? null : list.get(selected);

        int leftW = (int) (w * 0.46);
        int rightW = w - leftW - 8;

        // ===== 左上：装备槽 =====
        int topH = (int) (h * 0.50);
        gg.fill(x, y, x + leftW, y + topH, GLASS);
        gg.renderOutline(x, y, leftW, topH, GOLD_DIM);
        gg.drawString(main.font(), "§6§l⚔ 斗技装备槽", x + 8, y + 4, 0xFFFFFF, true);

        int totalPages = (CelestialSkyAbilityCapability.SLOTS + SLOTS_PER_PAGE - 1) / SLOTS_PER_PAGE;
        page = Math.max(0, Math.min(page, totalPages - 1));
        int cols = 3;
        int cellW = (leftW - 16) / cols;
        int cellH = Math.max(28, (topH - 26) / 4);
        for (int k = 0; k < SLOTS_PER_PAGE; k++) {
            int i = page * SLOTS_PER_PAGE + k;
            if (i >= CelestialSkyAbilityCapability.SLOTS) break;
            int col = k % cols, row = k / cols;
            int sx = x + 8 + col * cellW;
            int sy = y + 20 + row * (cellH + 2);
            Skill eq = cap.equippedAt(i);
            boolean cur = i == ClientAbilityData.selectedSlot;
            boolean filled = eq != null;
            gg.fill(sx, sy, sx + cellW - 4, sy + cellH - 2, filled ? 0xCC_10203A : 0xCC_0C0C14);
            gg.renderOutline(sx, sy, cellW - 4, cellH - 2, cur ? GOLD : filled ? GOLD_DIM : 0xFF3A3A48);
            if (filled) {
                gg.drawString(main.font(), "§f" + eq.displayName, sx + 4, sy + 3, eq.attr.color(), false);
                gg.drawString(main.font(), "§7" + eq.rank.title() + " · " + (int) eq.cooldownSeconds + "s", sx + 4, sy + 13, 0xFF999999, false);
            } else {
                gg.drawString(main.font(), "§8空槽位", sx + 4, sy + 3, 0xFF555566, false);
                gg.drawString(main.font(), "§8" + (i + 1), sx + 4, sy + 13, 0xFF555566, false);
            }
            if (cur) gg.fill(sx, sy + cellH - 4, sx + cellW - 4, sy + cellH - 2, GOLD);
        }
        gg.drawString(main.font(), "§7槽位 " + (page * SLOTS_PER_PAGE + 1) + "-" +
                        Math.min(CelestialSkyAbilityCapability.SLOTS, (page + 1) * SLOTS_PER_PAGE) + "/" + CelestialSkyAbilityCapability.SLOTS + " §8(滚轮翻页)",
                x + 8, y + topH - 10, 0xFFFFFF, false);

        // ===== 右上：斗技详情 =====
        int rx = x + leftW + 8;
        gg.fill(rx, y, rx + rightW, y + topH, GLASS);
        gg.renderOutline(rx, y, rightW, topH, GOLD_DIM);
        gg.fill(rx, y, rx + rightW, y + 1, 0xAA_FFD24A);
        gg.drawString(main.font(), "§6§l◈ 斗技详情", rx + 8, y + 4, 0xFFFFFF, true);
        if (sel == null) {
            gg.drawString(main.font(), "§7还没有学会斗技，使用斗技卷轴学习", rx + 12, y + 24, 0xFFAAAAAA, false);
        } else {
            int iconSize = Math.min(56, (int) (topH * 0.40));
            int ix = rx + 10, iy = y + 20;
            gg.fill(ix - 2, iy - 2, ix + iconSize + 2, iy + iconSize + 2, 0xCC_101A2E);
            gg.renderOutline(ix - 2, iy - 2, iconSize + 4, iconSize + 4, sel.attr.color());
            SkillIcons.draw(gg, sel, ix, iy, iconSize);

            int tx = ix + iconSize + 10, ty = y + 20;
            gg.drawString(main.font(), "§f§l" + sel.displayName, tx, ty, 0xFFFFFF, true);
            gg.drawString(main.font(), "§6" + sel.rank.title(), tx + main.font().width(sel.displayName) + 6, ty, 0xFFFFFF, true);
            ty += 12;
            gg.drawString(main.font(), "§7属性 §f" + sel.attr.title() + "系  §7等级 §f" + cap.skillLevel(sel.key) + "级", tx, ty, 0xFFFFFF, false);
            ty += 11;
            gg.drawString(main.font(), "§7斗气消耗 §b" + (int) cap.cost(sel) + "  §7冷却 §f" + String.format("%.1f", cap.cooldownSeconds(sel)) + "s", tx, ty, 0xFFFFFF, false);
            ty += 11;
            gg.drawString(main.font(), "§7效果 §f" + sel.description, tx, ty, 0xFFDDDDDD, false);

            // 按钮：装备/卸下 + 升级
            int btnW = (int) (rightW * 0.34), btnH = 20;
            int bx = rx + rightW - btnW - 10, by = y + topH - btnH - 10;
            int bx2 = bx - btnW - 8;
            boolean equipped = isEquipped(sel.key);
            drawButton(gg, bx2, by, btnW, btnH, equipped ? "§7卸下斗技" : "§6装备斗技", true);
            drawButton(gg, bx, by, btnW, btnH, "§6§l升级斗技", cap.skillLevel(sel.key) < 10 && cap.chi >= upgradeCost(sel));
        }

        // ===== 下方：已拥有斗技列表 =====
        int ly = y + topH + 8;
        int lh = h - topH - 8;
        gg.fill(x, ly, x + w, ly + lh, GLASS);
        gg.renderOutline(x, ly, w, lh, GOLD_DIM);
        gg.drawString(main.font(), "§6§l◈ 已拥有斗技 (" + list.size() + ")", x + 8, ly + 4, 0xFFFFFF, true);

        int gridTop = ly + 18;
        int cardW = Math.max(110, (w - 16) / 4);
        int cardH = Math.max(38, (int) (lh * 0.28));
        int cols2 = Math.max(1, (w - 16) / cardW);
        int totalRows = (list.size() + cols2 - 1) / cols2;
        int maxScroll = Math.max(0, totalRows * (cardH + 6) - (lh - 22));
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        gg.enableScissor(x, gridTop, x + w, ly + lh);
        for (int i = 0; i < list.size(); i++) {
            Skill s = list.get(i);
            int cx = x + 8 + (i % cols2) * cardW;
            int cy = gridTop + (i / cols2) * (cardH + 6) - (int) scroll;
            if (cy + cardH < gridTop || cy > ly + lh) continue;
            boolean isSel = i == selected;
            gg.fill(cx, cy, cx + cardW - 6, cy + cardH, isSel ? 0xCC_2A3A2A : 0xCC_101A2E);
            gg.renderOutline(cx, cy, cardW - 6, cardH, isSel ? GOLD : s.rank.color());
            SkillIcons.draw(gg, s, cx + 4, cy + 4, Math.min(26, cardH - 10));
            gg.drawString(main.font(), "§f" + s.displayName, cx + 34, cy + 3, 0xFFFFFF, false);
            gg.drawString(main.font(), "§6" + s.rank.title() + " §7· §f" + cap.skillLevel(s.key) + "级", cx + 34, cy + 14, 0xFFFFFF, false);
            gg.drawString(main.font(), "§7" + s.attr.title() + "系 · 耗" + (int) s.chiCost, cx + 34, cy + 25, 0xFFFFFF, false);
        }
        gg.disableScissor();
        if (list.isEmpty()) {
            gg.drawString(main.font(), "§7暂无已学斗技", x + 12, gridTop + 6, 0xFF888888, false);
        }
    }

    private boolean isEquipped(String key) {
        var cap = ClientAbilityData.CAP;
        for (int i = 0; i < CelestialSkyAbilityCapability.SLOTS; i++)
            if (key.equals(cap.equipped[i])) return true;
        return false;
    }

    private int upgradeCost(Skill s) {
        return 40 * ClientAbilityData.CAP.skillLevel(s.key);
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
        List<Skill> list = owned();
        if (selected >= list.size()) selected = Math.max(0, list.size() - 1);
        Skill sel = list.isEmpty() ? null : list.get(selected);

        int leftW = (int) (w * 0.46);
        int topH = (int) (h * 0.50);
        int rightW = w - leftW - 8;

        // 详情区按钮
        if (sel != null) {
            int rx = x + leftW + 8;
            int btnW = (int) (rightW * 0.34), btnH = 20;
            int bx = rx + rightW - btnW - 10, by = y + topH - btnH - 10;
            int bx2 = bx - btnW - 8;
            if (mx >= bx && mx <= bx + btnW && my >= by && my <= by + btnH) {
                Network.channel.sendToServer(new Network.UpgradeSkillPacket(sel.key));
                return true;
            }
            if (mx >= bx2 && mx <= bx2 + btnW && my >= by && my <= by + btnH) {
                if (isEquipped(sel.key)) {
                    for (int i = 0; i < CelestialSkyAbilityCapability.SLOTS; i++) {
                        if (sel.key.equals(cap.equipped[i])) {
                            Network.channel.sendToServer(new Network.EquipPacket(i, ""));
                            return true;
                        }
                    }
                } else {
                    // 找第一个空槽装备
                    int slot = -1;
                    for (int i = 0; i < CelestialSkyAbilityCapability.SLOTS; i++) {
                        if (cap.equipped[i] == null) { slot = i; break; }
                    }
                    if (slot >= 0) Network.channel.sendToServer(new Network.EquipPacket(slot, sel.key));
                    return true;
                }
            }
        }

        // 槽位点击：装备选中的斗技
        if (mx >= x && mx <= x + leftW && my >= y + 20 && my <= y + topH - 12) {
            int cols = 3;
            int cellW = (leftW - 16) / cols;
            int cellH = Math.max(28, (topH - 26) / 4);
            int col = (int) ((mx - x - 8) / cellW);
            int row = (int) ((my - y - 20) / (cellH + 2));
            int slot = page * SLOTS_PER_PAGE + row * cols + col;
            if (col >= 0 && col < cols && slot >= 0 && slot < CelestialSkyAbilityCapability.SLOTS) {
                if (sel != null) Network.channel.sendToServer(new Network.EquipPacket(slot, sel.key));
                ClientAbilityData.selectedSlot = slot;
                return true;
            }
        }

        // 列表点击
        int ly = y + topH + 8;
        int gridTop = ly + 18;
        if (my >= gridTop) {
            int cardW = Math.max(110, (w - 16) / 4);
            int cardH = Math.max(38, (int) ((h - topH - 8) * 0.28));
            int cols2 = Math.max(1, (w - 16) / cardW);
            int col = (int) ((mx - x - 8) / cardW);
            int row = (int) ((my - gridTop + scroll) / (cardH + 6));
            int idx = row * cols2 + col;
            if (col >= 0 && col < cols2 && idx >= 0 && idx < list.size()) {
                selected = idx;
                return true;
            }
        }
        return false;
    }

    public boolean mouseScrolled(double mx, double my, double delta) {
        int topH = (int) (h * 0.50);
        int leftW = (int) (w * 0.46);
        if (mx <= x + leftW && my <= y + topH) {
            // 槽位翻页
            int totalPages = (CelestialSkyAbilityCapability.SLOTS + SLOTS_PER_PAGE - 1) / SLOTS_PER_PAGE;
            page = (int) Math.max(0, Math.min(totalPages - 1, page - (delta > 0 ? 1 : -1)));
            return true;
        }
        if (my >= y + topH + 8) {
            scroll -= delta * 24;
            return true;
        }
        return false;
    }
}
