package com.celestial_sky.battle.client;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import net.minecraft.nbt.CompoundTag;

/** 客户端本地缓存的技能状态（服务端 AbilityStatePacket 同步过来） */
public class ClientAbilityData {
    public static final CelestialSkyAbilityCapability CAP = new CelestialSkyAbilityCapability();
    /** 当前选中的斗技槽（V 切换的就是这个） */
    public static int selectedSlot = 0;

    public static void apply(CompoundTag tag) {
        if (tag == null) return;
        CAP.load(tag);
    }
}
