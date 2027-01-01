package com.celestial_sky.battle.ui;

import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.registry.Attr;
import com.celestial_sky.battle.registry.IdentityData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;

/** 身份页面：轮回罗盘身份数据 + 属性面板（与命牌创建数据一致） */
public class IdentityPage {

    private final CultivationMainScreen main;
    private int x, y, w, h;

    private static final int GOLD = 0xFFFFD24A;
    private static final int GOLD_DIM = 0xFF8A6A3A;
    private static final int GLASS = 0xCC_0E1A30;
    private static final int GLASS_LIGHT = 0xAA_10203A;

    public IdentityPage(CultivationMainScreen main) { this.main = main; }

    public void layout(int x, int y, int w, int h) {
        this.x = x; this.y = y; this.w = w; this.h = h;
    }

    public void render(GuiGraphics gg, int mouseX, int mouseY) {
        var cap = ClientAbilityData.CAP;
        Player p = main.minecraft() == null ? null : main.minecraft().player;

        // 左：身份信息卡
        int leftW = (int) (w * 0.48);
        gg.fill(x, y, x + leftW, y + h, GLASS);
        gg.renderOutline(x, y, leftW, h, GOLD_DIM);
        gg.fill(x, y, x + leftW, y + 1, 0xAA_FFD24A);
        gg.drawString(main.font(), "§6§l☯ 角色身份", x + 8, y + 4, 0xFFFFFF, true);

        int dy = y + 20;
        if (!cap.identityChosen) {
            gg.drawString(main.font(), "§c尚未使用轮回罗盘确定身份", x + 12, dy + 10, 0xFFCCCCCC, false);
            gg.drawString(main.font(), "§7使用轮回罗盘右键可重选性别/出身/天赋/属性", x + 12, dy + 26, 0xFFAAAAAA, false);
        } else {
            dy = kv(gg, x + 12, dy, "姓名", p == null ? "-" : p.getName().getString());
            dy = kv(gg, x + 12, dy, "性别", cap.identityGender);
            dy = kv(gg, x + 12, dy, "出身", cap.identityOrigin);
            dy = kv(gg, x + 12, dy, "身份", cap.identityOrigin);
            dy = kv(gg, x + 12, dy, "所属势力", factionOf(cap.identityOrigin));
            dy = kv(gg, x + 12, dy, "当前天赋", cap.identityTalent);
            dy = kv(gg, x + 12, dy, "斗气属性", cap.cultivationAttr == null || cap.cultivationAttr == Attr.NONE ? "未定" : cap.cultivationAttr.title() + "系");
            dy = kv(gg, x + 12, dy, "特殊体质", specialBody(cap.identityTalent));
            dy = kv(gg, x + 12, dy, "角色称号", titleOf(cap));
            dy = kv(gg, x + 12, dy, "流派", cap.sectSchool == null ? "无" : cap.sectSchool);
            dy = kv(gg, x + 12, dy, "铜币", String.valueOf(cap.coins));
        }

        // 右：属性面板
        int rx = x + leftW + 8;
        int rw = w - leftW - 8;
        gg.fill(rx, y, rx + rw, y + h, GLASS);
        gg.renderOutline(rx, y, rw, h, GOLD_DIM);
        gg.drawString(main.font(), "§6§l❖ 属性", rx + 8, y + 4, 0xFFFFFF, true);

        int ay = y + 22;
        ay = stat(gg, rx + 12, ay, rw, "攻击", attackOf(cap), 0xFFFF6B4A);
        ay = stat(gg, rx + 12, ay, rw, "防御", defenseOf(cap), 0xFF4AA5E8);
        ay = stat(gg, rx + 12, ay, rw, "速度", speedOf(cap), 0xFF55C04A);
        ay = stat(gg, rx + 12, ay, rw, "精神力", spiritOf(cap), 0xFFB57BFF);
        ay += 6;
        ay = stat(gg, rx + 12, ay, rw, "斗气上限", cap.maxChi, 0xFF4AD8F0);
        ay = stat(gg, rx + 12, ay, rw, "体魄等级", cap.effectiveBodyStrength(), 0xFFFFD24A);
        ay = stat(gg, rx + 12, ay, rw, "魂力", cap.soulPower, 0xFF9AA6BE);
        ay = stat(gg, rx + 12, ay, rw, "寿元(年)", cap.lifespanYears, 0xFFFF9AD2);

        // 底部：境界 + 宗门贡献
        gg.drawString(main.font(), "§7当前境界 §f" + cap.realmName() + "    §7宗门贡献 §f" + cap.sectContribution,
                rx + 12, y + h - 16, 0xFFFFFF, false);
    }

    private String factionOf(String origin) {
        if (origin == null) return "无";
        if (origin.contains("宗") || origin.contains("阁") || origin.contains("塔") || origin.contains("殿") || origin.contains("学院")) return origin;
        if (origin.contains("家") || origin.contains("族") || origin.contains("皇室")) return origin;
        return origin;
    }

    private String specialBody(String talent) {
        if (talent == null) return "无";
        if (talent.contains("体质") || talent.contains("之体") || talent.contains("血脉")) return talent;
        return "凡体";
    }

    private String titleOf(com.celestial_sky.battle.ability.CelestialSkyAbilityCapability cap) {
        return cap.realmName() + " · " + (cap.identityOrigin == null ? "" : cap.identityOrigin);
    }

    // 属性值：由身份加成 + 境界推导（与命牌数据一致，动态计算）
    private float attackOf(com.celestial_sky.battle.ability.CelestialSkyAbilityCapability cap) {
        float base = 20f + cap.realm.tier * 15f + cap.realmStage * 1.5f;
        base *= 1f + (cap.skillLevel("fen_jue") - 1) * 0.05f;
        return base;
    }
    private float defenseOf(com.celestial_sky.battle.ability.CelestialSkyAbilityCapability cap) {
        return 15f + cap.realm.tier * 10f + cap.effectiveBodyStrength() * 3f;
    }
    private float speedOf(com.celestial_sky.battle.ability.CelestialSkyAbilityCapability cap) {
        float s = 10f + cap.realm.tier * 2f;
        if ("空间天赋".equals(cap.identityTalent)) s += 5f;
        return s;
    }
    private float spiritOf(com.celestial_sky.battle.ability.CelestialSkyAbilityCapability cap) {
        return 10f + cap.soulPower * 0.2f + cap.realm.tier * 2f;
    }

    private int kv(GuiGraphics gg, int x, int y, String k, String v) {
        gg.drawString(main.font(), "§6" + k, x, y, 0xFFFFFF, false);
        gg.drawString(main.font(), "§f" + v, x + 62, y, 0xFFFFFF, false);
        return y + 12;
    }

    private int stat(GuiGraphics gg, int x, int y, int w, String name, float value, int color) {
        gg.drawString(main.font(), "§f" + name, x, y, 0xFFFFFF, false);
        String v = String.format("%.0f", value);
        gg.drawString(main.font(), "§f" + v, x + w - 60, y, color, true);
        gg.fill(x, y + 10, x + w - 20, y + 13, 0xFF1A1A26);
        float frac = Math.min(1f, value / 200f);
        gg.fill(x, y + 10, x + (int) ((w - 20) * frac), y + 13, color);
        return y + 20;
    }

    public boolean mouseClicked(double mx, double my, int button) { return false; }
    public boolean mouseScrolled(double mx, double my, double delta) { return false; }
}
