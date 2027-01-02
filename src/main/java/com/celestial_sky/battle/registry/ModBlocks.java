package com.celestial_sky.battle.registry;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.blocks.CushionBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 方块注册：蒲团 */
public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, TheBattleOfTheCelestialSky.MOD_ID);

    /** 药鼎（2027-01-02 新增） */
    public static final RegistryObject<Block> MEDICINE_DING = BLOCKS.register("medicine_ding",
            () -> new com.celestial_sky.battle.blocks.MedicineDingBlock(
                    BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.STONE)
                            .strength(3.0f).sound(net.minecraft.world.level.block.SoundType.METAL)));

    /** 灵田（2027-01-02 新增）：可种植药草的方块，无视环境条件 */
    public static final RegistryObject<Block> LING_TIAN = BLOCKS.register("lingtian", () ->
            new com.celestial_sky.battle.blocks.LingTianBlock(BlockBehaviour.Properties.copy(
                    net.minecraft.world.level.block.Blocks.FARMLAND)));

    public static final RegistryObject<Block> CUSHION = BLOCKS.register("cushion", () ->
            new CushionBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOL)
                    .strength(0.4f)
                    .sound(SoundType.WOOL)
                    .noOcclusion()));
}
