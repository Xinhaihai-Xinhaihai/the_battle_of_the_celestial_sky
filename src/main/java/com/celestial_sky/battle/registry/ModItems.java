package com.celestial_sky.battle.registry;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.items.CushionItem;
import com.celestial_sky.battle.items.IdentityCompassItem;
import com.celestial_sky.battle.items.PillItem;
import com.celestial_sky.battle.items.SectTokenItem;
import com.celestial_sky.battle.items.SkillScrollItem;
import com.celestial_sky.battle.items.YaoyuItem;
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

    /** 蒲团 / 药浴（2026-12-30 新增） */
    public static final RegistryObject<Item> CUSHION = ITEMS.register("cushion", CushionItem::new);
    public static final RegistryObject<Item> YAOYU = ITEMS.register("yaoyu", YaoyuItem::new);

    /** 十系属性元丹（修行路线突破用，2026-12-31 新增） */
    public static final java.util.Map<Attr, RegistryObject<Item>> PILLS = new java.util.EnumMap<>(Attr.class);
    static {
        for (Attr a : Attr.values()) {
            PILLS.put(a, ITEMS.register("pill_" + a.name().toLowerCase(), () -> new PillItem(a)));
        }
    }

    /** 身份罗盘 / 宗门令（2026-12-31 新增） */
    public static final RegistryObject<Item> IDENTITY_COMPASS = ITEMS.register("identity_compass", IdentityCompassItem::new);
    public static final RegistryObject<Item> SECT_TOKEN = ITEMS.register("sect_token", SectTokenItem::new);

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
                output.accept(CUSHION.get());
                output.accept(YAOYU.get());
                for (RegistryObject<Item> ro : PILLS.values()) output.accept(ro.get());
                output.accept(IDENTITY_COMPASS.get());
                output.accept(SECT_TOKEN.get());
            })
            .build());
}
