package com.celestial_sky.battle.registry;

/**
 * 火种类型（2027-01-02 新增）：斗气火焰（保底）、兽火、异火（高阶稀有）。
 * 不同火种影响火力稳定性、炼制速度、成丹品质上限。
 */
public enum FireSource {
    QI_FLAME("斗气火焰", 0, 0.55f, 1.0f, 0, true),
    BEAST_FIRE("兽火", 1, 0.70f, 1.1f, 1, false),
    HEAVENLY_FLAME("异火", 2, 0.90f, 1.25f, 2, false);

    public final String title;
    public final int level;
    /** 火力稳定度（0~1，越高火候越稳） */
    public final float stability;
    /** 炼制速度系数 */
    public final float speed;
    /** 品质上限加成（层次 +N） */
    public final int qualityBonus;
    /** 是否保底可用（不依赖异火） */
    public final boolean guaranteed;

    FireSource(String title, int level, float stability, float speed, int qualityBonus, boolean guaranteed) {
        this.title = title;
        this.level = level;
        this.stability = stability;
        this.speed = speed;
        this.qualityBonus = qualityBonus;
        this.guaranteed = guaranteed;
    }
}
