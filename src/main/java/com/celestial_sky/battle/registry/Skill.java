package com.celestial_sky.battle.registry;

import java.util.UUID;

/** 技能/功法定义：ID / 属性 / 品阶 / 主动或被动 / 冷却 / 斗气消耗 / 效果键 */
public class Skill {

    /** 功法类型：PASSIVE=功法（被动常驻），ACTIVE=斗技（主动释放） */
    public enum Kind { PASSIVE, ACTIVE }

    public final UUID id;
    public final String key;
    public final Attr attr;
    public final Rank rank;
    public final Kind kind;
    public final double cooldownSeconds;
    public final int chiCost;
    public final double power;
    public final String displayName;
    public final String description;

    public Skill(String key, Attr attr, Rank rank, double cooldownSeconds, int chiCost, double power, String displayName, String description) {
        this(key, attr, rank, Kind.ACTIVE, cooldownSeconds, chiCost, power, displayName, description);
    }

    public Skill(String key, Attr attr, Rank rank, Kind kind, double cooldownSeconds, int chiCost, double power, String displayName, String description) {
        this.key = key;
        this.id = UUID.nameUUIDFromBytes(key.getBytes());
        this.attr = attr;
        this.rank = rank;
        this.kind = kind;
        this.cooldownSeconds = cooldownSeconds;
        this.chiCost = chiCost;
        this.power = power;
        this.displayName = displayName;
        this.description = description;
    }

    public boolean isPassive() { return kind == Kind.PASSIVE; }

    @Override
    public String toString() {
        return displayName + " [" + attr.title() + " · " + rank.title() + "]";
    }
}
