package com.celestial_sky.battle.registry;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.items.CushionItem;
import com.celestial_sky.battle.items.IdentityCompassItem;
import com.celestial_sky.battle.items.PillItem;
import com.celestial_sky.battle.items.AttrWeaponItem;
import com.celestial_sky.battle.items.DifferentFireItem;
import com.celestial_sky.battle.items.SchoolChoiceItem;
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
/** 2026-12-31 心海海要求：物品栏左边加一个查看当前斗技的面板，不重叠、自适应 */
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

    /** 属性专属武器（2026-12-31 新增，憨憨老无情需求） */
    public static final java.util.LinkedHashMap<String, Attr> ATTR_WEAPONS = new java.util.LinkedHashMap<>();
    static {
        ATTR_WEAPONS.put("yan_fen_shi_lang_chi", Attr.FIRE);
        ATTR_WEAPONS.put("feng_ling_fen_xing_jian", Attr.WIND);
        ATTR_WEAPONS.put("hei_long_ba_shou", Attr.NONE);
        ATTR_WEAPONS.put("xuan_bing_long_jian", Attr.ICE);
        ATTR_WEAPONS.put("cang_lan_dao", Attr.WATER);
        ATTR_WEAPONS.put("lei_ting_zhan_ji", Attr.THUNDER);
        ATTR_WEAPONS.put("hou_tu_chui", Attr.EARTH);
        ATTR_WEAPONS.put("qing_mu_teng_qiang", Attr.WOOD);
        ATTR_WEAPONS.put("rui_jin_jian", Attr.GOLD);
        ATTR_WEAPONS.put("shou_hun_bang", Attr.BEAST);
    }

    /** 轮回罗盘 / 宗门令（2026-12-31 新增） */
    public static final RegistryObject<Item> YAN_FEN_SHI_LANG_CHI = ITEMS.register("yan_fen_shi_lang_chi",
            () -> new AttrWeaponItem(net.minecraft.world.item.Tiers.DIAMOND, 6, -2.2f, Attr.FIRE));
    public static final RegistryObject<Item> FENG_LING_FEN_XING_JIAN = ITEMS.register("feng_ling_fen_xing_jian",
            () -> new AttrWeaponItem(net.minecraft.world.item.Tiers.DIAMOND, 5, -1.8f, Attr.WIND));
    public static final RegistryObject<Item> HEI_LONG_BA_SHOU = ITEMS.register("hei_long_ba_shou",
            () -> new AttrWeaponItem(net.minecraft.world.item.Tiers.NETHERITE, 4, -1.4f, Attr.NONE));
    public static final RegistryObject<Item> XUAN_BING_LONG_JIAN = ITEMS.register("xuan_bing_long_jian",
            () -> new AttrWeaponItem(net.minecraft.world.item.Tiers.DIAMOND, 5, -2.0f, Attr.ICE));
    public static final RegistryObject<Item> CANG_LAN_DAO = ITEMS.register("cang_lan_dao",
            () -> new AttrWeaponItem(net.minecraft.world.item.Tiers.DIAMOND, 6, -2.4f, Attr.WATER));
    public static final RegistryObject<Item> LEI_TING_ZHAN_JI = ITEMS.register("lei_ting_zhan_ji",
            () -> new AttrWeaponItem(net.minecraft.world.item.Tiers.DIAMOND, 7, -2.6f, Attr.THUNDER));
    public static final RegistryObject<Item> HOU_TU_CHUI = ITEMS.register("hou_tu_chui",
            () -> new AttrWeaponItem(net.minecraft.world.item.Tiers.NETHERITE, 8, -3.2f, Attr.EARTH));
    public static final RegistryObject<Item> QING_MU_TENG_QIANG = ITEMS.register("qing_mu_teng_qiang",
            () -> new AttrWeaponItem(net.minecraft.world.item.Tiers.IRON, 5, -2.6f, Attr.WOOD));
    public static final RegistryObject<Item> RUI_JIN_JIAN = ITEMS.register("rui_jin_jian",
            () -> new AttrWeaponItem(net.minecraft.world.item.Tiers.NETHERITE, 6, -2.0f, Attr.GOLD));
    public static final RegistryObject<Item> SHOU_HUN_BANG = ITEMS.register("shou_hun_bang",
            () -> new AttrWeaponItem(net.minecraft.world.item.Tiers.DIAMOND, 5, -2.2f, Attr.BEAST));

    public static final RegistryObject<Item> IDENTITY_COMPASS = ITEMS.register("identity_compass", IdentityCompassItem::new);

    /** 流派玉简 */
    public static final RegistryObject<Item> SCHOOL_CHOICE = ITEMS.register("school_choice", SchoolChoiceItem::new);

    /** 异火核心（打开无尽火域传送门用，2026-12-31 新增） */
    public static final RegistryObject<Item> DIFFERENT_FIRE = ITEMS.register("different_fire",
            () -> new DifferentFireItem(new Item.Properties().stacksTo(16).fireResistant()));
    public static final RegistryObject<Item> SECT_TOKEN = ITEMS.register("sect_token", SectTokenItem::new);

    /** 火晶（炼丹/突破材料，2027-01-02 新增） */
    public static final RegistryObject<Item> FIRE_CRYSTAL = ITEMS.register("fire_crystal",
            () -> new Item(new Item.Properties().fireResistant()));

    /** 凝气丹（斗之气九段→斗者用，2027-01-02 新增） */
    public static final RegistryObject<Item> NING_QI_DAN = ITEMS.register("ning_qi_dan",
            () -> new PillItem(Attr.FIRE));

    /** 灵田（可放置方块物品，2027-01-02 新增） */
    public static final RegistryObject<Item> LING_TIAN = ITEMS.register("lingtian",
            () -> new net.minecraft.world.item.BlockItem(com.celestial_sky.battle.registry.ModBlocks.LING_TIAN.get(),
                    new Item.Properties()));

    /** 药鼎（可放置方块物品，2027-01-02 新增） */
    public static final RegistryObject<Item> MEDICINE_DING = ITEMS.register("medicine_ding",
            () -> new net.minecraft.world.item.BlockItem(com.celestial_sky.battle.registry.ModBlocks.MEDICINE_DING.get(),
                    new Item.Properties()));

    // ===== 2027-01-02：原著药材全部注册（HerbItem 循环注册，id/中文名来自 AlchemyMaterials）=====
    public static final java.util.Map<String, RegistryObject<Item>> HERBS = new java.util.LinkedHashMap<>();
    static {
        for (AlchemyMaterials.Material mat : AlchemyMaterials.all()) {
            HERBS.put(mat.id(), ITEMS.register(mat.id(), () -> new com.celestial_sky.battle.items.HerbItem(mat.cn(), mat.tip())));
        }
    }

    // ===== 2027-01-02：药草丛方块物品（HerbBlocks 循环注册，用于收获掉落与创造标签）=====
    public static final java.util.Map<String, RegistryObject<Item>> HERB_BLOCK_ITEMS = new java.util.LinkedHashMap<>();

    // ===== 2027-01-02：原著丹药全部注册（CraftedPillItem 循环注册，id/中文名来自 PillDefs）=====
    public static final java.util.Map<String, RegistryObject<Item>> DAN_YAOS = new java.util.LinkedHashMap<>();
    static {
        for (PillDefs.PillDef def : PillDefs.all()) {
            DAN_YAOS.put(def.id(), ITEMS.register(def.id(),
                    () -> new com.celestial_sky.battle.items.CraftedPillItem(def.id(), def.cn(), def.tier(),
                            def.desc(), new Item.Properties())));
        }
    }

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
                output.accept(YAN_FEN_SHI_LANG_CHI.get());
                output.accept(FENG_LING_FEN_XING_JIAN.get());
                output.accept(HEI_LONG_BA_SHOU.get());
                output.accept(XUAN_BING_LONG_JIAN.get());
                output.accept(CANG_LAN_DAO.get());
                output.accept(LEI_TING_ZHAN_JI.get());
                output.accept(HOU_TU_CHUI.get());
                output.accept(QING_MU_TENG_QIANG.get());
                output.accept(RUI_JIN_JIAN.get());
                output.accept(SHOU_HUN_BANG.get());
                output.accept(SCHOOL_CHOICE.get());
                output.accept(DIFFERENT_FIRE.get());
                output.accept(SCHOOL_CHOICE.get());
                output.accept(IDENTITY_COMPASS.get());
                output.accept(SECT_TOKEN.get());
                output.accept(FIRE_CRYSTAL.get());
                output.accept(NING_QI_DAN.get());
                for (RegistryObject<Item> ro : HERBS.values()) output.accept(ro.get());
                for (RegistryObject<Item> ro : DAN_YAOS.values()) output.accept(ro.get());
                output.accept(MEDICINE_DING.get());
            })
            .build());
}
