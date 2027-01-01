package com.celestial_sky.battle.registry;

import java.util.ArrayList;
import java.util.List;

/**
 * 原著丹方总表（2027-01-02 重写，纯数据）。
 * 收录《斗破苍穹》原著与官方手游公布的丹药配方；原著仅提及、配方失传的丹药标为 unlocked=false。
 * 一品至帝品；每个配方材料均取自 AlchemyMaterials，品阶对应灵魂硬门槛（八品→灵境、九品→天境、帝品→帝境）。
 */
public class PillRecipes {

    private static final List<PillRecipe> ALL = new ArrayList<>();
    private static void reg(PillRecipe r) { ALL.add(r); }

    private static PillRecipe.Ingredient ing(String id, int n, float min, float max) {
        return new PillRecipe.Ingredient(id, n, min, max, 6f);
    }

    private static AlchemistRank rankFor(int tier) {
        switch (tier) {
            case 1: return AlchemistRank.YI_CHU;
            case 2: return AlchemistRank.ER_CHU;
            case 3: return AlchemistRank.SAN_CHU;
            case 4: return AlchemistRank.SI_CHU;
            case 5: return AlchemistRank.WU_CHU;
            case 6: return AlchemistRank.LIU_CHU;
            case 7: return AlchemistRank.QI_CHU;
            case 8: return AlchemistRank.BA_ZONG;
            case 9: return AlchemistRank.JIU_BAO;
            default: return AlchemistRank.DI_PIN;
        }
    }

    private static PillRecipe make(String id, float difficulty, IngredientLine... mats) {
        PillDefs.PillDef def = PillDefs.byId(id);
        PillRecipe.Ingredient[] arr = new PillRecipe.Ingredient[mats.length];
        for (int i = 0; i < mats.length; i++) arr[i] = ing(mats[i].id, mats[i].amount, mats[i].min, mats[i].max);
        return new PillRecipe(def.id(), def.cn(), def.tier(), difficulty,
                PillRecipe.requiredSoulForTier(def.tier()),
                rankFor(def.tier()), def.unlocked(), def.id(),
                def.effect(), def.magnitude(), def.desc(), arr);
    }

    /** 配方原料行：材料 id、数量、火力区间 */
    private record IngredientLine(String id, int amount, float min, float max) { }
    private static IngredientLine m(String id, int amount, float min, float max) {
        return new IngredientLine(id, amount, min, max);
    }

    static {
        // ===== 一品（凡境 / 一品炼药师）=====
        reg(make("huisheng_dan", 1.0f, m("qingling_cao", 1, 20, 40), m("mohe_1_wood", 1, 25, 50)));
        reg(make("huiqi_dan", 1.0f, m("youming_cao", 1, 20, 40), m("mohe_1_water", 1, 25, 50)));
        reg(make("xuli_dan", 1.1f, m("huomo_ye", 1, 25, 45), m("mohe_1_fire", 1, 30, 55)));
        reg(make("ningxue_dan", 1.0f, m("ningxue_cao", 1, 20, 40), m("huoqi_guo", 1, 20, 45), m("yingsu_hua", 1, 25, 50)));
        reg(make("zhixue_dan", 0.9f, m("ningxue_cao", 1, 15, 35), m("wangsheng_cao", 1, 20, 40)));
        reg(make("bingling_huhou_ye", 1.0f, m("bingling_ye", 1, 20, 45), m("sanhua_cao", 1, 20, 45), m("mohe_1_water", 1, 25, 50)));

        // ===== 二品=====
        reg(make("bingxin_dan", 1.4f, m("hanshuang_hualin", 1, 25, 45), m("mohe_2_water", 1, 30, 55)));
        reg(make("nixing_dan", 1.4f, m("liuguang_hua", 1, 25, 45), m("mohe_2_wind", 1, 30, 55)));
        reg(make("humai_dan", 1.5f, m("xiumo_guo", 1, 25, 45), m("mohe_2_earth", 1, 30, 55)));
        reg(make("zhuji_dan", 1.6f, m("hanshuang_hualin", 1, 25, 45), m("mohe_2_fire", 1, 30, 55), m("mohe_2_wood", 1, 30, 55)));
        reg(make("zhuji_lingye", 1.6f, m("ziye_lancao", 1, 25, 45), m("xigu_hua", 2, 25, 45), m("mohe_1_wood", 1, 30, 55)));
        reg(make("huixue_dan", 1.4f, m("huiling_chiguo", 1, 25, 45), m("mohe_2_fire", 1, 30, 55)));

        // ===== 三品=====
        reg(make("shenggu_dan", 1.7f, m("yuxing_gen", 1, 30, 50), m("mohe_3_wood", 1, 35, 60)));
        reg(make("juqi_dan", 1.7f, m("shimo_hua", 1, 30, 50), m("mohe_3_water", 1, 35, 60)));
        reg(make("huiyang_dan", 1.8f, m("yuxing_gen", 1, 30, 50), m("shimo_hua", 1, 30, 50), m("mohe_3_earth", 1, 35, 60)));
        reg(make("fengxing_dan", 1.8f, m("emo_jue", 1, 30, 50), m("mohe_3_fire", 1, 35, 60), m("mohe_3_wind", 1, 35, 60)));

        // ===== 四品=====
        reg(make("zixin_pozhang", 2.2f, m("cihun_ye", 1, 35, 55), m("mohe_4_fire", 1, 40, 65), m("mohe_4_wood", 1, 40, 65)));
        reg(make("lvling_zhuxue", 2.2f, m("diyaomo_gen", 1, 35, 55), m("tianqiong_shuzhi", 1, 35, 55), m("mohe_4_earth", 1, 40, 65)));
        reg(make("sanwen_qingling", 2.3f, m("diyaomo_gen", 1, 35, 55), m("cihun_ye", 1, 35, 55),
                m("qingyan_cao", 1, 35, 55), m("heitian_ma", 1, 35, 55), m("mohe_4_wind", 1, 40, 65)));
        reg(make("sanhun_lanling", 2.3f, m("tianqiong_shuzhi", 1, 35, 55), m("cihun_ye", 1, 35, 55), m("mohe_4_water", 1, 40, 65)));
        reg(make("juqi_san", 2.1f, m("moye_lian", 4, 30, 55), m("shexian_guo", 2, 30, 55),
                m("juling_cao", 1, 30, 55), m("mohe_2_water", 1, 35, 60)));

        // ===== 五品=====
        reg(make("xuelian_dan", 2.6f, m("xuelian_jing", 1, 40, 65), m("bingling_yancao", 1, 40, 65), m("mohe_4_water", 1, 45, 70)));
        reg(make("longli_dan", 2.6f, m("zixuan_cao", 1, 40, 65), m("mohe_5_water", 1, 45, 70)));

        // ===== 六品=====
        reg(make("poer_dan", 3.0f, m("shuangsheng_lingguo", 1, 45, 70), m("lvming_guojiang", 1, 45, 70), m("mohe_6_fire", 1, 50, 75)));
        reg(make("qingming_rongling", 3.0f, m("lvming_guojiang", 1, 45, 70), m("mohe_6_wind", 1, 50, 75), m("mohe_6_water", 1, 50, 75)));
        reg(make("diling_dan", 3.1f, m("dixin_huozhi", 1, 45, 70), m("longxu_binghuoguo", 1, 45, 70),
                m("qingmu_xianteng", 1, 45, 70), m("mohe_6_water", 1, 50, 75)));
        reg(make("fuling_zidan", 3.0f, m("lunhui_cao", 1, 45, 70), m("zixuan_cao", 1, 45, 70), m("mohe_5_earth", 1, 50, 75)));
        reg(make("qinghun_dan", 2.8f, m("qingti_cao", 1, 40, 65), m("binghuo_ronghun_guo", 1, 40, 65), m("shuiling_lianzi", 1, 40, 65)));

        // ===== 七品=====
        reg(make("tianhun_rongxue", 3.4f, m("longxue_zhi", 1, 50, 75), m("guling_guo", 1, 50, 75),
                m("xuantian_qingteng", 1, 50, 75), m("mohe_7_fire", 1, 55, 80)));
        reg(make("yinyang_xuanlong", 3.4f, m("zihun_hua", 1, 50, 75), m("mohe_7_wind", 1, 55, 80), m("mohe_7_water", 1, 55, 80)));
        reg(make("suxin_minghun", 3.5f, m("exie_moye", 1, 50, 75), m("zihun_hua", 1, 50, 75), m("mohe_7_fire", 1, 55, 80)));
        reg(make("huaxing_dan", 3.5f, m("manghun_moye", 1, 50, 75), m("mohe_7_fire", 1, 55, 80), m("mohe_7_wind", 1, 55, 80)));
        reg(make("yinyang_minghun", 3.6f, m("huanhun_yaoguo", 1, 50, 75), m("minghun_guilian", 1, 50, 75)));

        // ===== 八品=====
        reg(make("tianyun_dan", 3.8f, m("yaoluo_guo", 1, 55, 85), m("mohe_8_wind", 1, 60, 90), m("mohe_8_wood", 1, 60, 90)));
        reg(make("bapu_shixue", 3.9f, m("yuling_shuzhi", 1, 55, 85), m("mohe_8_fire", 1, 60, 90), m("mohe_8_earth", 1, 60, 90)));
        reg(make("fuling_qingdan", 3.9f, m("yaoluo_guo", 1, 55, 85), m("yuling_shuzhi", 1, 55, 85), m("mohe_8_water", 1, 60, 90)));
        reg(make("shenggu_rongxue", 4.0f, m("xuejing_yaoguo", 1, 55, 85), m("wannian_qingteng", 1, 55, 85), m("xuegu_shen", 1, 55, 85)));

        // ===== 九品=====
        reg(make("jiuyin_huangquan", 4.2f, m("huangquan_xuejing", 1, 65, 95), m("mohe_9_water", 1, 65, 95)));
        reg(make("jiupin_diwang", 4.3f, m("hongyan_yaohuo", 1, 65, 95), m("xiehun_yaoguo", 1, 65, 95),
                m("mohe_9_wind", 1, 65, 95), m("mohe_9_fire", 1, 65, 95)));

        // ===== 帝品=====
        reg(make("puti_shendan", 5.0f, m("hongyan_yaohuo", 1, 70, 98), m("xiehun_yaoguo", 1, 70, 98),
                m("huangquan_xuejing", 1, 70, 98), m("taiyi_xuan_ye", 1, 70, 98), m("jiuyou_huangquan_xue", 1, 70, 98)));
    }

    public static List<PillRecipe> all() { return ALL; }

    public static PillRecipe byId(String id) {
        for (PillRecipe r : ALL) if (r.id.equals(id)) return r;
        return null;
    }

    public static PillRecipe byName(String name) {
        for (PillRecipe r : ALL) if (r.name.equals(name)) return r;
        return null;
    }

    public static PillRecipe ZHIXUE_DAN = byId("zhixue_dan");
}
