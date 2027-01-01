package com.celestial_sky.battle.ui;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.network.Network;
import com.celestial_sky.battle.registry.Attr;
import com.celestial_sky.battle.registry.ModItems;
import com.celestial_sky.battle.registry.Realm;
import com.celestial_sky.battle.registry.Skill;
import com.celestial_sky.battle.registry.Skills;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 修炼管理总面板（G 打开），按《斗破苍穹》高品质 RPG 风格重画：
 *  - 顶部状态条：斗气（青蓝）/生命（红）双进度条 + 境界 + 体魄 + 寿元，均显示当前值/最大值
 *  - 左栏：角色身份信息（名称/身份势力/境界星级/称号/修炼状态）+ 属性总览
 *  - 中栏：功法修炼（当前选中功法详情：品阶/属性/恢复效果 + 已修功法列表）
 *  - 右栏：斗技装备槽网格（56 槽分页，已装备金色高亮）
 *  - 底部：境界突破条（当前/下一境界、斗气对比、突破材料与持有数、突破按钮）+ 功能导航
 * 视觉：半透明深蓝玻璃底 + 鎏金描边 + 属性色点缀。
 */
public class AbilityConfigScreen extends Screen {

    private static final net.minecraft.resources.ResourceLocation BG =
            new net.minecraft.resources.ResourceLocation("the_battle_of_the_celestial_sky", "textures/gui/panel_bg.png");

    /** 页签：0 = 斗技，1 = 功法（中栏列表共用，右栏展示不同） */
    private int tab = 0;
    /** 当前选中的列表技能（-1 无） */
    private int selected = -1;
    private Attr filterAttr = null;
    private boolean onlyLearned = false;
    private double scroll = 0;
    private int page = 1;

    // 布局
    private int rowH() { return Math.max(18, Math.min(26, (bodyBottom - bodyTop) / 9)); }
    private static final int SLOTS_PER_PAGE = 12;
    private int panelX, panelY, panelW, panelH;
    private int topY;          // 状态栏 y
    private int bodyTop;       // 主体区 y
    private int leftX, leftW;  // 左栏
    private int midX, midW;    // 中栏
    private int rightX, rightW;// 右栏
    private int bodyBottom;    // 主体区底
    private int breakY;        // 突破条 y

    /** 金色（已装备/主按钮） */
    private static final int GOLD = 0xFFFFD24A;
    private static final int GOLD_DIM = 0xFF8A6A3A;
    /** 玻璃底色：深蓝半透明 */
    private static final int GLASS = 0xC8_0A1226;

    public AbilityConfigScreen() {
        super(Component.literal("斗破苍穹 · 修炼面板"));
    }

    @Override
    protected void init() {
        // 自适应：面板尽量铺满视野，按分辨率给边距；所有尺寸由 panelW/panelH 推导
        int mx = Math.max(10, this.width / 40);
        int my = Math.max(8, this.height / 30);
        panelW = Math.min(this.width - mx * 2, 1200);
        panelH = Math.min(this.height - my * 2, 700);
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;

        topY = panelY + 20;
        bodyTop = topY + 34;
        breakY = panelY + panelH - 52;
        bodyBottom = breakY - 8;

        leftX = panelX + 10;  leftW = (int) (panelW * 0.24);
        rightW = (int) (panelW * 0.38);
        rightX = panelX + panelW - rightW - 10;
        midX = leftX + leftW + 10;
        midW = rightX - midX - 10;

        // ===== 底部导航：斗技 / 功法 / 身份 / 入定 / 完成 =====
        int navY = panelY + panelH - 20;
        int navH = 16;
        int navW = Math.max(60, (int) (panelW * 0.10));
        int navGap = 10;
        int navX = panelX + 14;
        addRenderableWidget(Button.builder(Component.literal(tab == 0 ? "§6§l◈ 斗技" : "§7斗技"), b -> { tab = 0; refresh(); })
                .bounds(navX, navY, navW, navH).build());
        addRenderableWidget(Button.builder(Component.literal(tab == 1 ? "§6§l◈ 功法" : "§7功法"), b -> { tab = 1; refresh(); })
                .bounds(navX + (navW + navGap), navY, navW, navH).build());
        addRenderableWidget(Button.builder(Component.literal("§6身份"), b -> {
                    var cap = ClientAbilityData.CAP;
                    var msg = cap.identityChosen
                            ? "§e" + cap.identityGender + " · " + cap.identityOrigin + " · " + cap.identityTalent + " · " + cap.cultivationAttr.title() + "系"
                            : "§c尚未使用轮回罗盘";
                    if (this.minecraft != null && this.minecraft.player != null)
                        this.minecraft.player.displayClientMessage(Component.literal(msg), true);
                }).bounds(navX + 2 * (navW + navGap), navY, navW, navH).build());
        // 入定（打坐状态下 ×2）
        addRenderableWidget(Button.builder(Component.literal(ClientAbilityData.CAP.meditating ? "§d退出入定" : "§d入定"), b ->
                        Network.channel.sendToServer(new Network.ToggleMeditatePacket()))
                .bounds(navX + 3 * (navW + navGap), navY, navW + 12, navH).build());
        // 关闭（右侧）
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(panelX + panelW - navW - 14, navY, navW, navH).build());

        // 属性筛选一排（中栏顶部）
        int bx = midX;
        Attr[] attrs = Attr.values();
        int bw = Math.max(18, (midW - 44) / (attrs.length + 1));
        for (int i = 0; i < attrs.length; i++) {
            Attr a = attrs[i];
            final Attr fa = a;
            addRenderableWidget(Button.builder(Component.literal(a.title()), b -> {
                        filterAttr = (filterAttr == fa) ? null : fa;
                        scroll = 0;
                    }).bounds(bx, bodyTop - 3, bw - 2, 14).build());
            bx += bw;
        }
        addRenderableWidget(Button.builder(Component.literal(onlyLearned ? "§a已学" : "§7全部"), b -> {
                    onlyLearned = !onlyLearned;
                    refresh();
                }).bounds(bx, bodyTop - 3, 36, 14).build());
    }

    private void refresh() { clearWidgets(); init(); }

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

    /** 统计背包里某属性元丹数量（客户端本地背包） */
    private int countPills(Player p, Attr attr) {
        if (!ClientAbilityData.CAP.identityChosen || attr == Attr.NONE) return 0;
        var ro = com.celestial_sky.battle.registry.ModItems.NING_QI_DAN;
        if (ro == null) return 0;
        int n = 0;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(ro.get())) n += inv.getItem(i).getCount();
        return n;
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        renderBackground(gg);

        // ===== 玻璃底板 + 鎏金双描边 =====
        gg.fill(panelX, panelY, panelX + panelW, panelY + panelH, GLASS);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        gg.setColor(0.85f, 0.85f, 0.95f, 0.5f);
        gg.blit(BG, panelX, panelY, 0, 0, panelW, panelH, panelW, panelH);
        gg.setColor(1f, 1f, 1f, 1f);
        gg.renderOutline(panelX, panelY, panelW, panelH, GOLD_DIM);
        gg.renderOutline(panelX + 1, panelY + 1, panelW - 2, panelH - 2, 0xFF4A3A20);
        // 角标装饰（四角金色小方块）
        for (int[] c : new int[][]{{2,2},{panelW-5,2},{2,panelH-5},{panelW-5,panelH-5}}) {
            gg.fill(panelX + c[0], panelY + c[1], panelX + c[0] + 3, panelY + c[1] + 3, GOLD);
        }

        // 标题
        gg.drawString(this.font, "§6§l斗破苍穹", panelX + 12, panelY + 6, 0xFFFFFF, true);
        gg.drawString(this.font, "§7修炼系统", panelX + 78, panelY + 7, 0xFFCCCCCC, false);

        // ===== 顶部状态条 =====
        renderTopBar(gg);

        // ===== 左栏：角色信息 + 属性总览 =====
        renderLeftPanel(gg);

        // ===== 中栏：功法修炼 / 技能列表 =====
        renderMidPanel(gg, mouseX, mouseY);

        // ===== 右栏：斗技槽 / 已修功法 =====
        renderRightPanel(gg, mouseX, mouseY);

        // ===== 底部：境界突破条 =====
        renderBreakBar(gg);

        super.render(gg, mouseX, mouseY, partialTick);
    }

    private void renderTopBar(GuiGraphics gg) {
        var cap = ClientAbilityData.CAP;
        Player p = this.minecraft == null ? null : this.minecraft.player;
        int barH = 9;
        int colW = (panelW - 24) / 5;

        // 斗气（青蓝）
        int x = panelX + 12;
        float frac = cap.chiPercent();
        gg.fill(x, topY, x + colW - 6, topY + barH, 0xFF1A1A26);
        gg.fill(x, topY, x + (int) ((colW - 6) * frac), topY + barH, 0xFF4AD8F0);
        gg.renderOutline(x, topY, colW - 6, barH, 0xFF2A6A7A);
        gg.drawString(this.font, String.format("§b斗气 §f%.0f§7/§f%.0f", cap.chi, cap.maxChi), x, topY + 11, 0xFFFFFF, true);

        // 生命（红）
        x += colW;
        float hp = p == null ? 0 : p.getHealth(), hpMax = p == null ? 1 : p.getMaxHealth();
        gg.fill(x, topY, x + colW - 6, topY + barH, 0xFF1A1A26);
        gg.fill(x, topY, x + (int) ((colW - 6) * (hp / Math.max(1, hpMax))), topY + barH, 0xFFE04040);
        gg.renderOutline(x, topY, colW - 6, barH, 0xFF7A2A2A);
        gg.drawString(this.font, String.format("§c生命 §f%.0f§7/§f%.0f", hp, hpMax), x, topY + 11, 0xFFFFFF, true);

        // 境界
        x += colW;
        gg.drawString(this.font, "§e境界", x, topY, 0xFFFFFF, true);
        gg.drawString(this.font, "§f" + cap.realmName(), x, topY + 11, 0xFFFFFF, true);

        // 体魄
        x += colW;
        gg.drawString(this.font, "§6体魄", x, topY, 0xFFFFFF, true);
        gg.drawString(this.font, "§f" + (int) cap.effectiveBodyStrength() + "级 §7(" + cap.bodyExp + "/" + (int) (cap.bodyStrength * 5) + ")", x, topY + 11, 0xFFFFFF, true);

        // 寿元
        x += colW;
        gg.drawString(this.font, "§d寿元", x, topY, 0xFFFFFF, true);
        gg.drawString(this.font, String.format("§f%.1f§7/§f%.0f§7年", cap.lifespanYears, cap.maxLifespanYears()), x, topY + 11, 0xFFFFFF, true);
    }

    private void renderLeftPanel(GuiGraphics gg) {
        var cap = ClientAbilityData.CAP;
        Player p = this.minecraft == null ? null : this.minecraft.player;
        int h = bodyBottom - bodyTop;

        // 角色信息块
        int infoH = Math.min(104, h);
        drawSubPanel(gg, leftX, bodyTop, leftW, infoH, "❖ 角色信息");
        int dy = bodyTop + 14;
        dy = drawKV(gg, leftX + 6, dy, leftW - 10, "姓名", p == null ? "-" : p.getName().getString());
        dy = drawKV(gg, leftX + 6, dy, leftW - 10, "身份", cap.identityChosen ? cap.identityOrigin : "未定");
        dy = drawKV(gg, leftX + 6, dy, leftW - 10, "势力", cap.identityChosen ? factionOf(cap.identityOrigin) : "无");
        dy = drawKV(gg, leftX + 6, dy, leftW - 10, "称号", cap.realmName());
        String state = cap.meditating ? "入定中 ×2" : cap.sitting ? "打坐中 ×3" : "未打坐";
        dy = drawKV(gg, leftX + 6, dy, leftW - 10, "状态", state);
        if (cap.yaoyuTicks > 0) dy = drawKV(gg, leftX + 6, dy, leftW - 10, "药浴", (cap.yaoyuTicks / 20) + "s");

        // 属性总览块
        int ovY = bodyTop + infoH + 6;
        int ovH = bodyBottom - ovY;
        if (ovH > 40) {
            drawSubPanel(gg, leftX, ovY, leftW, ovH, "❖ 属性总览");
            dy = ovY + 14;
            dy = drawKV(gg, leftX + 6, dy, leftW - 10, "斗气上限", String.format("%.0f", cap.maxChi));
            dy = drawKV(gg, leftX + 6, dy, leftW - 10, "斗技", equippedSlots(cap) + " 装配");
            dy = drawKV(gg, leftX + 6, dy, leftW - 10, "功法", cap.learnedPassives.size() + "/" + CelestialSkyAbilityCapability.MAX_PASSIVE + " 门");
            if (dy < bodyBottom - 8)
                drawKV(gg, leftX + 6, dy, leftW - 10, "斗气属性", cap.identityChosen ? cap.cultivationAttr.title() + "系" : "未定");
        }
    }

    /** 出身→势力归类（身份卡势力一行） */
    private String factionOf(String origin) {
        if (origin == null) return "无";
        if (origin.contains("宗") || origin.contains("阁") || origin.contains("塔") || origin.contains("殿") || origin.contains("学院")) return origin;
        if (origin.contains("家") || origin.contains("族") || origin.contains("皇室")) return origin;
        return origin;
    }

    private int drawKV(GuiGraphics gg, int x, int y, int w, String k, String v) {
        gg.drawString(this.font, "§6" + k, x, y, 0xFFFFFF, false);
        gg.drawString(this.font, "§f" + v, x, y + 9, 0xFFFFFF, false);
        return y + 19;
    }

    /** 金框小面板 + 小标题 */
    private void drawSubPanel(GuiGraphics gg, int x, int y, int w, int h, String title) {
        gg.fill(x, y, x + w, y + h, 0x66_10203A);
        gg.renderOutline(x, y, w, h, GOLD_DIM);
        gg.fill(x, y, x + w, y + 1, 0x88_8A6A3A);
        gg.drawString(this.font, "§6§l" + title, x + 5, y + 4, 0xFFFFFF, true);
    }

    private void renderMidPanel(GuiGraphics gg, int mouseX, int mouseY) {
        List<Skill> shown = filtered();
        int listTop = bodyTop + 20;
        int listBottom = bodyBottom;
        int visibleH = listBottom - listTop;
        int totalH = shown.size() * rowH();
        int maxScroll = Math.max(0, totalH - visibleH);
        scroll = net.minecraft.util.Mth.clamp(scroll, 0, maxScroll);

        drawSubPanel(gg, midX, bodyTop - 22, midW, 18, tab == 1 ? "◈ 功法修炼（点修习/卸下）" : "◈ 技能列表（点选查看）");

        gg.enableScissor(midX, listTop, midX + midW, listBottom);
        for (int i = 0; i < shown.size(); i++) {
            Skill s = shown.get(i);
            int ry = listTop + (int) (i * rowH() - scroll);
            if (ry + rowH() < listTop || ry > listBottom) continue;

            boolean learned = ClientAbilityData.CAP.has(s);
            boolean isSel = i == selected;
            int bg = isSel ? 0x66_2A4A2A : learned ? 0x66_1E2432 : 0x66_14141C;
            gg.fill(midX, ry, midX + midW, ry + rowH() - 2, bg);
            gg.fill(midX + 2, ry + 2, midX + 6, ry + rowH() - 6, s.attr.color());
            if (learned) com.celestial_sky.battle.client.SkillIcons.draw(gg, s, midX + 7, ry + 1, rowH() - 5);
            String rankTag = rankTag(s);
            gg.drawString(this.font, (learned ? "§f" : "§8") + s.displayName, midX + 8 + rowH(), ry + 1, 0xFFFFFF, false);
            gg.drawString(this.font, "§7" + s.attr.title() + "系 · " + s.rank.title() + " · " + rankTag
                            + (s.isPassive() ? " §a恢复+" + String.format("%.0f", passiveRegen(s)) + "/20t" : " §8" + (int) s.cooldownSeconds + "s · 耗" + s.chiCost),
                    midX + 8 + rowH(), ry + 11, 0xFFAAAAAA, false);
        }
        gg.disableScissor();

        if (maxScroll > 0) {
            int barH = Math.max(16, (int) (visibleH * (visibleH / (float) totalH)));
            int barY = listTop + (int) ((visibleH - barH) * (scroll / (float) maxScroll));
            gg.fill(midX + midW + 1, barY, midX + midW + 4, barY + barH, 0xFF888888);
        }

        // 选中技能详情（中栏底部）
        Skill sel = (selected >= 0 && selected < shown.size()) ? shown.get(selected) : null;
        if (sel != null) {
            int dY = bodyBottom - 24;
            gg.fill(midX, dY, midX + midW, bodyBottom, 0x88_10182A);
            gg.renderOutline(midX, dY, midW, 24, GOLD_DIM);
            gg.drawString(this.font, "§6" + sel.displayName + " §7[" + sel.rank.title() + "·" + sel.attr.title() + "系" + (sel.isPassive() ? "·功法" : "·斗技") + "]",
                    midX + 5, dY + 2, 0xFFFFFF, false);
            for (var line : this.font.split(Component.literal("§7" + sel.description), midW - 10)) {
                gg.drawString(this.font, line, midX + 5, dY + 12, 0xFFFFFF, false);
                break;
            }
        }
    }

    /** 已装配斗技数量 */
    private int equippedSlots(CelestialSkyAbilityCapability cap) {
        int n = 0;
        for (int i = 0; i < CelestialSkyAbilityCapability.SLOTS; i++) if (cap.equipped[i] != null) n++;
        return n;
    }

    private String rankTag(Skill s) {
        return s.rank.title();
    }

    /** 功法每 20 tick 恢复量（展示用） */
    private float passiveRegen(Skill s) {
        return (float) (s.power * 2);
    }

    private void renderRightPanel(GuiGraphics gg, int mouseX, int mouseY) {
        var cap = ClientAbilityData.CAP;
        int slotTop = bodyTop;

        if (tab == 0) {
            drawSubPanel(gg, rightX, slotTop, rightW, 18, "⚔ 斗技装备（金框=已装配）");
            int gridTop = slotTop + 22;
            int totalPages = (CelestialSkyAbilityCapability.SLOTS + SLOTS_PER_PAGE - 1) / SLOTS_PER_PAGE;
            page = net.minecraft.util.Mth.clamp(page, 1, totalPages);
            int rows = SLOTS_PER_PAGE / 3;
            int cellH = (bodyBottom - gridTop) / rows;
            int sw = rightW / 3 - 4;
            int sh = Math.min(30, cellH - 3);
            for (int k = 0; k < SLOTS_PER_PAGE; k++) {
                int i = (page - 1) * SLOTS_PER_PAGE + k;
                if (i >= CelestialSkyAbilityCapability.SLOTS) break;
                int col = k % 3, row = k / 3;
                int sx = rightX + col * (rightW / 3);
                int sy = gridTop + row * (cellH);
                Skill eq = cap.equippedAt(i);
                boolean cur = i == ClientAbilityData.selectedSlot;
                boolean filled = eq != null;
                gg.fill(sx, sy, sx + sw, sy + sh, filled ? 0x88_10203A : 0x88_0C0C14);
                // 已装配=亮金边；当前=更亮；空=暗边
                int border = cur ? GOLD : filled ? GOLD_DIM : 0xFF3A3A48;
                gg.renderOutline(sx, sy, sw, sh, border);
                if (filled) gg.renderOutline(sx + 1, sy + 1, sw - 2, sh - 2, 0x66_FFD24A);
                String name = filled ? eq.displayName : "+";
                int nameColor = filled ? eq.attr.color() : 0xFF555566;
                gg.drawString(this.font, name, sx + 4, sy + 3, nameColor, false);
                if (filled)
                    gg.drawString(this.font, "§7" + eq.rank.title() + " · " + eq.attr.title() + "系 · " + (int) eq.cooldownSeconds + "s",
                            sx + 4, sy + 13, 0xFF999999, false);
                else
                    gg.drawString(this.font, "§8可装配斗技", sx + 4, sy + 13, 0xFF555566, false);
                if (cur) gg.fill(sx, sy + sh - 2, sx + sw, sy + sh, GOLD);
            }
            // 页码
            gg.drawString(this.font, "§7槽位 " + ((page - 1) * SLOTS_PER_PAGE + 1) + "-" +
                            Math.min(CelestialSkyAbilityCapability.SLOTS, page * SLOTS_PER_PAGE) + "/" + CelestialSkyAbilityCapability.SLOTS + " §8(滚轮翻页)",
                    rightX, bodyBottom - 10, 0xFFFFFF, false);
        } else {
            // 功法管理：已修列表（最多 10 门，全部生效）
            drawSubPanel(gg, rightX, slotTop, rightW, 18, "☯ 已修功法 " + cap.learnedPassives.size() + "/" + CelestialSkyAbilityCapability.MAX_PASSIVE);
            var learned = cap.learnedPassiveSkills();
            int dy = slotTop + 22;
            for (Skill ls : learned) {
                gg.fill(rightX, dy, rightX + rightW - 6, dy + 18, 0x88_10203A);
                gg.renderOutline(rightX, dy, rightW - 6, 18, ls.attr.color());
                gg.drawString(this.font, "§f" + ls.displayName, rightX + 6, dy + 2, 0xFFFFFF, false);
                gg.drawString(this.font, "§7" + ls.rank.title() + " · " + ls.attr.title() + "系 · §a恢复+" + String.format("%.0f", passiveRegen(ls)) + "/20t",
                        rightX + 6, dy + 10, 0xFFAAAAAA, false);
                dy += 20;
                if (dy > bodyBottom - 20) break;
            }
            if (learned.isEmpty())
                gg.drawString(this.font, "§7还没有修习功法，去左侧选一门点修习", rightX + 6, slotTop + 26, 0xFF888888, false);
        }
    }

    private void renderBreakBar(GuiGraphics gg) {
        var cap = ClientAbilityData.CAP;
        Player p = this.minecraft == null ? null : this.minecraft.player;
        int h = 40;
        gg.fill(panelX + 8, breakY, panelX + panelW - 8, breakY + h, 0x88_0E1A30);
        gg.renderOutline(panelX + 8, breakY, panelW - 16, h, GOLD_DIM);
        gg.fill(panelX + 8, breakY, panelX + panelW - 8, breakY + 1, 0xAA_FFD24A);

        gg.drawString(this.font, "§6§l☸ 境界突破", panelX + 14, breakY + 4, 0xFFFFFF, true);

        // 当前/下一境界
        String cur = cap.realmName();
        String next;
        if (cap.realmStage < Realm.STAGES) next = cap.realm.stageName(cap.realmStage + 1);
        else if (cap.realm.hasNext()) next = cap.realm.next().stageName(1);
        else next = "已达斗帝";
        gg.drawString(this.font, "§7当前 §f" + cur, panelX + 14, breakY + 15, 0xFFFFFF, false);
        gg.drawString(this.font, "§7下一 §e" + next, panelX + 14, breakY + 26, 0xFFFFFF, false);

        // 斗气对比条（自适应：按面板宽度分配）
        int bx = panelX + Math.max(140, (int) (panelW * 0.24));
        int bw2 = Math.max(110, (int) (panelW * 0.22));
        float frac = cap.chi / Math.max(1, cap.maxChi);
        gg.drawString(this.font, String.format("§b斗气 %.0f / %.0f", cap.chi, cap.maxChi), bx, breakY + 6, 0xFFFFFF, false);
        gg.fill(bx, breakY + 16, bx + bw2, breakY + 24, 0xFF1A1A26);
        gg.fill(bx, breakY + 16, bx + (int) (bw2 * frac), breakY + 24, frac >= 1f ? GOLD : 0xFF4AD8F0);
        gg.renderOutline(bx, breakY + 16, bw2, 8, 0xFF2A6A7A);

        // 突破材料（元丹）
        if (p != null && cap.identityChosen && cap.cultivationAttr != Attr.NONE) {
            int have = countPills(p, cap.cultivationAttr);
            boolean ok = have >= 1;
            gg.drawString(this.font, (ok ? "§a✔ " : "§c✘ ") + cap.cultivationAttr.title() + "元丹 " + have + "/1",
                    bx, breakY + 27, 0xFFFFFF, false);
        } else {
            gg.drawString(this.font, "§a✔ 无需材料", bx, breakY + 27, 0xFFFFFF, false);
        }

        // 突破按钮（金框高亮）
        boolean ready = cap.chi >= cap.maxChi;
        int btnW = Math.max(80, (int) (panelW * 0.09)), btnH = 22;
        int btnX = panelX + panelW - btnW - 22;
        int btnY = breakY + (h - btnH) / 2;
        gg.fill(btnX, btnY, btnX + btnW, btnY + btnH, ready ? 0xAA_8A6A2A : 0xAA_20242E);
        gg.renderOutline(btnX, btnY, btnW, btnH, ready ? GOLD : 0xFF3A3A48);
        if (ready) gg.renderOutline(btnX + 1, btnY + 1, btnW - 2, btnH - 2, 0x88_FFD24A);
        gg.drawString(this.font, ready ? "§6§l⚡ 突破" : "§7突破",
                btnX + btnW / 2 - (ready ? 18 : 14), btnY + 7, 0xFFFFFF, true);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            List<Skill> shown = filtered();
            int listTop = bodyTop + 20;
            // 中栏点选
            if (mx >= midX && mx <= midX + midW && my >= listTop && my <= bodyBottom) {
                int idx = (int) ((my - listTop + scroll) / rowH());
                if (idx >= 0 && idx < shown.size()) {
                    selected = idx;
                    return true;
                }
            }
            // 右栏斗技槽点击
            if (tab == 0 && mx >= rightX && mx < rightX + rightW && my >= bodyTop + 22 && my < bodyBottom) {
                int gridTop = bodyTop + 22;
                int rows = SLOTS_PER_PAGE / 3;
                int cellH = (bodyBottom - gridTop) / rows;
                int row = (int) ((my - gridTop) / cellH);
                int col = (int) ((mx - rightX) / (rightW / 3));
                if (row < 0 || row >= rows || col < 0 || col > 2) return true;
                int slot = (page - 1) * SLOTS_PER_PAGE + row * 3 + col;
                Skill sel = (selected >= 0 && selected < shown.size()) ? shown.get(selected) : null;
                if (slot >= 0 && slot < CelestialSkyAbilityCapability.SLOTS) {
                    if (sel != null && !sel.isPassive() && ClientAbilityData.CAP.has(sel)) {
                        Network.channel.sendToServer(new Network.EquipPacket(slot, sel.key));
                    }
                    ClientAbilityData.selectedSlot = slot;
                    return true;
                }
            }
            // 功法修习/卸下
            if (tab == 1 && mx >= rightX && mx <= rightX + rightW && my >= bodyTop + 22 && my <= bodyBottom) {
                Skill sel = (selected >= 0 && selected < shown.size()) ? shown.get(selected) : null;
                if (sel != null && sel.isPassive() && ClientAbilityData.CAP.has(sel)) {
                    Network.channel.sendToServer(new Network.TogglePassivePacket(sel.key));
                    return true;
                }
            }
            // 突破按钮命中
            int btnW = Math.max(80, (int) (panelW * 0.09)), btnH = 22;
            int btnX = panelX + panelW - btnW - 22;
            int btnY = breakY + (40 - btnH) / 2;
            if (mx >= btnX && mx <= btnX + btnW && my >= btnY && my <= btnY + btnH) {
                Network.channel.sendToServer(new Network.BreakthroughPacket());
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (mx >= midX && mx <= midX + midW && my >= bodyTop && my <= bodyBottom) {
            scroll -= delta * rowH() * 2;
            return true;
        }
        if (tab == 0 && mx >= rightX) {
            int totalPages = (CelestialSkyAbilityCapability.SLOTS + SLOTS_PER_PAGE - 1) / SLOTS_PER_PAGE;
            page = (int) net.minecraft.util.Mth.clamp(page + (delta > 0 ? -1 : 1), 1, totalPages);
            return true;
        }
        return super.mouseScrolled(mx, my, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
