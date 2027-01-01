package com.celestial_sky.battle.ui;

import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.network.Network;
import com.celestial_sky.battle.registry.Attr;
import com.celestial_sky.battle.registry.IdentityData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 轮回命牌界面（2027-01-01 重做，参考心海海给的命牌设计图）：
 *  - 左上「斗破苍穹 · 轮回命牌」，顶部居中标题「请选择你的身份与出身」+ 副标题
 *  - 左侧紫色轮回法阵（动态旋转符文环 + 盘膝剪影 + 灵气光晕）
 *  - 中央四张选择卡片：性别 / 出身 / 天赋 / 斗气属性（点击切换，选中鎏金高亮）
 *  - 右侧「命牌介绍」面板，随当前选项变化 + 下方「当前选择」汇总
 *  - 底部「确认选择」金色发光主按钮 +「返回」深蓝描边按钮
 * 全部用代码绘制，不依赖额外贴图；16:9 横屏 16:9 自适应缩放。
 */
public class IdentityScreen extends Screen {
    private int genderIdx = 0;
    private int originIdx = 0;
    private int talentIdx = 0;
    private int attrIdx = 0;

    /** 当前展开的选择弹层：-1 无，0 性别，1 出身，2 天赋，3 属性 */
    private int openPicker = -1;
    private int pickerScroll = 0;

    private int px, py, pw, ph;

    // 配色
    private static final int GOLD = 0xFFFFD24A;
    private static final int GOLD_DIM = 0xFF8A6A3A;
    private static final int PANEL_BG = 0xC0101626;
    private static final int PANEL_BG_LIGHT = 0xA0182236;
    private static final int PURPLE = 0xFF9A6BFF;
    private static final int TEXT_MAIN = 0xFFF0F4FF;
    private static final int TEXT_DIM = 0xFF9AA6BE;
    private static final int TEXT_GOLD = 0xFFF5D98A;

    public IdentityScreen() {
        super(Component.literal("轮回命牌"));
        var cap = ClientAbilityData.CAP;
        if (cap.identityChosen) {
            genderIdx = Math.max(0, indexOf(IdentityData.GENDERS, cap.identityGender));
            originIdx = IdentityData.originIndex(cap.identityOrigin);
            talentIdx = IdentityData.talentIndex(cap.identityTalent);
            for (int i = 0; i < IdentityData.ATTRS.length; i++)
                if (IdentityData.ATTRS[i] == cap.cultivationAttr) attrIdx = i;
        }
    }

    private static int indexOf(String[] arr, String v) {
        for (int i = 0; i < arr.length; i++) if (arr[i].equals(v)) return i;
        return 0;
    }

    @Override
    protected void init() {
        // 自适应：16:9 比例面板，四周留边
        pw = Math.min(width - 40, 960);
        ph = Math.min(height - 40, (int) (pw * 9 / 16f));
        if (ph > height - 40) { ph = height - 40; pw = (int) (ph * 16 / 9f); }
        px = (width - pw) / 2;
        py = (height - ph) / 2;
    }

    // ==================== 渲染 ====================
    @Override
    public void render(GuiGraphics gg, int mx, int my, float pt) {
        // 背景：整屏深邃夜空 + 云海渐变
        gg.fillGradient(0, 0, width, height, 0xFF0A1120, 0xFF141B34);
        gg.fillGradient(0, 0, width, height, 0x00000000, 0xFF1A1436);

        float s = pw / 960f; // 缩放系数

        // 顶部标题栏
        gg.drawString(font, "§6§l斗破苍穹", px + (int) (24 * s), py + (int) (16 * s), GOLD, true);
        if (s >= 0.7f)
            gg.drawString(font, "§d轮回命牌", px + (int) (104 * s), py + (int) (18 * s), 0xFFD8B4FE, true);

        String title = "请选择你的身份与出身";
        gg.drawString(font, "§f" + title, px + pw / 2 - font.width(title) / 2,
                py + (int) (18 * s), 0xFFFFFF, true);
        String sub = "此乃轮回命牌，决定你此世的凡尘起点";
        gg.drawString(font, "§7" + sub, px + pw / 2 - font.width(sub) / 2,
                py + (int) (42 * s), TEXT_DIM, false);

        // 左侧轮回法阵
        drawWheel(gg, px + (int) (150 * s), py + (int) (ph * 0.52f), (int) (95 * s));

        // 中央四张卡片
        int cardX = px + (int) (300 * s);
        int cardW = (int) (360 * s);
        int cardH = (int) (66 * s);
        int cardGap = (int) (14 * s);
        int cardY = py + (int) (96 * s);

        drawCard(gg, cardX, cardY, cardW, cardH, 0, "性别", IdentityData.GENDERS[genderIdx],
                genderDesc(genderIdx), mx, my);
        drawCard(gg, cardX, cardY + (cardH + cardGap), cardW, cardH, 1, "出身",
                IdentityData.ORIGINS[originIdx], IdentityData.ORIGIN_DESC[originIdx], mx, my);
        drawCard(gg, cardX, cardY + (cardH + cardGap) * 2, cardW, cardH, 2, "天赋",
                IdentityData.TALENTS[talentIdx], IdentityData.TALENT_DESC[talentIdx], mx, my);
        drawCard(gg, cardX, cardY + (cardH + cardGap) * 3, cardW, cardH, 3, "斗气属性",
                IdentityData.ATTRS[attrIdx].title() + "系", attrDesc(IdentityData.ATTRS[attrIdx]), mx, my);

        // 右侧命牌介绍面板
        int infoX = px + (int) (690 * s);
        int infoY = py + (int) (70 * s);
        int infoW = (int) (250 * s);
        int infoH = (int) (232 * s);
        gg.fill(infoX, infoY, infoX + infoW, infoY + infoH, PANEL_BG);
        gg.renderOutline(infoX, infoY, infoW, infoH, GOLD_DIM);
        gg.drawString(font, "§6◆ 命牌介绍", infoX + 12, infoY + 10, TEXT_GOLD, true);

        int ty = infoY + 30;
        for (var line : font.split(Component.literal("§7" + identityIntro()), infoW - 24)) {
            gg.drawString(font, line, infoX + 12, ty, TEXT_DIM, false);
            ty += 11;
        }

        // 当前选择汇总
        ty = infoY + (int) (infoH * 0.52f);
        gg.drawString(font, "§6──── 当前选择 ────", infoX + 12, ty, TEXT_GOLD, false);
        ty += 14;
        gg.drawString(font, "§7性别：§f" + IdentityData.GENDERS[genderIdx], infoX + 12, ty, TEXT_MAIN, false);
        ty += 14;
        gg.drawString(font, "§7出身：§f" + IdentityData.ORIGINS[originIdx], infoX + 12, ty, TEXT_MAIN, false);
        ty += 14;
        gg.drawString(font, "§7天赋：§f" + IdentityData.TALENTS[talentIdx], infoX + 12, ty, TEXT_MAIN, false);
        ty += 14;
        gg.drawString(font, "§7斗气属性：§f" + IdentityData.ATTRS[attrIdx].title() + "系", infoX + 12, ty,
                IdentityData.ATTRS[attrIdx].color(), false);

        // 底部按钮
        int btnW = (int) (170 * s);
        int btnH = (int) (30 * s);
        int bx = px + pw / 2 - btnW / 2;
        int by = py + ph - (int) (66 * s);
        boolean hoverConfirm = inRect(mx, my, bx, by, btnW, btnH);
        // 确认选择（金色发光主按钮）
        if (hoverConfirm) gg.fill(bx - 2, by - 2, bx + btnW + 2, by + btnH + 2, 0x55FFD24A);
        gg.fillGradient(bx, by, bx + btnW, by + btnH, 0xFFE8B84A, 0xFFB8862A);
        gg.renderOutline(bx, by, btnW, btnH, GOLD);
        String ok = "确认选择";
        gg.drawString(font, "§f§l" + ok, bx + btnW / 2 - font.width(ok) / 2,
                by + btnH / 2 - 4, 0xFFFFFFFF, true);

        // 返回
        int backW = (int) (110 * s);
        int backH = (int) (24 * s);
        int backX = px + pw / 2 - backW / 2;
        int backY = by + btnH + (int) (8 * s);
        boolean hoverBack = inRect(mx, my, backX, backY, backW, backH);
        gg.fill(backX, backY, backX + backW, backY + backH, hoverBack ? 0xCC1E2B48 : 0xAA16203A);
        gg.renderOutline(backX, backY, backW, backH, 0xFF3A4A6E);
        String back = "返回";
        gg.drawString(font, "§b" + back, backX + backW / 2 - font.width(back) / 2,
                backY + backH / 2 - 4, 0xFF9FC4FF, false);

        // 弹层选择
        if (openPicker >= 0) drawPicker(gg, mx, my, s);

        super.render(gg, mx, my, pt);
    }

    /** 左侧紫色轮回法阵：同心符文环 + 六道轮回印记 + 盘膝剪影（时间驱动旋转/脉动） */
    private void drawWheel(GuiGraphics gg, int cx, int cy, int r) {
        long t = System.currentTimeMillis();
        float spin = (t % 24000) / 24000f;

        // 光晕
        for (int i = 3; i >= 1; i--)
            gg.fill(cx - r * i / 3, cy - r * i / 3, cx + r * i / 3, cy + r * i / 3, 0x18 + i * 0x06 + 0x55000000 * 0);

        // 外环
        drawCircle(gg, cx, cy, r, 0xFF9A6BFF);
        drawCircle(gg, cx, cy, r - 4, 0xFF6A4BC4);
        drawCircle(gg, cx, cy, (int) (r * 0.72f), 0xFF7A5BD4);
        drawCircle(gg, cx, cy, (int) (r * 0.45f), 0xFF8A6BE8);

        // 六道轮回印记：绕圈旋转的六个光点
        for (int i = 0; i < 6; i++) {
            double ang = spin * Math.PI * 2 + i * Math.PI / 3;
            int sx = cx + (int) (Math.cos(ang) * r * 0.58f);
            int sy = cy + (int) (Math.sin(ang) * r * 0.58f);
            gg.fill(sx - 5, sy - 5, sx + 5, sy + 5, 0xCCD8B4FE);
            gg.fill(sx - 2, sy - 2, sx + 2, sy + 2, 0xFFFFFFFF);
        }
        // 反向符文环点
        for (int i = 0; i < 12; i++) {
            double ang = -spin * Math.PI * 2 + i * Math.PI / 6;
            int sx = cx + (int) (Math.cos(ang) * r * 0.86f);
            int sy = cy + (int) (Math.sin(ang) * r * 0.86f);
            gg.fill(sx - 2, sy - 2, sx + 2, sy + 2, 0xFFB79CFF);
        }

        // 中央盘膝剪影（简化三角形+圆头）
        gg.fill(cx - r / 5, cy - r / 3, cx + r / 5, cy - r / 6, 0xFF1A1530); // 头
        gg.fill(cx - r / 4, cy - r / 8, cx + r / 4, cy + r / 3, 0xFF1A1530); // 身体
        gg.fill(cx - r / 2, cy + r / 3, cx + r / 2, cy + r / 3 + r / 8, 0xFF1A1530); // 盘膝

        // 垂直光柱
        gg.fillGradient(cx - 2, cy - r - 20, cx + 2, cy + r + 20, 0x00000000, 0x66C4A6FF);
    }

    private void drawCircle(GuiGraphics gg, int cx, int cy, int r, int color) {
        int steps = Math.max(24, r / 2);
        for (int i = 0; i < steps; i++) {
            double a = i * Math.PI * 2 / steps;
            gg.fill(cx + (int) (Math.cos(a) * r) - 1, cy + (int) (Math.sin(a) * r) - 1,
                    cx + (int) (Math.cos(a) * r) + 1, cy + (int) (Math.sin(a) * r) + 1, color);
        }
    }

    /** 选择卡片 */
    private void drawCard(GuiGraphics gg, int x, int y, int w, int h, int idx, String label,
                          String value, String desc, int mx, int my) {
        boolean hover = inRect(mx, my, x, y, w, h);
        // 玻璃面板
        gg.fillGradient(x, y, x + w, y + h, hover ? 0xD21E2C4A : PANEL_BG_LIGHT, 0xC0121828);
        // 鎏金边框（选中高亮 + 悬停发光）
        int border = hover ? GOLD : GOLD_DIM;
        gg.renderOutline(x, y, w, h, border);
        if (hover) gg.renderOutline(x - 1, y - 1, w + 2, h + 2, 0x66FFD24A);

        // 左侧图标（菱形光点）
        int ix = x + 16, iy = y + h / 2;
        gg.fill(ix - 8, iy - 8, ix + 8, iy + 8, 0x33B79CFF);
        gg.fill(ix - 5, iy - 5, ix + 5, iy + 5, 0xCC7A5BD4);
        gg.fill(ix - 2, iy - 2, ix + 2, iy + 2, 0xFFFFFFFF);

        gg.drawString(font, "§7" + label + "：§f§l" + value, x + 34, y + 10, TEXT_MAIN, true);
        gg.drawString(font, "§7" + desc, x + 34, y + 30, TEXT_DIM, false);

        // 右侧选中圆点 / 勾
        int cx = x + w - 22, cy = y + h / 2;
        gg.fill(cx - 8, cy - 8, cx + 8, cy + 8, 0x66FFD24A);
        gg.drawString(font, "§6✓", cx - 4, cy - 5, GOLD, true);
    }

    /** 弹层：列出当前项的选项（可滚动、点击选择） */
    private void drawPicker(GuiGraphics gg, int mx, int my, float s) {
        List<String> opts = new ArrayList<>();
        int cur = 0;
        switch (openPicker) {
            case 0: for (String g : IdentityData.GENDERS) opts.add(g); cur = genderIdx; break;
            case 1: for (String o : IdentityData.ORIGINS) opts.add(o); cur = originIdx; break;
            case 2: for (String t : IdentityData.TALENTS) opts.add(t); cur = talentIdx; break;
            case 3: for (Attr a : IdentityData.ATTRS) opts.add(a.title() + "系"); cur = attrIdx; break;
        }
        int rowH = (int) (20 * s);
        int listW = (int) (300 * s);
        int maxRows = Math.min(opts.size(), 9);
        int listH = maxRows * rowH + 12;
        int lx = px + pw / 2 - listW / 2;
        int ly = py + (int) (ph / 2 - listH / 2);

        gg.fill(lx, ly, lx + listW, ly + listH, 0xF0080C18);
        gg.renderOutline(lx, ly, listW, listH, GOLD);

        int start = Math.max(0, Math.min(pickerScroll, opts.size() - maxRows));
        for (int i = 0; i < maxRows && start + i < opts.size(); i++) {
            int idx = start + i;
            int ry = ly + 6 + i * rowH;
            boolean hover = inRect(mx, my, lx + 4, ry, listW - 8, rowH - 2);
            boolean selected = idx == cur;
            gg.fill(lx + 4, ry, lx + listW - 4, ry + rowH - 2,
                    selected ? 0x66FFD24A : (hover ? 0x55202C4A : 0x00181E30));
            gg.drawString(font, (selected ? "§6" : "§f") + opts.get(idx), lx + 12, ry + 6,
                    selected ? GOLD : TEXT_MAIN, selected);
            if (selected) gg.drawString(font, "§6✓", lx + listW - 20, ry + 6, GOLD, true);
        }
    }

    // ==================== 交互 ====================
    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        float s = pw / 960f;
        if (openPicker >= 0) {
            // 点击弹层行
            List<String> opts = new ArrayList<>();
            switch (openPicker) {
                case 0: for (String g : IdentityData.GENDERS) opts.add(g); break;
                case 1: for (String o : IdentityData.ORIGINS) opts.add(o); break;
                case 2: for (String t : IdentityData.TALENTS) opts.add(t); break;
                case 3: for (Attr a : IdentityData.ATTRS) opts.add(a.title() + "系"); break;
            }
            int rowH = (int) (20 * s);
            int listW = (int) (300 * s);
            int maxRows = Math.min(opts.size(), 9);
            int listH = maxRows * rowH + 12;
            int lx = px + pw / 2 - listW / 2;
            int ly = py + (int) (ph / 2 - listH / 2);
            int start = Math.max(0, Math.min(pickerScroll, opts.size() - maxRows));
            for (int i = 0; i < maxRows && start + i < opts.size(); i++) {
                int ry = ly + 6 + i * rowH;
                if (inRect((int) mx, (int) my, lx + 4, ry, listW - 8, rowH - 2)) {
                    int picked = start + i;
                    switch (openPicker) {
                        case 0 -> genderIdx = picked;
                        case 1 -> originIdx = picked;
                        case 2 -> talentIdx = picked;
                        case 3 -> attrIdx = picked;
                    }
                    openPicker = -1;
                    return true;
                }
            }
            openPicker = -1; // 点外面关掉
            return true;
        }

        int cardX = px + (int) (300 * s);
        int cardW = (int) (360 * s);
        int cardH = (int) (66 * s);
        int cardGap = (int) (14 * s);
        int cardY = py + (int) (96 * s);
        for (int i = 0; i < 4; i++) {
            if (inRect((int) mx, (int) my, cardX, cardY + (cardH + cardGap) * i, cardW, cardH)) {
                openPicker = i;
                pickerScroll = 0;
                return true;
            }
        }

        int btnW = (int) (170 * s);
        int btnH = (int) (30 * s);
        int bx = px + pw / 2 - btnW / 2;
        int by = py + ph - (int) (66 * s);
        if (inRect((int) mx, (int) my, bx, by, btnW, btnH)) {
            Network.channel.sendToServer(new Network.IdentityPacket(
                    IdentityData.GENDERS[genderIdx], IdentityData.ORIGINS[originIdx],
                    IdentityData.TALENTS[talentIdx], IdentityData.ATTRS[attrIdx].name()));
            onClose();
            return true;
        }

        int backW = (int) (110 * s);
        int backH = (int) (24 * s);
        int backX = px + pw / 2 - backW / 2;
        int backY = by + btnH + (int) (8 * s);
        if (inRect((int) mx, (int) my, backX, backY, backW, backH)) {
            onClose();
            return true;
        }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (openPicker >= 0) {
            pickerScroll = Math.max(0, pickerScroll - (int) Math.signum(delta));
            return true;
        }
        return super.mouseScrolled(mx, my, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    private static boolean inRect(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private String genderDesc(int i) {
        return i == 0 ? "浩然男儿，执剑问天" : "灵秀女子，素手可擎天";
    }

    private String attrDesc(Attr a) {
        switch (a) {
            case GOLD: return "锋锐无匹，金系斗气";
            case WOOD: return "生生不息，木系斗气";
            case WATER: return "柔中带刚，水系斗气";
            case FIRE: return "炽烈霸道，火系斗气";
            case EARTH: return "厚重沉稳，土系斗气";
            case ICE: return "冰寒彻骨，冰系斗气";
            case THUNDER: return "雷霆万钧，雷系斗气";
            case WIND: return "飘忽难测，风系斗气";
            case BEAST: return "凶悍野性，兽系斗气";
            default: return "无限可能，随心而动";
        }
    }

    /** 命牌介绍文案：随当前选择动态变化 */
    private String identityIntro() {
        return "轮回之中，命牌再现，你的身份与出身，将决定这一世的起点与机缘……\n\n"
                + "出身「" + IdentityData.ORIGINS[originIdx] + "」——" + IdentityData.ORIGIN_DESC[originIdx] + "\n"
                + "天赋「" + IdentityData.TALENTS[talentIdx] + "」——" + IdentityData.TALENT_DESC[talentIdx] + "\n"
                + "斗气「" + IdentityData.ATTRS[attrIdx].title() + "系」——" + attrDesc(IdentityData.ATTRS[attrIdx]);
    }
}
