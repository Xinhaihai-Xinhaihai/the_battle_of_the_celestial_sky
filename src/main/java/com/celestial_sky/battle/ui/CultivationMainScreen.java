package com.celestial_sky.battle.ui;

import com.celestial_sky.battle.client.ClientAbilityData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * 多页面导航式修炼面板主框架（2027-01-02 重做）：
 *  - 固定顶部状态栏（斗气/生命/境界/体魄/寿元）
 *  - 固定左侧导航栏（功法/斗技/突破/身份），点击切换右侧内容区
 *  - 同一时间只显示一个页面，切换不丢数据、背景/顶栏不变
 *  - 16:9 横屏自适应：面板尺寸按分辨率动态计算，所有元素随比例缩放
 */
public class CultivationMainScreen extends Screen {

    private static final net.minecraft.resources.ResourceLocation BG =
            new net.minecraft.resources.ResourceLocation("the_battle_of_the_celestial_sky", "textures/gui/panel_bg.png");

    private static final int GOLD = 0xFFFFD24A;
    private static final int GOLD_DIM = 0xFF8A6A3A;
    private static final int GLASS = 0xCC_0A1226;
    private static final int GLASS_LIGHT = 0xAA_10203A;
    private static final int TEXT_DIM = 0xFF9AA6BE;

    /** 当前页面：0 功法 / 1 斗技 / 2 突破 / 3 身份 */
    private int page = 0;

    // 布局
    private int panelX, panelY, panelW, panelH;
    private int statusY, statusH;
    private int navX, navY, navW, navH;
    private int contentX, contentY, contentW, contentH;

    private CultivationPage cultivationPage;
    private SkillPage skillPage;
    private BreakthroughPage breakthroughPage;
    private IdentityPage identityPage;
    private AlchemyPage alchemyPage;

    public CultivationMainScreen() {
        super(Component.literal("斗破苍穹 · 修炼系统"));
    }

    @Override
    protected void init() {
        // 16:9 自适应：面板尽量铺满视野，边距按分辨率给
        int mx = Math.max(10, this.width / 40);
        int my = Math.max(8, this.height / 30);
        panelW = Math.min(this.width - mx * 2, 1280);
        panelH = Math.min(this.height - my * 2, 720);
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;

        statusY = panelY + 8;
        statusH = Math.max(30, (int) (panelH * 0.07));
        int navW2 = Math.max(120, (int) (panelW * 0.13));
        navX = panelX + 10;
        navY = statusY + statusH + 10;
        navW = navW2;
        navH = Math.max(38, (int) ((panelH - statusH - 20) / 5));
        contentX = navX + navW + 10;
        contentY = navY;
        contentW = panelX + panelW - contentX - 10;
        contentH = panelY + panelH - contentY - 10;

        // 四个页面对象只创建一次，切换页面不重建（保证页面状态与数据不丢）
        if (cultivationPage == null) cultivationPage = new CultivationPage(this);
        if (skillPage == null) skillPage = new SkillPage(this);
        if (breakthroughPage == null) breakthroughPage = new BreakthroughPage(this);
        if (identityPage == null) identityPage = new IdentityPage(this);
        if (alchemyPage == null) alchemyPage = new AlchemyPage(this);
        cultivationPage.layout(contentX, contentY, contentW, contentH);
        skillPage.layout(contentX, contentY, contentW, contentH);
        breakthroughPage.layout(contentX, contentY, contentW, contentH);
        identityPage.layout(contentX, contentY, contentW, contentH);
        alchemyPage.layout(contentX, contentY, contentW, contentH);
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        renderBackground(gg);

        // ===== 共享背景（所有页面同一背景，切换不重新生成） =====
        gg.fill(0, 0, width, height, 0x66000000);
        gg.fill(panelX, panelY, panelX + panelW, panelY + panelH, GLASS);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        gg.setColor(0.85f, 0.85f, 0.95f, 0.55f);
        gg.blit(BG, panelX, panelY, 0, 0, panelW, panelH, panelW, panelH);
        gg.setColor(1f, 1f, 1f, 1f);
        gg.renderOutline(panelX, panelY, panelW, panelH, GOLD_DIM);
        gg.renderOutline(panelX + 1, panelY + 1, panelW - 2, panelH - 2, 0xFF4A3A20);
        // 四角金色装饰
        for (int[] c : new int[][]{{2,2},{panelW-5,2},{2,panelH-5},{panelW-5,panelH-5}}) {
            gg.fill(panelX + c[0], panelY + c[1], panelX + c[0] + 3, panelY + c[1] + 3, GOLD);
        }

        // ===== 固定顶部状态栏（切页面不消失） =====
        renderStatusBar(gg);

        // ===== 固定左侧导航栏 =====
        renderNavBar(gg, mouseX, mouseY);

        // ===== 右侧当前页面（只画一个） =====
        switch (page) {
            case 0 -> cultivationPage.render(gg, mouseX, mouseY);
            case 1 -> skillPage.render(gg, mouseX, mouseY);
            case 2 -> breakthroughPage.render(gg, mouseX, mouseY);
            case 3 -> identityPage.render(gg, mouseX, mouseY);
            case 4 -> alchemyPage.render(gg, mouseX, mouseY);
        }

        super.render(gg, mouseX, mouseY, partialTick);
    }

    /** 顶部状态栏：标题 + 斗气/生命双进度条 + 境界 + 体魄 + 寿元 */
    private void renderStatusBar(GuiGraphics gg) {
        var cap = ClientAbilityData.CAP;
        var p = this.minecraft == null ? null : this.minecraft.player;

        gg.fill(panelX + 8, statusY, panelX + panelW - 8, statusY + statusH, 0xAA_0C1A30);
        gg.renderOutline(panelX + 8, statusY, panelW - 16, statusH, GOLD_DIM);
        gg.fill(panelX + 8, statusY, panelX + panelW - 8, statusY + 1, 0xAA_FFD24A);

        // 标题
        gg.drawString(this.font, "§6§l斗破苍穹", panelX + 14, statusY + 4, 0xFFFFFF, true);
        gg.drawString(this.font, "§7修炼系统", panelX + 14 + this.font.width("斗破苍穹") + 4, statusY + 4, 0xFFCCCCCC, false);

        int colX = panelX + (int) (panelW * 0.20);
        int colW = (panelW - (colX - panelX) - 16) / 5;
        int barH = 8;

        // 斗气（青蓝）
        int x = colX;
        float frac = cap.chiPercent();
        gg.fill(x, statusY + 4, x + colW - 8, statusY + 4 + barH, 0xFF1A1A26);
        gg.fill(x, statusY + 4, x + (int) ((colW - 8) * frac), statusY + 4 + barH, 0xFF4AD8F0);
        gg.renderOutline(x, statusY + 4, colW - 8, barH, 0xFF2A6A7A);
        gg.drawString(this.font, String.format("§b斗气 §f%.0f§7/§f%.0f", cap.chi, cap.maxChi), x, statusY + 4 + barH + 2, 0xFFFFFF, false);

        // 生命（红）
        x += colW;
        float hp = p == null ? 0 : p.getHealth(), hpMax = p == null ? 1 : p.getMaxHealth();
        gg.fill(x, statusY + 4, x + colW - 8, statusY + 4 + barH, 0xFF1A1A26);
        gg.fill(x, statusY + 4, x + (int) ((colW - 8) * (hp / Math.max(1, hpMax))), statusY + 4 + barH, 0xFFE04040);
        gg.renderOutline(x, statusY + 4, colW - 8, barH, 0xFF7A2A2A);
        gg.drawString(this.font, String.format("§c生命 §f%.0f§7/§f%.0f", hp, hpMax), x, statusY + 4 + barH + 2, 0xFFFFFF, false);

        // 境界
        x += colW;
        gg.drawString(this.font, "§e境界", x, statusY + 4, 0xFFFFFF, true);
        gg.drawString(this.font, "§f" + cap.realmName(), x, statusY + 4 + barH + 2, 0xFFFFFF, false);

        // 体魄
        x += colW;
        gg.drawString(this.font, "§6体魄", x, statusY + 4, 0xFFFFFF, true);
        gg.drawString(this.font, "§f" + (int) cap.effectiveBodyStrength() + "级 §7(" + cap.bodyExp + "/" + (int) (cap.bodyStrength * 5) + ")", x, statusY + 4 + barH + 2, 0xFFFFFF, false);

        // 寿元
        x += colW;
        gg.drawString(this.font, "§d寿元", x, statusY + 4, 0xFFFFFF, true);
        gg.drawString(this.font, String.format("§f%.1f§7/§f%.0f§7年", cap.lifespanYears, cap.maxLifespanYears()), x, statusY + 4 + barH + 2, 0xFFFFFF, false);
    }

    /** 固定左侧导航栏：四个功能按钮，选中金色高亮发光 */
    private void renderNavBar(GuiGraphics gg, int mouseX, int mouseY) {
        String[] labels = {"功法", "斗技", "突破", "身份", "炼药"};
        String[] icons = {"✦", "⚔", "⚡", "☯", "⚗"};
        int btnW = navW;
        int btnH = Math.max(30, navH - 8);
        for (int i = 0; i < 5; i++) {
            int by = navY + i * navH;
            boolean sel = page == i;
            boolean hover = mouseX >= navX && mouseX <= navX + btnW && mouseY >= by && mouseY <= by + btnH;

            if (sel) {
                // 选中：金色发光边框 + 亮金底
                gg.fill(navX - 1, by - 1, navX + btnW + 1, by + btnH + 1, 0x44_FFD24A);
                gg.fill(navX, by, navX + btnW, by + btnH, 0xCC_5A4A20);
                gg.renderOutline(navX, by, btnW, btnH, GOLD);
                gg.renderOutline(navX + 1, by + 1, btnW - 2, btnH - 2, 0x88_FFE9A0);
                gg.fill(navX, by, navX + 3, by + btnH, GOLD);
            } else {
                gg.fill(navX, by, navX + btnW, by + btnH, hover ? 0xCC_16264A : GLASS_LIGHT);
                gg.renderOutline(navX, by, btnW, btnH, hover ? 0xFF_6A8AC0 : 0x88_3A4A6A);
                gg.fill(navX, by, navX + 2, by + btnH, 0x88_3A4A6A);
            }
            int textColor = sel ? 0xFFFFE9A0 : 0xFFE0E6F0;
            gg.drawString(this.font, icons[i], navX + 8, by + (btnH - 8) / 2, sel ? GOLD : 0xFF9AA6BE, true);
            gg.drawString(this.font, (sel ? "§6§l" : "§f") + labels[i], navX + 24, by + (btnH - 8) / 2, 0xFFFFFF, true);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            // 左侧导航点击：切换页面
            for (int i = 0; i < 5; i++) {
                int by = navY + i * navH;
                int btnH = Math.max(30, navH - 8);
                if (mx >= navX && mx <= navX + navW && my >= by && my <= by + btnH) {
                    page = i;
                    return true;
                }
            }
            // 右侧内容区：转发给当前页面
            if (mx >= contentX && mx <= contentX + contentW && my >= contentY && my <= contentY + contentH) {
                switch (page) {
                    case 0 -> { if (cultivationPage.mouseClicked(mx, my, button)) return true; }
                    case 1 -> { if (skillPage.mouseClicked(mx, my, button)) return true; }
                    case 2 -> { if (breakthroughPage.mouseClicked(mx, my, button)) return true; }
                    case 3 -> { if (identityPage.mouseClicked(mx, my, button)) return true; }
                    case 4 -> { if (alchemyPage.mouseClicked(mx, my, button)) return true; }
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (mx >= contentX && mx <= contentX + contentW && my >= contentY && my <= contentY + contentH) {
            switch (page) {
                case 0 -> { if (cultivationPage.mouseScrolled(mx, my, delta)) return true; }
                case 1 -> { if (skillPage.mouseScrolled(mx, my, delta)) return true; }
                case 2 -> { if (breakthroughPage.mouseScrolled(mx, my, delta)) return true; }
                case 3 -> { if (identityPage.mouseScrolled(mx, my, delta)) return true; }
                case 4 -> { if (alchemyPage.mouseScrolled(mx, my, delta)) return true; }
            }
        }
        return super.mouseScrolled(mx, my, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    // 供子页面使用
    public net.minecraft.client.gui.Font font() { return this.font; }
    public net.minecraft.client.Minecraft minecraft() { return this.minecraft; }
    public int contentX() { return contentX; }
    public int contentY() { return contentY; }
    public int contentW() { return contentW; }
    public int contentH() { return contentH; }
}
