package com.celestial_sky.battle.entity;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 实体注册：蒲团座位 */
public class ModEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, TheBattleOfTheCelestialSky.MOD_ID);

    public static final RegistryObject<EntityType<SeatEntity>> SEAT = ENTITIES.register("seat", () ->
            EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC)
                    .sized(0.1f, 0.1f)
                    .clientTrackingRange(10)
                    .updateInterval(20)
                    .build(TheBattleOfTheCelestialSky.MOD_ID + ":seat"));

    /** 佛怒火莲：蓄力后沿准心飞出的异火莲花，命中生物/方块爆炸（2027-01-02 新增） */
    public static final RegistryObject<EntityType<FlameLotusProjectile>> FLAME_LOTUS =
            ENTITIES.register("flame_lotus", () -> EntityType.Builder.<FlameLotusProjectile>of(
                            FlameLotusProjectile::new, MobCategory.MISC)
                    .sized(0.9f, 0.9f)
                    .clientTrackingRange(64)
                    .updateInterval(1)
                    .build(TheBattleOfTheCelestialSky.MOD_ID + ":flame_lotus"));
}
