package com.celestial_sky.battle.client;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.registry.Attr;
import com.celestial_sky.battle.registry.Skill;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/** 技能图标：把技能 key 映射到 textures/items 下那张 128x128 贴图 */
public class SkillIcons {
    private static final Map<String, ResourceLocation> ICON = new HashMap<>();

    private static void put(String key, String tex) {
        ICON.put(key, new ResourceLocation(TheBattleOfTheCelestialSky.MOD_ID, "textures/items/" + tex + ".png"));
    }

    static {
        // 火系
        put("fen_jue", "book_fire");
        put("lian_huo_fen", "book_fire");
        put("strange_fire", "book_fire");
        put("flame_lotus_fury", "skill_fire_palm");
        put("sui_shi_zhang", "skill_fire_palm");
        put("lie_zhua_ji", "skill_fire_palm");
        // 冰/水系
        put("mystic_ice_dragon_soar", "book_ice_dragon");
        put("li_chen_jue", "book_ice_dragon");
        put("rou_shui_jue", "book_ice_dragon");
        put("shui_man_tuo_luo", "book_ice_dragon");
        // 风系
        put("yu_feng_jue", "skill_wind_blade_pixel");
        put("wu_ding_jue", "skill_wind_blade_pixel");
        put("feng_xiang_bu", "skill_wind_blade_pixel");
        put("qing_mu_jue", "skill_wind_blade_pixel");
        // 土系
        put("hou_tu_jue", "skill_earth_shield");
        put("tie_shan_quan", "skill_earth_shield");
        put("xie_li_shui_jing", "skill_earth_shield");
        put("shi_shan_lie", "skill_earth_shield");
        put("eight_extremes_crash", "skill_earth_shield");
        put("golden_adamant_slash", "skill_earth_shield");
    }

    /** 按技能取图标，没配到就按属性回退 */
    public static ResourceLocation of(Skill s) {
        if (s == null) return null;
        ResourceLocation r = ICON.get(s.key);
        if (r != null) return r;
        switch (s.attr) {
            case FIRE: return ICON.get("fen_jue");
            case ICE: return ICON.get("mystic_ice_dragon_soar");
            case WATER: return ICON.get("shui_man_tuo_luo");
            case WIND: return ICON.get("feng_xiang_bu");
            case EARTH: case GOLD: case THUNDER: return ICON.get("hou_tu_jue");
            default: return ICON.get("yu_feng_jue");
        }
    }

    public static Attr attrOf(Skill s) { return s == null ? Attr.NONE : s.attr; }

    /** 把 128x128 的技能图按 size 大小画到 (x,y)，内部用 pose 缩放 */
    public static void draw(net.minecraft.client.gui.GuiGraphics gg, Skill s, int x, int y, int size) {
        ResourceLocation rl = of(s);
        if (rl == null) return;
        float sc = size / 128f;
        gg.pose().pushPose();
        gg.pose().translate(x, y, 0);
        gg.pose().scale(sc, sc, 1f);
        gg.blit(rl, 0, 0, 0, 0, 128, 128, 128, 128);
        gg.pose().popPose();
    }
}
