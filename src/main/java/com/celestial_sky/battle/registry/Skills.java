package com.celestial_sky.battle.registry;

import java.util.ArrayList;
import java.util.List;

/** 技能库：后端静态数据，供 UI、卷轴与 HUD 使用 */
public class Skills {
    public static final List<Skill> ALL = new ArrayList<>();

    /** 少量斗气 / 中等斗气（数值随品阶再乘 costMultiplier） */
    public static final int COST_SMALL = 8;
    public static final int COST_MEDIUM = 15;

    static {
        // ===== 首批 15 个功法/斗技（2026-12-25 憨憨老无情设定） =====
        // --- 被动功法（8） ---
        ALL.add(new Skill("fen_jue", Attr.FIRE, Rank.HUANG_LOW, Skill.Kind.PASSIVE, 0.0, 0, 1.0,
                "焚决", "黄阶低级·火。火属性斗技基础伤害小幅提升，斗气转化效率偏低；独有特性，可吞噬火焰持续进化，无法与其他功法共存，吞噬失败易反噬。"));
        ALL.add(new Skill("lian_huo_fen", Attr.FIRE, Rank.HUANG_HIGH, Skill.Kind.PASSIVE, 0.0, 0, 1.2,
                "炼火焚", "黄阶高级·火。稳定提升火属性斗气恢复速度，小幅提升火属性斗技伤害，萧家老牌火功法。"));
        ALL.add(new Skill("li_chen_jue", Attr.NONE, Rank.HUANG_LOW, Skill.Kind.PASSIVE, 0.0, 0, 1.0,
                "离尘诀", "黄阶低级·无。小幅提升斗气回复速度，修炼时灵气获取效率增加，通用新手功法。"));
        ALL.add(new Skill("wu_ding_jue", Attr.NONE, Rank.HUANG_MID, Skill.Kind.PASSIVE, 0.0, 0, 1.1,
                "无定诀", "黄阶中级·无。提升斗气上限，圆满后灵气获取效率进一步提高，均衡型通用功法。"));
        ALL.add(new Skill("yu_feng_jue", Attr.WIND, Rank.HUANG_MID, Skill.Kind.PASSIVE, 0.0, 0, 1.1,
                "御风诀", "黄阶中级·风。风属性斗技冷却小幅降低，自身移动速度微量提升，云岚宗入门基础功法。"));
        ALL.add(new Skill("hou_tu_jue", Attr.EARTH, Rank.HUANG_LOW, Skill.Kind.PASSIVE, 0.0, 0, 1.0,
                "厚土诀", "黄阶低级·土。提升自身防御，受到的所有伤害小幅降低。"));
        ALL.add(new Skill("rou_shui_jue", Attr.WATER, Rank.HUANG_LOW, Skill.Kind.PASSIVE, 0.0, 0, 1.0,
                "柔水诀", "黄阶低级·水。释放斗技的斗气消耗降低，续航更强。"));
        ALL.add(new Skill("qing_mu_jue", Attr.WOOD, Rank.HUANG_LOW, Skill.Kind.PASSIVE, 0.0, 0, 1.0,
                "青木诀", "黄阶低级·木。缓慢恢复自身伤势，持续回血，提升长时间缠斗能力。"));

        // --- 主动斗技（7） ---
        ALL.add(new Skill("sui_shi_zhang", Attr.EARTH, Rank.HUANG_LOW, 4.0, COST_SMALL, 1.0,
                "碎石掌", "斗气凝于掌心打出近战冲击，对单体造成土属性伤害，劲力可击碎石块。"));
        ALL.add(new Skill("tie_shan_quan", Attr.EARTH, Rank.HUANG_LOW, 5.0, COST_SMALL, 1.2,
                "铁山拳", "向前近身冲撞，命中造成伤害并短暂击退，释放期间获得小额减伤。"));
        ALL.add(new Skill("feng_xiang_bu", Attr.WIND, Rank.HUANG_HIGH, 8.0, COST_SMALL, 0.0,
                "风翔步", "风缠周身，短时间提升移动速度并小幅增加闪避概率，适合追击与脱身。"));
        ALL.add(new Skill("lie_zhua_ji", Attr.BEAST, Rank.HUANG_LOW, 4.0, COST_SMALL, 1.0,
                "裂爪击", "斗气凝爪撕击目标，造成伤害并附带轻微撕裂，短时间持续掉血。"));
        ALL.add(new Skill("xie_li_shui_jing", Attr.WATER, Rank.HUANG_LOW, 7.0, COST_SMALL, 0.0,
                "卸力水镜", "凝聚一层薄水护盾，抵消少量伤害，护盾持续短暂时间。"));
        ALL.add(new Skill("shui_man_tuo_luo", Attr.WATER, Rank.HUANG_MID, 9.0, COST_MEDIUM, 1.5,
                "水曼陀罗", "水流缠绕单体敌人，造成水属性伤害并降低目标移动速度。"));
        ALL.add(new Skill("shi_shan_lie", Attr.EARTH, Rank.HUANG_MID, 10.0, COST_MEDIUM, 2.0,
                "狮山裂", "蓄力后向前打出震荡劲，对前方小范围敌人造成土属性重击伤害。", 1.5));

        // ===== 早期预留的高阶斗技 =====
        ALL.add(new Skill("flame_lotus_fury", Attr.FIRE, Rank.TIAN_HIGH, 4.0, 18, 7.5,
                "佛怒火莲", "一朵被极度愤怒灼烧的淡蓝莲花。按住蓄力最长 10 秒：3 秒达到 100% 伤害，满蓄 300%。松手后沿准心推出/抛出，命中爆炸。", 10.0));
        ALL.add(new Skill("eight_extremes_crash", Attr.THUNDER, Rank.HUANG_HIGH, 9.0, 42, 3.2,
                "八极崩", "雷霆向八个方向扩散冲击，强力震波。", 2.0));
        ALL.add(new Skill("mystic_ice_dragon_soar", Attr.ICE, Rank.XU_HIGH, 6.5, 30, 2.3,
                "玄冰龙翔", "玄冰龙腾空而起，拖出霜息风暴。"));
        ALL.add(new Skill("strange_fire", Attr.FIRE, Rank.DI_MID, 5.5, 22, 1.6,
                "异火", "游离于常规之外的异火，伤害难以预测。"));
        ALL.add(new Skill("golden_adamant_slash", Attr.GOLD, Rank.TIAN_LOW, 3.5, 16, 1.1,
                "金刚斩", "一剑凌虚的金刚裁肢。"));
        // 原著向 100 个扩展斗技
        ExtraSkills.registerAll(ALL);
        ExtraSkills2.registerAll(ALL);
    }

    /** 按 key / 显示名 / UUID 查技能 */
    public static Skill get(String id) {
        if (id == null) return null;
        for (Skill s : ALL) if (s.key.equalsIgnoreCase(id) || s.displayName.equals(id) || s.id.toString().equals(id)) return s;
        for (Skill s : ALL) if (s.displayName.equalsIgnoreCase(id)) return s;
        return null;
    }

    public static List<Skill> byAttr(Attr attr) {
        List<Skill> out = new ArrayList<>();
        for (Skill s : ALL) if (s.attr == attr) out.add(s);
        return out;
    }

    public static List<Skill> byRank(Rank rank) {
        List<Skill> out = new ArrayList<>();
        for (Skill s : ALL) if (s.rank == rank) out.add(s);
        return out;
    }

    public static List<Skill> passiveSkills() {
        List<Skill> out = new ArrayList<>();
        for (Skill s : ALL) if (s.isPassive()) out.add(s);
        return out;
    }

    public static List<Skill> activeSkills() {
        List<Skill> out = new ArrayList<>();
        for (Skill s : ALL) if (!s.isPassive()) out.add(s);
        return out;
    }
}
