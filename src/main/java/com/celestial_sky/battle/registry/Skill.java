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
    /** 蓄力秒数：> 0 表示需要按住蓄力后释放（0 = 瞬发） */
    public final double chargeSeconds;

    public Skill(String key, Attr attr, Rank rank, double cooldownSeconds, int chiCost, double power, String displayName, String description) {
        this(key, attr, rank, Kind.ACTIVE, cooldownSeconds, chiCost, power, displayName, description, 0.0);
    }

    public Skill(String key, Attr attr, Rank rank, double cooldownSeconds, int chiCost, double power, String displayName, String description, double chargeSeconds) {
        this(key, attr, rank, Kind.ACTIVE, cooldownSeconds, chiCost, power, displayName, description, chargeSeconds);
    }

    public Skill(String key, Attr attr, Rank rank, Kind kind, double cooldownSeconds, int chiCost, double power, String displayName, String description) {
        this(key, attr, rank, kind, cooldownSeconds, chiCost, power, displayName, description, 0.0);
    }

    public Skill(String key, Attr attr, Rank rank, Kind kind, double cooldownSeconds, int chiCost, double power, String displayName, String description, double chargeSeconds) {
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
        this.chargeSeconds = Math.max(0.0, chargeSeconds);
    }

    public boolean isPassive() { return kind == Kind.PASSIVE; }

    /** 是否需要蓄力释放 */
    public boolean isCharging() { return chargeSeconds > 0; }

    @Override
    public String toString() {
        return displayName + " [" + attr.title() + " · " + rank.title() + "]";
    }
}
