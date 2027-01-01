package com.celestial_sky.battle.registry;

/**
 * 斗气形态标志（2027-01-02 新增）：按原著修炼阶段解锁的能力标志。
 * 取值：NONE / VAPOR / LIQUID / CRYSTAL / SEA_URCHIN / WING_READY / WING_TRUE / VOID_CAPABLE。
 * 供技能与渲染读取——斗师及以上根据形态决定纱衣/铠甲/化翼等能力开关。
 */
public enum QiForm {
    NONE(0, "无形态"),
    /** 斗者：聚气成气旋，可内视，功法将无属性斗气转成属性斗气 */
    VAPOR(1, "气旋"),
    /** 斗师：气态化液态，可凝聚斗气纱衣 */
    LIQUID(2, "液态斗气"),
    /** 大斗师：液态化固态，斗晶，斗气可离体外放 / 斗气铠甲 */
    CRYSTAL(3, "斗晶"),
    /** 斗灵：斗晶形似海胆，可斗气凝物、短距离飞行 */
    SEA_URCHIN(4, "海胆晶"),
    /** 斗王：斗气与天地同属性能量共鸣，准斗王凝聚斗气化翼（仅能滞空） */
    WING_READY(5, "斗气化翼·准"),
    /** 真王：能真正滞空飞行 */
    WING_TRUE(6, "斗气化翼·真"),
    /** 斗皇及以上：大量调动外界同属性能量，高阶可不借外力短时停留虚空 */
    VOID_CAPABLE(7, "虚空停留");

    public final int level;
    public final String title;

    QiForm(int level, String title) { this.level = level; this.title = title; }

    /** 可内视（斗者起） */
    public boolean canInnerView() { return level >= VAPOR.level; }
    /** 斗气纱衣（斗师起） */
    public boolean hasQiVeil() { return level >= LIQUID.level; }
    /** 斗气铠甲 / 斗气外放（大斗师起） */
    public boolean hasQiArmor() { return level >= CRYSTAL.level; }
    /** 短距离飞行（斗灵起） */
    public boolean canShortFlight() { return level >= SEA_URCHIN.level; }
    /** 斗气化翼（斗王起） */
    public boolean hasQiWing() { return level >= WING_READY.level; }
    /** 真飞行（真王起） */
    public boolean canFly() { return level >= WING_TRUE.level; }
    /** 虚空停留（斗皇起） */
    public boolean canVoidStay() { return level >= VOID_CAPABLE.level; }

    /**
     * 按境界与小阶段取斗气形态（2027-01-02）：
     * 斗之气 NONE；斗者 VAPOR；斗师 LIQUID；大斗师 CRYSTAL；斗灵 SEA_URCHIN；
     * 斗王 1~3 星准王 WING_READY、4 星起真王 WING_TRUE；斗皇及以上 VOID_CAPABLE。
     */
    public static QiForm byRealm(Realm realm, int stage) {
        if (realm == null) return NONE;
        switch (realm) {
            case DOU_ZHI_QI: return NONE;
            case DOU_ZHE: return VAPOR;
            case DOU_SHI: return LIQUID;
            case DA_DOU_SHI: return CRYSTAL;
            case DOU_LING: return SEA_URCHIN;
            case DOU_WANG: return stage <= 3 ? WING_READY : WING_TRUE;
            default: return VOID_CAPABLE;
        }
    }
}
