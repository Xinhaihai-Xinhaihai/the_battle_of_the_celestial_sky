package com.celestial_sky.battle.ui;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.network.Network;
import com.celestial_sky.battle.registry.Skill;
import com.celestial_sky.battle.registry.Skills;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 综合面板（G 打开），仿洪荒修仙录那种左右分栏一张大面板：
 *  - 顶部：斗气条 + 当前修炼功法 + 属性/品阶筛选
 *  - 左栏：功法·斗技列表（滚轮滚动，悬浮看详情，点击选中）
 *  - 右栏：上半是 4 个斗技槽（点槽位再点列表技能即装配），下半是当前功法卡
 *  - 底部：操作提示
 * 一屏看完所有东西，不用翻页签。
 */
public class AbilityConfigScreen extends Screen {

    /** 当前选中的列表技能（-1 无） */
    private int selected = -1;
    /** 属性筛选：null = 全部 */
    private com.celestial_sky.battle.registry.Attr filterAttr = null;
    /** 只看已学 */
    private boolean onlyLearned = false;
    /** 列表滚动 */
    private double scroll = 0;

    // ===== 布局常量（按窗口尺寸动态算） =====
    private static final int MARGIN = 10;
    private static final int ROW_H = 20;
    private int panelX, panelY, panelW, panelH;
    private int listX, listW;
    private int rightX, rightW;
    private int listTop, listBottom;
    private int slotTop;

    public AbilityConfigScreen() {
        super(Component.literal("斗破苍穹 · 修炼面板"));
    }

    @Override
    protected void init() {
        panelW = Math.min(360, this.width - 20);
        panelH = Math.min(230, this.height - 40);
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2 - 6;

        listX = panelX + 8;
        listW = (int) (panelW * 0.52);
        rightX = listX + listW + 8;
        rightW = panelX + panelW - rightX - 8;
        listTop = panelY + 52;
        listBottom = panelY + panelH - 26;
        slotTop = listTop;

        // 属性筛选按钮一排
        int bx = listX;
        com.celestial_sky.battle.registry.Attr[] attrs = com.celestial_sky.battle.registry.Attr.values();
        int bw = Math.max(18, listW / (attrs.length + 1));
        for (int i = 0; i < attrs.length; i++) {
            com.celestial_sky.battle.registry.Attr a = attrs[i];
            final com.celestial_sky.battle.registry.Attr fa = a;
            addRenderableWidget(Button.builder(Component.literal(a.title()), b -> {
                        filterAttr = (filterAttr == fa) ? null : fa;
                        scroll = 0;
                    }).bounds(bx, panelY + 34, bw - 2, 14).build());
            bx += bw;
        }
        // 已学筛选
        addRenderableWidget(Button.builder(Component.literal(onlyLearned ? "§a已学" : "§7全部"), b -> {
                    onlyLearned = !onlyLearned;
                    refresh();
                }).bounds(bx, panelY + 34, bw - 2, 14).build());

        // 突破按钮（境界）
        addRenderableWidget(Button.builder(Component.literal("§b突破"), b ->
                Network.channel.sendToServer(new Network.BreakthroughPacket()))
                .bounds(rightX, panelY + 33, 60, 14).build());

        // 关闭
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(panelX + panelW / 2 - 50, panelY + panelH - 20, 100, 16).build());
    }

    private void refresh() {
        clearWidgets();
        init();
    }

    private List<Skill> filtered() {
        List<Skill> out = new ArrayList<>();
        for (Skill s : Skills.ALL) {
            if (filterAttr != null && s.attr != filterAttr) continue;
            if (onlyLearned && !ClientAbilityData.CAP.has(s)) continue;
            out.add(s);
        }
        out.sort(Comparator.<Skill>comparingInt(s -> s.attr.ordinal()).thenComparingInt(s -> s.rank.ordinal()));
        return out;
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        renderBackground(gg);

        // ===== 面板底板 =====
        gg.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xF0101018);
        gg.renderOutline(panelX, panelY, panelW, panelH, 0xFF8A6A3A); // 金边
        gg.renderOutline(panelX + 1, panelY + 1, panelW - 2, panelH - 2, 0xFF3A2E1A);

        // 标题
        gg.drawCenteredString(this.font, "§6§l斗破苍穹 · 修炼面板", panelX + panelW / 2, panelY + 6, 0xFFFFFF);

        // 斗气条（标题下）
        float chiFrac = ClientAbilityData.CAP.chiPercent();
        int chiBarX = listX, chiBarY = panelY + 18, chiBarW = panelW - 16, chiBarH = 6;
        gg.fill(chiBarX, chiBarY, chiBarX + chiBarW, chiBarY + chiBarH, 0xFF202028);
        int fillW = (int) (chiBarW * chiFrac);
        gg.fill(chiBarX, chiBarY, chiBarX + fillW, chiBarY + chiBarH, 0xFF4AD8F0);
        gg.drawString(this.font, String.format("§b斗气 %.0f/%.0f", ClientAbilityData.CAP.chi, ClientAbilityData.CAP.maxChi),
                chiBarX, chiBarY + chiBarH + 1, 0xFFFFFF, true);
        // 当前境界
        gg.drawString(this.font, "§e境界：§f" + ClientAbilityData.CAP.realmName()
                        + " §7(" + ClientAbilityData.CAP.realmStage + "/10)",
                chiBarX + chiBarW - 110, chiBarY + chiBarH + 1, 0xFFFFFF, true);

        // ===== 左栏：技能列表 =====
        List<Skill> shown = filtered();
        int visibleH = listBottom - listTop;
        int totalH = shown.size() * ROW_H;
        int maxScroll = Math.max(0, totalH - visibleH);
        scroll = net.minecraft.util.Mth.clamp(scroll, 0, maxScroll);

        gg.enableScissor(listX, listTop, listX + listW, listBottom);
        for (int i = 0; i < shown.size(); i++) {
            Skill s = shown.get(i);
            int ry = listTop + (int) (i * ROW_H - scroll);
            if (ry + ROW_H < listTop || ry > listBottom) continue;

            boolean learned = ClientAbilityData.CAP.has(s);
            boolean isSel = i == selected;
            int bg = isSel ? 0xFF2A4A2A : learned ? 0xFF1E2432 : 0xFF14141C;
            gg.fill(listX, ry, listX + listW, ry + ROW_H - 2, bg);

            // 属性色块
            gg.fill(listX + 2, ry + 3, listX + 6, ry + ROW_H - 6, s.attr.color());
            // 技能图标
            if (learned) com.celestial_sky.battle.client.SkillIcons.draw(gg, s, listX + 7, ry + 1, ROW_H - 4);
            String name = (learned ? "§f" : "§8") + s.displayName;
            gg.drawString(this.font, name, listX + 7 + ROW_H, ry + 2, 0xFFFFFF, false);
            String sub = "§7" + s.attr.title() + "·" + s.rank.title() + (s.isPassive() ? "" : "  §8" + (int) s.cooldownSeconds + "s");
            gg.drawString(this.font, sub, listX + 7 + ROW_H, ry + 11, 0xFF999999, false);
        }
        gg.disableScissor();

        // 滚动条
        if (maxScroll > 0) {
            int barH = Math.max(16, (int) (visibleH * (visibleH / (float) totalH)));
            int barY = listTop + (int) ((visibleH - barH) * (scroll / (float) maxScroll));
            gg.fill(listX + listW + 1, barY, listX + listW + 4, barY + barH, 0xFF888888);
        }

        // ===== 右栏：斗技槽 =====
        Skill selSkill = (selected >= 0 && selected < shown.size()) ? shown.get(selected) : null;
        String slotHint = selSkill != null && !selSkill.isPassive() && ClientAbilityData.CAP.has(selSkill)
                ? "§a点击槽位装配 ←" : "§7点槽位选槽，再点左侧技能";
        gg.drawString(this.font, "§l斗技槽", rightX, slotTop - 10, 0xFFFFFF, true);

        for (int i = 0; i < CelestialSkyAbilityCapability.SLOTS; i++) {
            int sy = slotTop + i * 24;
            Skill eq = ClientAbilityData.CAP.equippedAt(i);
            gg.fill(rightX, sy, rightX + rightW - 4, sy + 21, 0xFF101018);
            gg.renderOutline(rightX, sy, rightW - 4, 21, eq != null ? eq.attr.color() : 0xFF555566);
            String label = eq == null ? (i + 1) + "：空" : (i + 1) + "：" + eq.displayName;
            gg.drawString(this.font, label, rightX + 6, sy + 6, eq == null ? 0xFF777777 : eq.attr.color(), false);
        }

        // ===== 右栏：当前功法卡 =====
        int cardY = slotTop + CelestialSkyAbilityCapability.SLOTS * 24 + 8;
        Skill cur = ClientAbilityData.CAP.activePassiveSkill();
        gg.drawString(this.font, "§l当前功法", rightX, cardY - 10, 0xFFFFFF, true);
        gg.fill(rightX, cardY, rightX + rightW - 4, cardY + 34, 0xFF101018);
        gg.renderOutline(rightX, cardY, rightW - 4, 34, cur != null ? cur.attr.color() : 0xFF555566);
        if (cur != null) {
            gg.drawString(this.font, cur.displayName, rightX + 6, cardY + 5, cur.attr.color(), false);
            gg.drawString(this.font, "§7" + cur.rank.title(), rightX + 6, cardY + 16, 0xFFAAAAAA, false);
            if (selSkill != null && selSkill.isPassive() && ClientAbilityData.CAP.has(selSkill) && !selSkill.key.equals(cur.key)) {
                gg.drawString(this.font, "§a点击此处切换修炼", rightX + 6, cardY + 25, 0xFF88FF88, false);
            }
        } else {
            gg.drawString(this.font, "§7未修炼", rightX + 6, cardY + 13, 0xFF888888, false);
        }

        // 底部提示
        String hint;
        if (selSkill == null) hint = "§7左侧点选技能查看详情；滚轮滚动";
        else if (selSkill.isPassive()) hint = ClientAbilityData.CAP.has(selSkill) ? "§7功法：点击右侧「当前功法」卡切换修炼" : "§8未学会（用卷轴学）";
        else hint = ClientAbilityData.CAP.has(selSkill) ? "§7斗技：点击右侧槽位装配" : "§8未学会（用卷轴学）";
        gg.drawCenteredString(this.font, hint, panelX + panelW / 2, panelY + panelH - 26, 0xFFFFFF);

        // 悬浮详情
        int hoverIdx = indexAt(mouseX, mouseY, shown);
        if (hoverIdx >= 0) {
            Skill s = shown.get(hoverIdx);
            List<Component> tip = new ArrayList<>();
            tip.add(Component.literal(s.displayName).withStyle(net.minecraft.ChatFormatting.BOLD));
            tip.add(Component.literal(s.attr.title() + " · " + s.rank.title() + " · " + (s.isPassive() ? "功法" : "斗技")));
            if (!s.isPassive()) tip.add(Component.literal(String.format("冷却 %.1fs · 斗气 %.0f", s.cooldownSeconds, (double) s.chiCost)));
            for (String line : wrap(s.description, 22)) tip.add(Component.literal("§7" + line));
            gg.renderComponentTooltip(this.font, tip, mouseX, mouseY);
        }

        super.render(gg, mouseX, mouseY, partialTick);
    }

    private int indexAt(double mx, double my, List<Skill> shown) {
        if (mx < listX || mx > listX + listW || my < listTop || my > listBottom) return -1;
        int idx = (int) ((my - listTop + scroll) / ROW_H);
        return (idx >= 0 && idx < shown.size()) ? idx : -1;
    }

    private List<String> wrap(String s, int chars) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < s.length(); i += chars) out.add(s.substring(i, Math.min(s.length(), i + chars)));
        return out;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        List<Skill> shown = filtered();

        // 左栏点击选中
        int idx = indexAt(mx, my, shown);
        if (idx >= 0) {
            selected = (selected == idx) ? -1 : idx;
            return true;
        }

        // 右栏槽位点击：把当前选中的斗技装进去
        if (mx >= rightX && mx <= rightX + rightW - 4) {
            int rel = (int) (my - slotTop);
            if (rel >= 0 && rel < CelestialSkyAbilityCapability.SLOTS * 24) {
                int slot = rel / 24;
                Skill sel = (selected >= 0 && selected < shown.size()) ? shown.get(selected) : null;
                if (sel != null && !sel.isPassive() && ClientAbilityData.CAP.has(sel)) {
                    Network.channel.sendToServer(new Network.EquipPacket(slot, sel.key));
                    return true;
                }
            }
            // 功法卡点击：切换修炼
            int cardY = slotTop + CelestialSkyAbilityCapability.SLOTS * 24 + 8;
            if (my >= cardY && my <= cardY + 34) {
                Skill sel = (selected >= 0 && selected < shown.size()) ? shown.get(selected) : null;
                if (sel != null && sel.isPassive() && ClientAbilityData.CAP.has(sel)) {
                    Network.channel.sendToServer(new Network.TogglePassivePacket(sel.key));
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (mx >= listX && mx <= listX + listW) {
            scroll -= delta * ROW_H * 2;
            return true;
        }
        return super.mouseScrolled(mx, my, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
