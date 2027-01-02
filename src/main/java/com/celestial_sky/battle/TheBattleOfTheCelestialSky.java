package com.celestial_sky.battle;

import com.celestial_sky.battle.network.Network;
import com.celestial_sky.battle.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(TheBattleOfTheCelestialSky.MOD_ID)
public class TheBattleOfTheCelestialSky {
    public static final String MOD_ID = "the_battle_of_the_celestial_sky";
    public static final String MOD_NAME = "The Battle of the Celestial Sky";
    public static final Logger LOGGER = LogManager.getLogger(MOD_NAME);

    public TheBattleOfTheCelestialSky() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.addListener(this::commonSetup);
        ModItems.ITEMS.register(bus);
        ModItems.TABS.register(bus);
        com.celestial_sky.battle.registry.ModBlocks.BLOCKS.register(bus);
        com.celestial_sky.battle.registry.HerbBlocks.BLOCKS.register(bus);
        com.celestial_sky.battle.entity.ModEntityTypes.ENTITIES.register(bus);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(Network::register);
        LOGGER.info("{} loaded — 斗气涌动！", MOD_NAME);
    }

    public static ResourceLocation resource(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
