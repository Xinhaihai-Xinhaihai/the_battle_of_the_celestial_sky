package com.celestial_sky.battle.ui;

import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.network.Network;
import com.celestial_sky.battle.registry.AlchemistRank;
import com.celestial_sky.battle.registry.FireSource;
import com.celestial_sky.battle.registry.PillRecipe;
import com.celestial_sky.battle.registry.PillRecipes;
import com.celestial_sky.battle.registry.SoulRealm;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/**
 * 炼药界面（2027-01-02 新增）：选择丹方 → 按顺序投入药材（火候）→ 切换火种。
 * 客户端只发意图包，服务端校验并持有状态机；界面仅负责显示。
 */
public class AlchemyPage {

    private final CultivationMainScreen main;
    private int x, y, w, h;
    private int selectedRecipe = 0;
    private int selectedFire = 0;
    private int selectedFlame = 0;

    private static final int GOLD = 0xFFFFD24A;
    private static final int GOLD_DIM = 0xFF8A6A3A;
    private static final int GLASS = 0xCC_0E1A30;

    public AlchemyPage(CultivationMainScreen main) { this.main = main; }

    public void layout(int x, int y, int w, int h) {
        this.x = x; this.y = y; this.w = w; this.h = h;
    }

    public void render(GuiGraphics gg, int mouseX, int mouseY) {
        var cap = ClientAbilityData.CAP;
        gg.fill(x, y, x + w, y + h, GLASS);
        gg.renderOutline(x, y, w, h, GOLD_DIM);
        gg.fill(x, y, x + w, y + 1, 0xAA_FFD24A);
        gg.drawString(main.font(), "§6§l⚗ 炼药台", x + 8, y + 4, 0xFFFFFF, true);

        // 左上：丹方列表
        int listW = (int) (w * 0.34);
        int listY = y + 20;
        gg.drawString(main.font(), "§6丹方", x + 10, listY, 0xFFFFFF, true);
        List<PillRecipe> list = PillRecipes.all();
        int rowH = 26;
        for (int i = 0; i < list.size(); i++) {
            PillRecipe r = list.get(i);
            int ry = listY + 14 + i * rowH;
            boolean sel = i == selectedRecipe;
            gg.fill(x + 8, ry, x + listW - 8, ry + rowH - 3, sel ? 0xCC_2A3A2A : 0xCC_101A2E);
            gg.renderOutline(x + 8, ry, listW - 16, rowH - 3, sel ? GOLD : GOLD_DIM);
            gg.drawString(main.font(), "§f" + r.name + " §7" + r.tier + "品", x + 12, ry + 4, 0xFFFFFF, false);
            // 灵魂不足 / 未解锁 提示
            boolean soulOk = cap.soulRealm.tier >= r.requiredSoul.tier;
            boolean rankOk = cap.alchemistRank.canCraft(r.tier);
            String tag = !r.unlocked ? "§8未解锁丹方" : !soulOk ? "§c灵魂不足" : !rankOk ? "§c等级不足" : "§a可炼";
            gg.drawString(main.font(), tag, x + listW - 60, ry + 4, 0xFFFFFF, false);
        }

        // 右上：丹方详情
        int rx = x + listW + 4;
        int rw = w - listW - 4;
        PillRecipe sel = list.isEmpty() ? null : list.get(Math.min(selectedRecipe, list.size() - 1));
        if (sel != null) {
            gg.drawString(main.font(), "§6§l◈ " + sel.name, rx, listY, 0xFFFFFF, true);
            gg.drawString(main.font(), "§7品阶 §f" + sel.tier + "品  难度 §f" + sel.difficulty, rx, listY + 14, 0xFFFFFF, false);
            gg.drawString(main.font(), "§7需要灵魂 §f" + sel.requiredSoul.title + "  等级 §f" + sel.requiredRank.title, rx, listY + 26, 0xFFFFFF, false);
            gg.drawString(main.font(), "§d服用效果 §f" + sel.effectDesc, rx, listY + 38, 0xFFFFFF, false);
            int iy = listY + 56;
            gg.drawString(main.font(), "§6药材（按顺序投入）", rx, iy, 0xFFFFFF, true);
            iy += 14;
            for (int i = 0; i < sel.ingredients.length; i++) {
                PillRecipe.Ingredient ing = sel.ingredients[i];
                var mat = com.celestial_sky.battle.registry.AlchemyMaterials.byId(ing.itemId);
                String cn = mat != null ? mat.cn() : ing.itemId;
                gg.drawString(main.font(), "§f" + (i + 1) + ". " + cn + " ×" + ing.amount
                        + " §7火力 " + (int) ing.fireMin + "-" + (int) ing.fireMax, rx, iy, 0xFFFFFF, false);
                iy += 12;
            }
            // 火种选择
            iy += 8;
            gg.drawString(main.font(), "§6火种", rx, iy, 0xFFFFFF, true);
            iy += 14;
            FireSource[] fs = FireSource.values();
            for (int i = 0; i < fs.length; i++) {
                boolean selF = i == selectedFire;
                gg.fill(rx, iy, rx + 80, iy + 12, selF ? 0xCC_6A5020 : 0xCC_101A2E);
                gg.renderOutline(rx, iy, 80, 12, selF ? GOLD : GOLD_DIM);
                gg.drawString(main.font(), "§f" + fs[i].title, rx + 3, iy + 2, 0xFFFFFF, false);
                iy += 14;
            }
            // 异火列表
            iy += 6;
            gg.drawString(main.font(), "§6异火（已收服）", rx, iy, 0xFFFFFF, true);
            iy += 12;
            if (cap.ownedFlames.isEmpty()) {
                gg.drawString(main.font(), "§8无", rx, iy, 0xFF888888, false);
                iy += 12;
            } else {
                for (int i = 0; i < cap.ownedFlames.size(); i++) {
                    boolean selFl = i == selectedFlame;
                    gg.fill(rx, iy, rx + 110, iy + 12, selFl ? 0xCC_6A5020 : 0xCC_101A2E);
                    gg.renderOutline(rx, iy, 110, 12, selFl ? GOLD : GOLD_DIM);
                    gg.drawString(main.font(), "§f" + cap.ownedFlames.get(i), rx + 3, iy + 2, 0xFFFFFF, false);
                    iy += 14;
                }
            }
        }

        // 底部：投入药材按钮
        int by = y + h - 22;
        gg.fill(x + 8, by, x + 120, by + 16, 0xCC_6A5020);
        gg.renderOutline(x + 8, by, 112, 16, GOLD);
        gg.drawString(main.font(), "§6§l投入药材", x + 20, by + 4, 0xFFFFFF, true);
    }

    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        int listW = (int) (w * 0.34);
        List<PillRecipe> list = PillRecipes.all();
        int listY = y + 20;
        // 点击丹方
        if (mx >= x + 8 && mx <= x + listW - 8 && my >= listY + 14) {
            int idx = (int) ((my - listY - 14) / 26);
            if (idx >= 0 && idx < list.size()) {
                selectedRecipe = idx;
                PillRecipe r = list.get(idx);
                Network.channel.sendToServer(new Network.AlchemyActionPacket(0, r.id, "", 0, "", ""));
                return true;
            }
        }
        // 点击投入药材
        int by = y + h - 22;
        if (mx >= x + 8 && mx <= x + 120 && my >= by && my <= by + 16) {
            PillRecipe sel = list.isEmpty() ? null : list.get(Math.min(selectedRecipe, list.size() - 1));
            if (sel != null && sel.ingredients.length > 0) {
                PillRecipe.Ingredient ing = sel.ingredients[0];
                Network.channel.sendToServer(new Network.AlchemyActionPacket(1, sel.id, ing.itemId, 30f, "", ""));
            }
            return true;
        }
        return false;
    }

    public boolean mouseScrolled(double mx, double my, double delta) { return false; }
}
