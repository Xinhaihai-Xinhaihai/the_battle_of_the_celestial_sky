package com.celestial_sky.battle.registry;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.items.SkillScrollItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/** 物品注册：每个功法/斗技一张卷轴 + 一个创造模式物品栏 */
public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TheBattleOfTheCelestialSky.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TheBattleOfTheCelestialSky.MOD_ID);

    /** 所有卷轴物品，顺序与 Skills.ALL 一致 */
    public static final List<RegistryObject<Item>> SCROLLS = new ArrayList<>();

    static {
        for (Skill s : Skills.ALL) {
            SCROLLS.add(ITEMS.register("scroll_" + s.key, () -> new SkillScrollItem(s.key)));
        }
    }

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.literal("斗破苍穹 · 天穹之战"))
            .icon(() -> new ItemStack(SCROLLS.get(0).get()))
            .displayItems((params, output) -> {
                for (RegistryObject<Item> ro : SCROLLS) output.accept(ro.get());
            })
            .build());
}
