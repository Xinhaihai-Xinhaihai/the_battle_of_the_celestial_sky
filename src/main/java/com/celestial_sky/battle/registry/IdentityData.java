package com.celestial_sky.battle.registry;

/** 身份罗盘的可选项（2026-12-31 新增）：性别 / 出身 / 天赋 / 斗气属性 */
public class IdentityData {
    public static final String[] GENDERS = { "男", "女" };

    public static final String[] ORIGINS = { "世家子弟", "宗门遗孤", "山野散修", "佣兵出身", "药商之家", "没落皇族" };
    /** 出身附带：铜币、状态描述 */
    public static final int[] ORIGIN_COINS = { 500, 300, 100, 200, 400, 800 };
    public static final String[] ORIGIN_DESC = {
            "开局自带铜币与几瓶丹药", "身怀半部残卷，斗气略高", "一无所有，但无拘无束",
            "体魄强健，身体素质 +1", "带着一包药材与炼丹药方", "旧日余威，寿元 +20 年"
    };

    public static final String[] TALENTS = { "御兽奇才", "炼丹奇才", "阵道奇才", "器道奇才", "魂修天才", "斗气双修", "凡骨" };
    public static final String[] TALENT_DESC = {
            "更容易收服灵兽，习得灵兽斗技更快", "成丹率更高，服用丹药效果更好", "布阵消耗更低",
            "锻造武器成功率更高", "击杀攥取魂魄的效率大幅提升", "同时修两种属性，斗气上限 +30%",
            "资质平平，但心志坚韧"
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
