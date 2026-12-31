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

    private static final net.minecraft.resources.ResourceLocation BG =
            new net.minecraft.resources.ResourceLocation("the_battle_of_the_celestial_sky", "textures/gui/panel_bg.png");
    /** 页签：0 = 斗技（左列表 + 右斗技槽），1 = 功法 */
    private int tab = 0;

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
    private static final int ROW_H = 24;
    private int panelX, panelY, panelW, panelH;
    private int page = 1;
    /** 斗技槽每页显示 16 个（56 槽分 4 页），滚轮/翻页键切换 */
    private static final int SLOTS_PER_PAGE = 16;
    private int listX, listW;
    private int rightX, rightW;
    private int listTop, listBottom;
    private int slotTop;

    public AbilityConfigScreen() {
        super(Component.literal("斗破苍穹 · 修炼面板"));
    }

    @Override
    protected void init() {
        panelW = Math.min(520, this.width - 30);
        panelH = Math.min(300, this.height - 30);
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;

        listX = panelX + 8;
        listW = (int) (panelW * 0.52);
        rightX = listX + listW + 8;
        rightW = panelX + panelW - rightX - 8;
        listTop = panelY + 80;
        listBottom = panelY + panelH - 30;
        slotTop = listTop;

        // 页签：斗技 / 功法
        addRenderableWidget(Button.builder(Component.literal(tab == 0 ? "§l§e斗技" : "§7斗技"), b -> {
                    tab = 0; refresh();
                }).bounds(panelX + panelW - 150, panelY + 8, 64, 16).build());
        addRenderableWidget(Button.builder(Component.literal(tab == 1 ? "§l§e功法" : "§7功法"), b -> {
                    tab = 1; refresh();
                }).bounds(panelX + panelW - 80, panelY + 8, 64, 16).build());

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
                    }).bounds(bx, panelY + 54, bw - 2, 14).build());
            bx += bw;
        }
        // 已学筛选
        addRenderableWidget(Button.builder(Component.literal(onlyLearned ? "§a已学" : "§7全部"), b -> {
                    onlyLearned = !onlyLearned;
                    refresh();
                }).bounds(bx, panelY + 54, bw - 2, 14).build());

        // 突破按钮（境界）
        addRenderableWidget(Button.builder(Component.literal("§b突破"), b ->
                Network.channel.sendToServer(new Network.BreakthroughPacket()))
                .bounds(rightX, panelY + 5, 44, 14).build());

        // 入定按钮（需打坐）
        addRenderableWidget(Button.builder(Component.literal(ClientAbilityData.CAP.meditating ? "§d退出入定" : "§d入定"), b ->
                Network.channel.sendToServer(new Network.ToggleMeditatePacket()))
                .bounds(rightX + 48, panelY + 5, 52, 14).build());

        // 身份信息按钮
        addRenderableWidget(Button.builder(Component.literal("§6身份"), b -> {
                    var cap = ClientAbilityData.CAP;
                    var msg = cap.identityChosen
                            ? "§e" + cap.identityGender + " · " + cap.identityOrigin + " · " + cap.identityTalent + " · " + cap.cultivationAttr.title() + "系"
                            : "§c尚未使用轮回罗盘";
                    if (this.minecraft != null && this.minecraft.player != null)
                        this.minecraft.player.displayClientMessage(Component.literal(msg), true);
                }).bounds(panelX + 8, panelY + panelH - 18, 40, 14).build());

        // 查看当前斗技
        addRenderableWidget(Button.builder(Component.literal("§7当前斗技"), b -> toggleCurrentSkillPanel())
                .bounds(listX, panelY + 60, 78, 14).build());

        // 关闭
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(panelX + panelW / 2 - 50, panelY + panelH - 18, 100, 14).build());
    }

    private void refresh() {
        clearWidgets();
        init();
    }

    private List<Skill> filtered() {
        List<Skill> out = new ArrayList<>();
        for (Skill s : Skills.ALL) {
            if (tab == 0 && s.isPassive()) continue;
            if (tab == 1 && !s.isPassive()) continue;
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

        // ===== 面板底板：用图片做半透明底（中间留白处写信息，不挡视野） =====
        gg.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xB8000C1A);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        gg.setColor(0.85f, 0.85f, 0.95f, 0.55f);
        gg.blit(BG, panelX, panelY, 0, 0, panelW, panelH, panelW, panelH);
        gg.setColor(1f, 1f, 1f, 1f);
        gg.renderOutline(panelX, panelY, panelW, panelH, 0xFF8A6A3A);
        gg.renderOutline(panelX + 1, panelY + 1, panelW - 2, panelH - 2, 0xFF3A2E1A);

        // 标题
        gg.drawString(this.font, "§6§l斗破苍穹 · 修炼面板", panelX + 12, panelY + 8, 0xFFFFFF, true);

        // ===== 状态区：斗气条 / 境界 / 寿元 / 体魄 / 药浴 / 打坐 =====
        float chiFrac = ClientAbilityData.CAP.chiPercent();
        int chiBarX = listX, chiBarY = panelY + 28, chiBarW = panelW - 16, chiBarH = 8;
        gg.fill(chiBarX, chiBarY, chiBarX + chiBarW, chiBarY + chiBarH, 0xFF202028);
        gg.fill(chiBarX, chiBarY, chiBarX + (int) (chiBarW * chiFrac), chiBarY + chiBarH, 0xFF4AD8F0);
        gg.drawString(this.font, String.format("§b斗气 %.0f/%.0f", ClientAbilityData.CAP.chi, ClientAbilityData.CAP.maxChi),
                chiBarX, chiBarY + 8, 0xFFFFFF, true);
        gg.drawString(this.font, "§e境界 §f" + ClientAbilityData.CAP.realmName() + " §7(" + ClientAbilityData.CAP.realmStage + "/10)",
                chiBarX + 90, chiBarY + 8, 0xFFFFFF, true);
        gg.drawString(this.font, "§a寿元 §f" + String.format("%.1f", ClientAbilityData.CAP.lifespanYears)
                        + "§7/" + String.format("%.0f", ClientAbilityData.CAP.maxLifespanYears()) + "年",
                chiBarX + 200, chiBarY + 8, 0xFFFFFF, true);
        gg.drawString(this.font, "§c体魄 §f" + (int) ClientAbilityData.CAP.effectiveBodyStrength() + "级"
                        + " §7(" + ClientAbilityData.CAP.bodyExp + "/" + (int) (ClientAbilityData.CAP.bodyStrength * 5) + ")",
                chiBarX + 290, chiBarY + 8, 0xFFFFFF, true);
        String stateTxt = ClientAbilityData.CAP.meditating ? "§d入定中 ×2" : ClientAbilityData.CAP.sitting ? "§d打坐中 ×3" : "§7未打坐";
        gg.drawString(this.font, stateTxt + (ClientAbilityData.CAP.yaoyuTicks > 0 ? " §b药浴 " + (ClientAbilityData.CAP.yaoyuTicks / 20) + "s" : ""),
                chiBarX, chiBarY + 20, 0xFFFFFF, true);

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

            gg.fill(listX + 2, ry + 3, listX + 6, ry + ROW_H - 6, s.attr.color());
            if (learned) com.celestial_sky.battle.client.SkillIcons.draw(gg, s, listX + 7, ry + 1, ROW_H - 4);
            gg.drawString(this.font, (learned ? "§f" : "§8") + s.displayName, listX + 7 + ROW_H, ry + 2, 0xFFFFFF, false);
            String sub = "§7" + s.attr.title() + "·" + s.rank.title()
                    + (s.isPassive() ? (ClientAbilityData.CAP.learnedPassives.contains(s.key) ? " §a已修" : "") : "  §8" + (int) s.cooldownSeconds + "s");
            gg.drawString(this.font, sub, listX + 7 + ROW_H, ry + 11, 0xFF999999, false);
        }
        gg.disableScissor();

        if (maxScroll > 0) {
            int barH = Math.max(16, (int) (visibleH * (visibleH / (float) totalH)));
            int barY = listTop + (int) ((visibleH - barH) * (scroll / (float) maxScroll));
            gg.fill(listX + listW + 1, barY, listX + listW + 4, barY + barH, 0xFF888888);
        }

        Skill selSkill = (selected >= 0 && selected < shown.size()) ? shown.get(selected) : null;

        if (tab == 0) {
            // ===== 右栏：斗技槽（4 列 × 4 行，一页 16 槽，共 56 槽） =====
            int totalPages = (CelestialSkyAbilityCapability.SLOTS + SLOTS_PER_PAGE - 1) / SLOTS_PER_PAGE;
            page = net.minecraft.util.Mth.clamp(page, 1, totalPages);
            gg.drawString(this.font, "§l斗技槽 §7(" + page + "/" + totalPages + ")", rightX, slotTop - 10, 0xFFFFFF, true);
            int sw = rightW / 4 - 3;
            for (int k = 0; k < SLOTS_PER_PAGE; k++) {
                int i = (page - 1) * SLOTS_PER_PAGE + k;
                if (i >= CelestialSkyAbilityCapability.SLOTS) break;
                int col = k % 4, row = k / 4;
                int sx = rightX + col * (rightW / 4);
                int sy = slotTop + row * 20;
                Skill eq = ClientAbilityData.CAP.equippedAt(i);
                boolean cur = i == ClientAbilityData.selectedSlot;
                gg.fill(sx, sy, sx + sw, sy + 18, cur ? 0xFF23323F : 0xFF101018);
                gg.renderOutline(sx, sy, sw, 18, cur ? 0xFFFFD24A : (eq != null ? eq.attr.color() : 0xFF555566));
                String label = (i + 1) + " " + (eq == null ? "空" : eq.displayName);
                gg.drawString(this.font, label, sx + 3, sy + 5, eq == null ? 0xFF777777 : eq.attr.color(), false);
            }
        } else {
            // ===== 右栏：已修功法（最多 10 门，全部同时生效，不分主副） =====
            var learned = ClientAbilityData.CAP.learnedPassiveSkills();
            gg.drawString(this.font, "§l已修功法 §7(" + learned.size() + "/" + CelestialSkyAbilityCapability.MAX_PASSIVE + ")",
                    rightX, slotTop - 10, 0xFFFFFF, true);
            int dy = slotTop;
            for (Skill ls : learned) {
                gg.fill(rightX, dy, rightX + rightW - 4, 18, 0xFF101018);
                gg.renderOutline(rightX, dy, rightW - 4, 18, ls.attr.color());
                gg.drawString(this.font, ls.displayName, rightX + 6, dy + 4, ls.attr.color(), false);
                dy += 20;
            }
            if (learned.isEmpty()) gg.drawString(this.font, "§7还没有修习功法", rightX + 6, slotTop + 6, 0xFF888888, false);
            // 功法说明
            dy = slotTop + 4 * 20 + 4;
            if (selSkill != null && selSkill.isPassive()) {
                gg.drawString(this.font, "§6" + selSkill.displayName, rightX, dy, 0xFFFFFF, false);
                gg.drawString(this.font, "§7" + selSkill.description, rightX, dy + 12, 0xFFAAAAAA, false);
            }
        }

        // 底部提示
        String hint;
        if (selSkill == null) hint = tab == 0 ? "§7左侧点选斗技 → 点右侧槽位装配（滚轮翻页）" : "§7左侧点选功法 → 点右侧已修列表修习/卸下";
        else if (selSkill.isPassive()) hint = ClientAbilityData.CAP.has(selSkill)
                ? "§7点右侧已修列表可卸下（功法最多 " + CelestialSkyAbilityCapability.MAX_PASSIVE + " 门）" : "§8未学会（用卷轴学）";
        else hint = "§7点右侧斗技槽装配";
        gg.drawString(this.font, hint, listX, panelY + panelH - 14, 0xFFAAAAAA, false);

        super.render(gg, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            List<Skill> shown = filtered();
            // 左栏点选
            if (mx >= listX && mx <= listX + listW && my >= listTop && my <= listBottom) {
                int idx = (int) ((my - listTop + scroll) / ROW_H);
                if (idx >= 0 && idx < shown.size()) {
                    selected = idx;
                    return true;
                }
            }
            if (tab == 0 && mx >= rightX && mx < rightX + rightW && my >= slotTop && my < slotTop + 4 * 20) {
                int col = (int) ((mx - rightX) / (rightW / 4));
                int row = (int) ((my - slotTop) / 20);
                int slot = (page - 1) * SLOTS_PER_PAGE + row * 4 + col;
                Skill sel = (selected >= 0 && selected < shown.size()) ? shown.get(selected) : null;
                if (slot < CelestialSkyAbilityCapability.SLOTS) {
                    if (sel != null && !sel.isPassive() && ClientAbilityData.CAP.has(sel)) {
                        Network.channel.sendToServer(new Network.EquipPacket(slot, sel.key));
                    }
                    // 点槽位即选中，V 轮盘会高亮这个槽
                    ClientAbilityData.selectedSlot = slot;
                    return true;
                }
            }
            if (tab == 1 && mx >= rightX && mx <= rightX + rightW && my >= slotTop && my <= slotTop + 4 * 20) {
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
        if (tab == 0 && mx >= rightX) {
            int totalPages = (CelestialSkyAbilityCapability.SLOTS + SLOTS_PER_PAGE - 1) / SLOTS_PER_PAGE;
            page = (int) net.minecraft.util.Mth.clamp(page + (delta > 0 ? -1 : 1), 1, totalPages);
            return true;
        }
        return super.mouseScrolled(mx, my, delta);
    }

    /** 打开当前斗技查看面板（物品栏左侧的小面板） */
    private void toggleCurrentSkillPanel() {
        if (this.minecraft != null && this.minecraft.player != null) {
            if (CurrentSkillPanel.isOpen()) CurrentSkillPanel.close();
            else CurrentSkillPanel.open(this.minecraft);
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
