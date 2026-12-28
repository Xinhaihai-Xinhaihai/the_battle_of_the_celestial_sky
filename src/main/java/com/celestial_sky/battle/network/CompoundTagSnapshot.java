package com.celestial_sky.battle.network;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import net.minecraft.nbt.CompoundTag;

/** AbilityStatePacket 用的简单快照包装 */
public class CompoundTagSnapshot {
    public final CompoundTag tag;

    public CompoundTagSnapshot(CompoundTag tag) { this.tag = tag; }

    public static CompoundTagSnapshot of(CelestialSkyAbilityCapability cap) {
        return new CompoundTagSnapshot(cap.save());
    }
}
