package com.celestial_sky.battle.registry;

import java.util.ArrayList;
import java.util.List;

/**
 * 原著炼丹药材总表（2027-01-02 新增，纯数据）。
 * 来源：《斗破苍穹》原著 / 官方手游公布的炼药材料与丹方。
 * 魔核：一阶~九阶，每阶分火/水/木/土/风五种属性。
 */
public class AlchemyMaterials {

    /** 一味药材：id（注册名）、中文名、说明 */
    public record Material(String id, String cn, String tip) { }

    private static final List<Material> ALL = new ArrayList<>();

    private static void add(String id, String cn, String tip) { ALL.add(new Material(id, cn, tip)); }

    static {
        // ===== 一品常用 =====
        add("qingling_cao", "青灵草", "一品药材，回生丹主药");
        add("youming_cao", "幽冥草", "一品药材，性偏阴寒");
        add("huomo_ye", "火魔叶", "一品药材，火性草叶");
        add("wangsheng_cao", "往生草", "一品药材，凝血丹辅药");
        add("ningxue_cao", "凝血草", "一品药材，凝血散主药");
        add("huoqi_guo", "活气果", "一品药材，活气行血");
        add("yingsu_hua", "罂粟花", "一品药材，凝血散辅药");
        add("huanglian_jing", "黄莲精", "低价药材，偶含血莲精");
        add("xuelian_jing", "血莲精", "稀有药材，血莲丹主药，可助收服异火");
        add("huiling_chiguo", "回灵赤果", "一品药材，回气丹主药");
        add("qingyan_cao", "青焰草", "三纹青灵丹辅药");
        add("bingling_ye", "冰灵叶", "冰灵护喉液主药");
        add("bingling_yancao", "冰灵焰草", "血莲丹主药之一");
        add("sanhua_cao", "三花草", "冰灵护喉液辅药");

        // ===== 二品常用 =====
        add("hanshuang_hualin", "寒霜花霖", "二品药材，寒霜花露");
        add("liuguang_hua", "流光花", "二品药材，匿行丹主药");
        add("xiumo_guo", "修魔果", "二品药材，护脉丹主药");
        add("ziye_lancao", "紫叶兰草", "二品药材，筑基灵液主药");
        add("xigu_hua", "洗骨花", "二品药材，筑基灵液辅药");
        add("shexian_guo", "蛇涎果", "二品药材");
        add("juling_cao", "聚灵草", "二品药材，聚气凝灵");
        add("moye_lian", "墨叶莲", "二品药材，聚气散主药");

        // ===== 三品常用 =====
        add("yuxing_gen", "玉杏根", "三品药材，生骨丹主药");
        add("shimo_hua", "噬魔花", "三品药材，聚气丹主药");
        add("emo_jue", "恶魔蕨", "三品药材，风行丹主药");

        // ===== 四品常用 =====
        add("cihun_ye", "刺魂叶", "四品药材，紫心破障丹主药");
        add("diyaomo_gen", "地妖魔根", "四品药材，三纹青灵丹主药");
        add("tianqiong_shuzhi", "天琼树枝", "四品药材，三魂蓝灵丹主药");

        // ===== 五品常用 =====
        add("lunhui_cao", "轮回草", "五品药材，血莲丹主药");
        add("zixuan_cao", "紫轩草", "五品药材，龙力丹主药");
        add("manghun_moye", "蟒魂魔叶", "五品药材，化形丹主药");

        // ===== 六品常用 =====
        add("shuangsheng_lingguo", "双生灵果", "六品药材，地灵丹主药");
        add("lvming_guojiang", "绿冥果浆", "六品药材，青冥融灵丹主药");

        // ===== 七品常用 =====
        add("exie_moye", "厄血魔叶", "七品药材，天魂融血丹主药");
        add("zihun_hua", "紫魂花", "七品药材，阴阳玄龙丹主药");
        add("longxue_zhi", "龙血芝", "七品药材，天魂融血丹主药之一");
        add("guling_guo", "骨灵果", "七品药材，生骨融血丹辅药");
        add("xuantian_qingteng", "玄天青藤", "七品药材，天魂融血丹主药之一");
        add("xuejing_yaoguo", "血精妖果", "七品药材，生骨融血丹主药");
        add("wannian_qingteng", "万年青灵藤", "七品药材，生骨融血丹主药");
        add("xuegu_shen", "雪骨参", "七品药材，生骨融血丹主药");
        add("heitian_ma", "黑天麻", "三纹青灵丹辅药");

        // ===== 八品常用 =====
        add("yaoluo_guo", "妖罗果", "八品药材，天运丹主药");
        add("yuling_shuzhi", "育灵树枝", "八品药材，八菩噬血丹主药");

        // ===== 九品常用 =====
        add("hongyan_yaohuo", "红炎妖火", "九品药材，九品帝王丹主药");
        add("xiehun_yaoguo", "邪魂妖果", "九品药材，九品帝王丹主药");
        add("huangquan_jing", "黄泉荆", "九品药材，九幽黄泉丹主药");
        add("huangquan_xuejing", "黄泉血晶", "九品药材，九阴黄泉丹主药");

        //
        add("taiyi_xuan_ye", "太一玄叶", "帝品药材");
        add("jiuyou_huangquan_xue", "九幽黄泉血", "帝品药材");

        // ===== 其他原著出现过的药材 =====
        add("sanye_qingzhi", "三叶青芝", "青芝火灵膏主药");
        add("huolian_guo", "火莲果", "青芝火灵膏辅药");
        add("qianling_cao", "千灵草", "青芝火灵膏辅药");
        add("sulong_xian", "速龙涎", "速灵风丹主药");
        add("yeling_ye", "夜灵叶", "速灵风丹辅药");
        add("qingti_cao", "清体草", "清魂丹主药");
        add("binghuo_ronghun_guo", "冰火融魂果", "清魂丹辅药");
        add("shuiling_lianzi", "水灵莲子", "清魂丹辅药");
        add("huanhun_yaoguo", "还魂妖果", "阴阳命魂丹主药");
        add("minghun_guilian", "命魂鬼脸花", "阴阳命魂丹辅药");
        add("yinshen_hua", "阴神花", "复紫灵丹主药");
        add("huoyang_lingye", "火阳灵叶", "复紫灵丹辅药");
        add("dixin_huozhi", "地心火芝", "地灵丹主药");
        add("longxu_binghuoguo", "龙须冰火果", "地灵丹辅药");
        add("qingmu_xianteng", "青木仙藤", "地灵丹辅药");

        // ===== 魔核：一阶~九阶 × 五属性 =====
        String[] elems = {"fire", "water", "wood", "earth", "wind"};
        String[] elemCn = {"火", "水", "木", "土", "风"};
        String[] numCn = {"一", "二", "三", "四", "五", "六", "七", "八", "九"};
        for (int t = 1; t <= 9; t++) {
            for (int e = 0; e < elems.length; e++) {
                add("mohe_" + t + "_" + elems[e], numCn[t - 1] + "阶" + elemCn[e] + "魔核",
                        numCn[t - 1] + "阶魔兽魔核（" + elemCn[e] + "属性）");
            }
        }
    }

    public static List<Material> all() { return ALL; }

    public static Material byId(String id) {
        for (Material m : ALL) if (m.id.equals(id)) return m;
        return null;
    }
}
