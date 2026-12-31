package com.celestial_sky.battle.registry;

/** 轮回罗盘的可选项（2026-12-31 扩充）：性别 / 出身 / 天赋 / 斗气属性，可无限次重选 */
public class IdentityData {
    public static final String[] GENDERS = { "男", "女" };

    /** 出身：按斗破原著扩了一大批 */
    public static final String[] ORIGINS = {
            "世家子弟", "宗门遗孤", "山野散修", "佣兵出身", "药商之家", "没落皇族",
            "古家子弟", "萧家子弟", "云岚宗弟子", "迦南学院学员", "米特尔拍卖行",
            "纳兰家", "加玛皇室", "星陨阁", "丹塔", "魂殿",
            "蛇人族", "黑角域散修", "魔兽山脉猎户", "天焚炼气塔守卫"
    };
    /** 出身附带：铜币（首次选定发放一次） */
    public static final int[] ORIGIN_COINS = {
            500, 300, 100, 200, 400, 800,
            900, 450, 600, 350, 700,
            550, 1000, 750, 650, 950,
            250, 150, 80, 220
    };
    public static final String[] ORIGIN_DESC = {
            "开局自带铜币与几瓶丹药", "身怀半部残卷，斗气略高", "一无所有，但无拘无束",
            "体魄强健，身体素质 +1", "带着一包药材与炼丹药方", "旧日余威，寿元 +20 年",
            "古族血脉，斗气上限 +15%", "萧家血脉，火属性斗技威力 +10%",
            "云岚宗出身，风属性斗气回复 +10%", "学院背景，修炼速度 +5%",
            "拍卖行门路，铜币更多、丹药易得", "纳兰家出身，斗气上限 +10%",
            "皇室供奉，铜币最多", "星陨阁出身，斗气回复 +10%",
            "丹塔弟子，成丹率更高", "魂殿出身，魂力攥取 +25%",
            "蛇人族血脉，毒/兽属性斗技更强", "黑角域出身，无拘无束、斗气上限 +5%",
            "猎户出身，身体素质 +1", "塔卫出身，斗气上限 +8%"
    };

    /** 天赋：在原有基础上扩充 */
    public static final String[] TALENTS = {
            "御兽奇才", "炼丹奇才", "阵道奇才", "器道奇才", "魂修天才", "斗气双修", "凡骨",
            "血脉觉醒", "异火亲和", "天生神力", "空间天赋", "冰灵体质", "木灵体质",
            "风灵体质", "雷灵体质", "火灵体质", "厚土之体", "金锐之体", "噬灵之体", "远古血脉"
    };
    public static final String[] TALENT_DESC = {
            "更容易收服灵兽，习得灵兽斗技更快", "成丹率更高，服用丹药效果更好", "布阵消耗更低",
            "锻造武器成功率更高", "击杀攥取魂魄的效率大幅提升", "同时修两种属性，斗气上限 +30%",
            "资质平平，但心志坚韧",
            "血脉之力觉醒，斗气上限 +20%", "异火亲和，火属性斗技伤害 +20%",
            "天生神力，身体素质 +2", "空间天赋，斗技冷却 -15%",
            "冰灵体质，冰/水属性伤害 +15%", "木灵体质，木属性伤害 +15%",
            "风灵体质，风属性伤害 +15%", "雷灵体质，雷属性伤害 +15%",
            "火灵体质，火属性伤害 +15%", "厚土之体，土属性伤害 +15%",
            "金锐之体，金属性伤害 +15%", "噬灵之体，击杀回复斗气",
            "远古血脉，全属性伤害 +10%"
    };

    /** 斗气属性（序列化与筛选用） */
    public static final Attr[] ATTRS = { Attr.FIRE, Attr.ICE, Attr.WATER, Attr.WIND, Attr.THUNDER, Attr.EARTH, Attr.WOOD, Attr.GOLD, Attr.BEAST, Attr.NONE };

    public static int originIndex(String name) {
        for (int i = 0; i < ORIGINS.length; i++) if (ORIGINS[i].equals(name)) return i;
        return 2;
    }
    public static int talentIndex(String name) {
        for (int i = 0; i < TALENTS.length; i++) if (TALENTS[i].equals(name)) return i;
        return TALENTS.length - 1;
    }
}
