package com.celestial_sky.battle.registry;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.blocks.HerbBlock;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 药草丛方块注册（2027-01-02 新增）。
 * 65 种药材（含 45 种魔核的"魔兽魔核"不单独生成，由药草丛收获时按品阶/属性概率掉落）。
 * 每个药材一个 herb_<id> 方块：世界生成 + 灵田种植 + 骨粉催熟 + 随机刻生长。
 */
public class HerbBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, TheBattleOfTheCelestialSky.MOD_ID);

    public static final Map<String, RegistryObject<Block>> HERB_BLOCKS = new LinkedHashMap<>();
    /** 药材物品 → 对应丛方块，用于灵田右键种植 */
    private static final Map<net.minecraft.world.item.Item, RegistryObject<Block>> PLANTABLES = new HashMap<>();
    /** 药材物品注册项 → 丛方块注册项（注册期间不可调用 RegistryObject.get()，运行时再解析） */
    private static final Map<RegistryObject<net.minecraft.world.item.Item>, RegistryObject<Block>> PLANTABLE_REFS = new LinkedHashMap<>();

    /** 种植结果 */
    public record Plantable(RegistryObject<Block> block) { }

    /** 药材 → 五行属性（决定生成群系与魔核掉落属性） */
    private static final Map<String, String> ELEMENT = new HashMap<>();
    /** 药材 → 品阶（1~10） */
    private static final Map<String, Integer> TIER = new HashMap<>();

    private static void tag(String id, String elem, int tier) {
        ELEMENT.put(id, elem);
        TIER.put(id, tier);
    }

    static {
        // 木系：林间灵草
        tag("qingling_cao", "wood", 1); tag("ningxue_cao", "wood", 1); tag("huoqi_guo", "wood", 1);
        tag("yingsu_hua", "wood", 1); tag("huanglian_jing", "wood", 1); tag("qingyan_cao", "wood", 1);
        tag("ziye_lancao", "wood", 2); tag("xigu_hua", "wood", 2); tag("juling_cao", "wood", 2);
        tag("lunhui_cao", "wood", 5); tag("zixuan_cao", "wood", 5); tag("qingti_cao", "wood", 6);
        tag("qingmu_xianteng", "wood", 6); tag("wannian_qingteng", "wood", 8);
        tag("shuangsheng_lingguo", "wood", 6); tag("taiyi_xuan_ye", "wood", 10);
        // 火系：燥热之地
        tag("huomo_ye", "fire", 1); tag("huiling_chiguo", "fire", 1); tag("dixin_huozhi", "fire", 6);
        tag("longxu_binghuoguo", "fire", 6); tag("bingling_yancao", "fire", 5); tag("xuelian_jing", "fire", 5);
        tag("hongyan_yaohuo", "fire", 9); tag("jiuyou_huangquan_xue", "fire", 10);
        // 水系：湿寒之地
        tag("youming_cao", "water", 1); tag("bingling_ye", "water", 1); tag("sanhua_cao", "water", 1);
        tag("hanshuang_hualin", "water", 2); tag("shexian_guo", "water", 2); tag("moye_lian", "water", 2);
        tag("shuiling_lianzi", "water", 6); tag("binghuo_ronghun_guo", "water", 6); tag("xuegu_shen", "water", 8);
        tag("huangquan_xuejing", "water", 9);
        // 土系：沃土林壤
        tag("wangsheng_cao", "earth", 1); tag("xiumo_guo", "earth", 2); tag("diyaomo_gen", "earth", 4);
        tag("tianqiong_shuzhi", "earth", 4); tag("lvming_guojiang", "earth", 6); tag("guling_guo", "earth", 7);
        tag("yuling_shuzhi", "earth", 8); tag("yaoluo_guo", "earth", 8);
        // 风系：山野高坡
        tag("liuguang_hua", "wind", 2); tag("yuxing_gen", "wind", 3); tag("shimo_hua", "wind", 3);
        tag("emo_jue", "wind", 3); tag("cihun_ye", "wind", 4); tag("heitian_ma", "wind", 4);
        tag("manghun_moye", "wind", 7); tag("exie_moye", "wind", 7); tag("zihun_hua", "wind", 7);
        tag("longxue_zhi", "wind", 7); tag("xuantian_qingteng", "wind", 7); tag("huanhun_yaoguo", "wind", 7);
        tag("minghun_guilian", "wind", 7); tag("xuejing_yaoguo", "wind", 8); tag("huangquan_jing", "wind", 9);
        tag("xiehun_yaoguo", "wind", 9);
    }

    static {
        // 先触发 ModItems.HERBS 初始化
        ModItems.HERBS.size();
        for (AlchemyMaterials.Material mat : AlchemyMaterials.all()) {
            String id = mat.id();
            String elem = ELEMENT.getOrDefault(id, "wood");
            int tier = TIER.getOrDefault(id, 1);
            RegistryObject<Block> ro = BLOCKS.register("herb_" + id, () -> new HerbBlock(id, elem, tier,
                    BlockBehaviour.Properties.copy(Blocks.GRASS).randomTicks().instabreak().noCollission()
                            .offsetType(BlockBehaviour.OffsetType.XZ)));
            HERB_BLOCKS.put(id, ro);
            var itemRo = ModItems.HERBS.get(id);
            if (itemRo != null) PLANTABLE_REFS.put(itemRo, ro);
        }
    }

    /** 手持物是否为可种植的药材，是则返回对应丛方块 */
    public static Plantable findPlantable(ItemStack stack) {
        if (stack.isEmpty()) return null;
        RegistryObject<Block> ro = PLANTABLES.get(stack.getItem());
        if (ro == null) {
            // RegistryObject 只在注册完成后可用，首次查询时构建映射
            for (var entry : PLANTABLE_REFS.entrySet()) {
                PLANTABLES.put(entry.getKey().get(), entry.getValue());
            }
            ro = PLANTABLES.get(stack.getItem());
        }
        return ro == null ? null : new Plantable(ro);
    }

    public static String elementOf(String herbId) { return ELEMENT.getOrDefault(herbId, "wood"); }

    public static int tierOf(String herbId) { return TIER.getOrDefault(herbId, 1); }
}
