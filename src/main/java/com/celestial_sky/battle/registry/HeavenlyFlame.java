package com.celestial_sky.battle.registry;

import java.util.ArrayList;
import java.util.List;

/**
 * 异火数据表（2027-01-02 新增，纯数据，不依赖 Minecraft 运行环境）。
 * 原著异火榜共 23 种；这里先实现排名靠后的 6 种作为可获取内容，其余在异火榜 UI 显示"未现世"。
 * 每簇异火包含：名称、排名、颜色、火焰属性、炼药加成（稳定度/品质上限/速度）、战斗加成倾向。
 */
public class HeavenlyFlame {

    public static class FlameDef {
        public final String id;
        public final String name;
        public final int rank;          // 异火榜排名 1~23
        public final int color;         // ARGB 颜色
        public final String element;    // 火/水/风/雷/毒等倾向
        /** 炼药加成 */
        public final float stability;       // 火力稳定度 0~1
        public final int qualityBonus;      // 品质上限修正（层次 +N）
        public final float speed;           // 炼制速度系数
        /** 战斗加成：被动效果描述 */
        public final String battleEffect;
        /** 是否现世可获取 */
        public final boolean available;
        /** 获取途径 */
        public final String source;

        public FlameDef(String id, String name, int rank, int color, String element,
                        float stability, int qualityBonus, float speed, String battleEffect,
                        boolean available, String source) {
            this.id = id;
            this.name = name;
            this.rank = rank;
            this.color = color;
            this.element = element;
            this.stability = stability;
            this.qualityBonus = qualityBonus;
            this.speed = speed;
            this.battleEffect = battleEffect;
            this.available = available;
            this.source = source;
        }

        /** 融合难度：属性冲突越强，冲突值越高（引导时间越长） */
        public int conflictWith(FlameDef other) {
            if (other == null) return 0;
            if (this.element.equals(other.element)) return 1;
            return 3;
        }
    }

    private static final List<FlameDef> ALL = new ArrayList<>();
    public static final FlameDef QING_LIAN;
    public static final FlameDef YUN_LUO;
    public static final FlameDef QIAN_LING;
    public static final FlameDef HAI_XIN;
    public static final FlameDef XUAN_BING;
    public static final FlameDef JING_LIAN;

    static {
        // 排名 19 青莲地心火：生于地心熔岩，十年成灵百年成形千年成莲（可获取）
        QING_LIAN = reg(new FlameDef("qing_lian", "青莲地心火", 19, 0xFF5FE0D0, "火",
                0.95f, 3, 1.25f, "火属性伤害+15%，灼烧持续", true, "地心熔岩·莲台"));
        // 排名 20 云落心炎：透明无色（可获取）
        YUN_LUO = reg(new FlameDef("yun_luo", "云落心炎", 20, 0xFFE8F0FF, "火",
                0.90f, 2, 1.20f, "火属性伤害+12%，冷却-10%", true, "天焚炼气塔"));
        // 排名 21 潜灵火：雷属性（可获取）
        QIAN_LING = reg(new FlameDef("qian_ling", "潜灵火", 21, 0xFF9C6BFF, "雷",
                0.80f, 1, 1.15f, "雷属性伤害+10%，麻痹", true, "雷渊裂隙"));
        // 排名 22 海心炎：水属性（可获取）
        HAI_XIN = reg(new FlameDef("hai_xin", "海心炎", 22, 0xFF4A9BFF, "水",
                0.85f, 2, 1.10f, "水属性伤害+10%，回血", true, "深海海心"));
        // 排名 23 玄冰火：冰属性（可获取）
        XUAN_BING = reg(new FlameDef("xuan_bing", "玄冰火", 23, 0xFFB8E8FF, "冰",
                0.88f, 2, 1.05f, "冰属性伤害+10%，减速", true, "极北冰原"));
        // 排名 18 精莲火（高阶占位，未现世）
        JING_LIAN = reg(new FlameDef("jing_lian", "精莲火", 18, 0xFFFFB347, "火",
                0.92f, 3, 1.30f, "火属性伤害+18%", false, "未现世"));
    }

    private static FlameDef reg(FlameDef f) { ALL.add(f); return f; }

    public static List<FlameDef> all() { return ALL; }

    public static FlameDef byId(String id) {
        for (FlameDef f : ALL) if (f.id.equals(id)) return f;
        return null;
    }

    /** 已实现的可获取异火数量 */
    public static int availableCount() {
        int n = 0;
        for (FlameDef f : ALL) if (f.available) n++;
        return n;
    }
}
