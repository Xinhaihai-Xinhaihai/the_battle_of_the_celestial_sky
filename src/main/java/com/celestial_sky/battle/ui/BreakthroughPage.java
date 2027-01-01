package com.celestial_sky.battle.ui;

import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.network.Network;
import com.celestial_sky.battle.registry.Attr;
import com.celestial_sky.battle.registry.ModItems;
import com.celestial_sky.battle.registry.Realm;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;

/** 突破页面：当前/下一境界 + 斗气对比 + 材料 + 中央晋升图案 + 突破按钮 */
public class BreakthroughPage {

    private final CultivationMainScreen main;
    private int x, y, w, h;

    private static final int GOLD = 0xFFFFD24A;
    private static final int GOLD_DIM = 0xFF8A6A3A;
    private static final int GLASS = 0xCC_0E1A30;

    public BreakthroughPage(CultivationMainScreen main) { this.main = main; }

    public void layout(int x, int y, int w, int h) {
        this.x = x; this.y = y; this.w = w; this.h = h;
    }

    private int countPills(Player p, Attr attr) {
        if (!ClientAbilityData.CAP.identityChosen || attr == Attr.NONE) return 0;
        var ro = com.celestial_sky.battle.registry.ModItems.NING_QI_DAN;
        if (ro == null) return 0;
        int n = 0;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(ro.get())) n += inv.getItem(i).getCount();
        return n;
    }

    public void render(GuiGraphics gg, int mouseX, int mouseY) {
        var cap = ClientAbilityData.CAP;
        Player p = main.minecraft() == null ? null : main.minecraft().player;

        gg.fill(x, y, x + w, y + h, GLASS);
        gg.renderOutline(x, y, w, h, GOLD_DIM);
        gg.fill(x, y, x + w, y + 1, 0xAA_FFD24A);
        gg.drawString(main.font(), "§6§l☸ 境界突破", x + 8, y + 4, 0xFFFFFF, true);

        // 中央境界晋升图案
        int cx = x + w / 2;
        int cy = y + (int) (h * 0.42);
        int r = Math.min(w, h) / 5;
        gg.fill(cx - r, cy - r, cx + r, cy + r, 0xCC_1A2450);
        gg.renderOutline(cx - r, cy - r, r * 2, r * 2, GOLD);
        gg.renderOutline(cx - r + 2, cy - r + 2, r * 2 - 4, r * 2 - 4, 0x88_FFE9A0);
        gg.drawString(main.font(), "§e" + cap.realmName(), cx - main.font().width(cap.realmName()) / 2, cy - 8, 0xFFFFFF, true);

        // 左：当前境界（2027-01-02 原著化：斗之气九段 + 斗者以上九星）
        String cur = cap.realmName();
        String next;
        if (cap.realmStage < cap.realm.stageCap()) next = cap.realm.stageName(cap.realmStage + 1);
        else if (cap.realm.hasNext()) next = cap.realm.next().stageName(1);
        else next = "已达斗帝";
        gg.drawString(main.font(), "§7斗气形态 §b" + cap.qiForm().title, x + 16, y + 76, 0xFFFFFF, false);

        int lx = x + 16, ly = y + 30;
        gg.drawString(main.font(), "§7当前境界", lx, ly, 0xFFAAAAAA, false);
        gg.drawString(main.font(), "§f§l" + cur, lx, ly + 12, 0xFFFFFF, true);
        gg.drawString(main.font(), "§7下一境界", lx, ly + 30, 0xFFAAAAAA, false);
        gg.drawString(main.font(), "§e§l" + next, lx, ly + 42, 0xFFFFFF, true);

        // 右：斗气与材料
        int rx = x + w - (int) (w * 0.42);
        int ry = y + 30;
        float frac = cap.chi / Math.max(1, cap.maxChi);
        gg.drawString(main.font(), String.format("§b斗气 %.0f / %.0f", cap.chi, cap.maxChi), rx, ry, 0xFFFFFF, false);
        int bw = (int) (w * 0.34);
        gg.fill(rx, ry + 12, rx + bw, ry + 20, 0xFF1A1A26);
        gg.fill(rx, ry + 12, rx + (int) (bw * frac), ry + 20, frac >= 1f ? GOLD : 0xFF4AD8F0);
        gg.renderOutline(rx, ry + 12, bw, 8, 0xFF2A6A7A);
        ry += 30;

        // 材料需求（2027-01-02 原著化）：
        //  斗之气九段 → 斗者：凝气丹（气旋凝聚）；大境界突破：同属性元丹；其余小阶段无需材料
        boolean needCondense = cap.realm == Realm.DOU_ZHI_QI && cap.realmStage >= cap.realm.stageCap();
        boolean major = cap.realmStage >= cap.realm.stageCap() && cap.realm.hasNext();
        boolean materialOk = true;
        if (needCondense) {
            int have = p == null ? 0 : countPills(p, Attr.FIRE);
            materialOk = have >= 1;
            gg.drawString(main.font(), (materialOk ? "§a✔ " : "§c✘ ") + "凝气丹 " + have + "/1", rx, ry, 0xFFFFFF, false);
        } else if (major && cap.identityChosen && cap.cultivationAttr != Attr.NONE) {
            int have = p == null ? 0 : countPills(p, cap.cultivationAttr);
            materialOk = have >= 1;
            gg.drawString(main.font(), (materialOk ? "§a✔ " : "§c✘ ") + cap.cultivationAttr.title() + "元丹 " + have + "/1", rx, ry, 0xFFFFFF, false);
        } else {
            gg.drawString(main.font(), "§a✔ 无需材料", rx, ry, 0xFFFFFF, false);
        }
        ry += 14;

        boolean fullChi = cap.chi >= cap.maxChi;
        boolean canBreak = fullChi && materialOk && (cap.realm.hasNext() || cap.realmStage < cap.realm.stageCap());
        gg.drawString(main.font(), (fullChi ? "§a✔ " : "§c✘ ") + "斗气已满", rx, ry, 0xFFFFFF, false);
        ry += 10;
        gg.drawString(main.font(), (materialOk ? "§a✔ " : "§c✘ ") + "材料齐全", rx, ry, 0xFFFFFF, false);
        ry += 10;
        gg.drawString(main.font(), canBreak ? "§a✔ 条件满足，可突破" : "§c✘ 条件未满足", rx, ry, 0xFFFFFF, false);

        // 突破按钮（条件满足金色发光）
        int btnW = Math.max(100, (int) (w * 0.20)), btnH = 24;
        int bx = cx - btnW / 2, by = y + h - btnH - 12;
        if (canBreak) {
            gg.fill(bx - 2, by - 2, bx + btnW + 2, by + btnH + 2, 0x44_FFD24A);
        }
        gg.fill(bx, by, bx + btnW, by + btnH, canBreak ? 0xCC_8A6A2A : 0xCC_20242E);
        gg.renderOutline(bx, by, btnW, btnH, canBreak ? GOLD : 0xFF3A3A48);
        if (canBreak) gg.renderOutline(bx + 1, by + 1, btnW - 2, btnH - 2, 0x88_FFE9A0);
        gg.drawString(main.font(), canBreak ? "§6§l⚡ 境界突破" : "§7境界突破",
                bx + btnW / 2 - main.font().width(canBreak ? "⚡ 境界突破" : "境界突破") / 2, by + 8, 0xFFFFFF, true);
    }

    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        int cx = x + w / 2;
        int btnW = Math.max(100, (int) (w * 0.20)), btnH = 24;
        int bx = cx - btnW / 2, by = y + h - btnH - 12;
        if (mx >= bx && mx <= bx + btnW && my >= by && my <= by + btnH) {
            Network.channel.sendToServer(new Network.BreakthroughPacket());
            return true;
        }
        return false;
    }

    public boolean mouseScrolled(double mx, double my, double delta) {
        return false;
    }
}
