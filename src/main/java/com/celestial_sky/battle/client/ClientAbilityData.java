package com.celestial_sky.battle.client;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import net.minecraft.nbt.CompoundTag;

/** 客户端本地缓存的技能状态（服务端 AbilityStatePacket 同步过来） */
public class ClientAbilityData {
    public static final CelestialSkyAbilityCapability CAP = new CelestialSkyAbilityCapability();
    /** 当前选中的斗技槽（V 切换的就是这个） */
    public static int selectedSlot = 0;
    /** 蓄力中已累积的 tick（客户端本地） */
    public static int chargingTicks = 0;
    /** 蓄力已释放（等待松开） */
    public static boolean chargeReleased = false;

    public static void apply(CompoundTag tag) {
        if (tag == null) return;
        CAP.load(tag);
    }

    /** 收到服务端广播的斗技特效包 */
    public static void onVfx(com.celestial_sky.battle.network.Network.VfxPacket msg) {
        ClientSkillVfx.spawn(msg.skillKey, msg.x, msg.y, msg.z, msg.charge);
    }
}
