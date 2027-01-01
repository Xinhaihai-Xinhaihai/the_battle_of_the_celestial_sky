package com.celestial_sky.battle.registry;

import java.util.ArrayList;
import java.util.List;

/**
 * 原著丹药总表（2027-01-02 新增，纯数据）。
 * 一品至帝品，按原著《斗破苍穹》品阶收录。
 * unlocked=false 表示原著仅提及、配方失传的丹药（不可炼制，tooltip 标注"丹方失传"）。
 */
public class PillDefs {

    /** 一枚丹药的定义：id、中文名、品阶、效果、数值、原著描述 */
    public record PillDef(String id, String cn, int tier, PillRecipe.EffectType effect,
                          float magnitude, String desc, boolean unlocked) { }

    private static final List<PillDef> ALL = new ArrayList<>();

    private static void add(String id, String cn, int tier, PillRecipe.EffectType e, float m, String desc, boolean u) {
        ALL.add(new PillDef(id, cn, tier, e, m, desc, u));
    }

    static {
        // ===== 一品 =====
        add("huisheng_dan", "回生丹", 1, PillRecipe.EffectType.HEAL, 8, "恢复伤势", true);
        add("huiqi_dan", "回气丹", 1, PillRecipe.EffectType.CHI, 10, "恢复斗气", true);
        add("xuli_dan", "蓄力丹", 1, PillRecipe.EffectType.ATTACK, 1.5f, "提升力量", true);
        add("ningxue_dan", "凝血丹", 1, PillRecipe.EffectType.HEAL, 6, "凝血生肌", true);
        add("zhixue_dan", "止血丹", 1, PillRecipe.EffectType.HEAL, 6, "快速止血、外伤恢复", true);
        add("huichun_dan", "回春丹", 1, PillRecipe.EffectType.HEAL, 8, "药帮炼制的疗伤丹药", false);
        add("fushang_dan", "复伤丹", 1, PillRecipe.EffectType.HEAL, 8, "恢复伤势", false);
        add("ninghuo_dan", "凝火丹", 1, PillRecipe.EffectType.CHI, 12, "服用后可助吸收火属性斗气", false);
        add("zengqi_san", "增气散", 2, PillRecipe.EffectType.BREAKTHROUGH, 1, "让九段斗之气短时间内具备斗者实力", false);
        add("yangqi_san", "养气散", 2, PillRecipe.EffectType.CHI, 10, "修补气脉", false);
        add("bingqing_dan", "冰清丹", 2, PillRecipe.EffectType.CURE, 0, "缓解火毒、保持清醒", false);
        add("bingling_huhou_ye", "冰灵护喉液", 1, PillRecipe.EffectType.CURE, 0, "缓解火毒灼喉", true);

        // ===== 二品 =====
        add("bingxin_dan", "冰心丹", 2, PillRecipe.EffectType.CURE, 0, "保持灵魂清醒", true);
        add("nixing_dan", "匿行丹", 2, PillRecipe.EffectType.SPEED, 1, "隐匿身形，加快移动", true);
        add("humai_dan", "护脉丹", 2, PillRecipe.EffectType.DEFENSE, 1, "保护脉络，提升防御", true);
        add("zhuji_dan", "筑基丹", 2, PillRecipe.EffectType.BREAKTHROUGH, 1, "帮助筑基突破", true);
        add("zhuji_lingye", "筑基灵液", 2, PillRecipe.EffectType.BREAKTHROUGH, 1, "助修炼者筑基成功", true);
        add("huixue_dan", "回血丹", 2, PillRecipe.EffectType.HEAL, 12, "刺激造血、大量失血急救", true);

        // ===== 三品 =====
        add("shenggu_dan", "生骨丹", 3, PillRecipe.EffectType.HEAL, 18, "强力疗伤、生肌续骨", true);
        add("juqi_dan", "聚气丹", 3, PillRecipe.EffectType.CHI, 20, "凝聚斗气", true);
        add("huiyang_dan", "回阳丹", 3, PillRecipe.EffectType.HEAL, 15, "回阳救逆", true);
        add("fengxing_dan", "风行丹", 3, PillRecipe.EffectType.SPEED, 2, "身法如风", true);

        // ===== 四品 =====
        add("zixin_pozhang", "紫心破障丹", 4, PillRecipe.EffectType.BREAKTHROUGH, 1, "大斗师级别提升一星", true);
        add("lvling_zhuxue", "绿灵筑血丹", 4, PillRecipe.EffectType.HEAL, 20, "筑血疗伤", true);
        add("sanwen_qingling", "三纹青灵丹", 4, PillRecipe.EffectType.BREAKTHROUGH, 1, "助大斗师突破一星", true);
        add("sanhun_lanling", "三魂蓝灵丹", 4, PillRecipe.EffectType.BREAKTHROUGH, 1, "助修炼者晋升", true);
        add("juqi_san", "聚气散", 4, PillRecipe.EffectType.BREAKTHROUGH, 1, "九段斗之气百分百突破斗者", true);
        add("shouli_dan", "兽力丹", 4, PillRecipe.EffectType.ATTACK, 2, "获得兽力加身", false);
        add("tianqi_dan", "天气丹", 4, PillRecipe.EffectType.CHI, 20, "大幅恢复斗气", false);

        // ===== 五品 =====
        add("xuelian_dan", "血莲丹", 5, PillRecipe.EffectType.SOUL, 20, "助收服异火、温养灵魂", true);
        add("longli_dan", "龙力丹", 5, PillRecipe.EffectType.ATTACK, 3, "力量暴涨", true);
        add("huiqi_san", "回气散", 5, PillRecipe.EffectType.CHI, 25, "大量恢复斗气", false);

        // ===== 六品 =====
        add("douling_dan", "斗灵丹", 6, PillRecipe.EffectType.BREAKTHROUGH, 1, "斗王级强者提升一星，抗药性极高", false);
        add("poer_dan", "破厄丹", 6, PillRecipe.EffectType.CURE, 0, "破除封印、驱散厄难", true);
        add("qingming_rongling", "青冥融灵丹", 6, PillRecipe.EffectType.SOUL, 25, "灵魂与肉体融合", true);
        add("diling_dan", "地灵丹", 6, PillRecipe.EffectType.CHI, 30, "汲取地脉之力恢复斗气", true);
        add("fuling_zidan", "复灵紫丹", 6, PillRecipe.EffectType.FULL, 0, "满血满斗气回复", true);
        add("fuhun_dan", "复魂丹", 6, PillRecipe.EffectType.HEAL, 40, "修复魂体伤势", false);
        add("huangji_dan", "皇极丹", 6, PillRecipe.EffectType.DEFENSE, 4, "皇极护体", false);
        add("hunyuan_sugu", "混元塑骨丹", 6, PillRecipe.EffectType.BREAKTHROUGH, 1, "重塑筋骨，助突破", false);
        add("qingming_shoudan", "青冥寿丹", 6, PillRecipe.EffectType.LIFE, 5, "延寿五年", false);
        add("shesui_tuigu", "蛇髓蜕骨丹", 6, PillRecipe.EffectType.BREAKTHROUGH, 1, "蜕骨换髓，助晋升", false);
        add("yanhua_dan", "妖化丹", 6, PillRecipe.EffectType.ATTACK, 4, "短暂妖化增强", false);
        add("qinghun_dan", "清魂丹", 6, PillRecipe.EffectType.SOUL, 20, "洗涤魂魄", true);
        add("pozong_dan", "破宗丹", 6, PillRecipe.EffectType.BREAKTHROUGH, 1, "助突破斗宗", false);

        // ===== 七品 =====
        add("tianhun_rongxue", "天魂融血丹", 7, PillRecipe.EffectType.HEAL, 45, "滋补魂体气血", true);
        add("yinyang_xuanlong", "阴阳玄龙丹", 7, PillRecipe.EffectType.FULL, 0, "阴阳调和，全面恢复", true);
        add("suxin_minghun", "素心命魂丹", 7, PillRecipe.EffectType.SOUL, 30, "温养命魂", true);
        add("huaxing_dan", "化形丹", 7, PillRecipe.EffectType.ATTACK, 4, "魔兽服用可化形为人", true);
        add("fanming_dan", "返命丹", 7, PillRecipe.EffectType.FULL, 0, "危急时刻返命回生", false);
        add("huopu_dan", "火菩丹", 7, PillRecipe.EffectType.HEAL, 50, "火菩疗伤", false);
        add("yinyang_minghun", "阴阳命魂丹", 7, PillRecipe.EffectType.LIFE, 10, "调和阴阳、延寿", true);
        add("xuanpu_zhuji", "玄菩筑基丹", 7, PillRecipe.EffectType.BREAKTHROUGH, 1, "玄菩筑基", false);
        add("shisheng_dan", "噬生丹", 7, PillRecipe.EffectType.ATTACK, 5, "燃烧潜力换取爆发", false);
        add("shunqi_dan", "瞬气丹", 7, PillRecipe.EffectType.CHI, 40, "瞬间恢复斗气", false);
        add("tianhun_xuegu", "天魂血骨丹", 7, PillRecipe.EffectType.BREAKTHROUGH, 1, "天魂血骨，助晋升", false);

        // ===== 八品 =====
        add("tianyun_dan", "天运丹", 8, PillRecipe.EffectType.SOUL, 30, "气运加身", true);
        add("bapu_shixue", "八菩噬血丹", 8, PillRecipe.EffectType.ATTACK, 5, "八菩噬血，攻击暴涨", true);
        add("fuling_qingdan", "茯苓青丹", 8, PillRecipe.EffectType.BREAKTHROUGH, 1, "助斗尊恢复实力", true);
        add("yishi_dan", "一始丹", 8, PillRecipe.EffectType.BODY, 1, "塑造体质，丹成伴五色丹雷", false);
        add("puti_dan", "菩提丹", 8, PillRecipe.EffectType.SOUL, 40, "增加晋升斗圣概率", false);
        add("yanmo_qingxuan", "炎魔清玄丹", 8, PillRecipe.EffectType.ATTACK, 6, "火属性功力暴涨", false);
        add("shenggu_rongxue", "生骨融血丹", 8, PillRecipe.EffectType.FULL, 0, "生骨融血，重塑肉身", true);
        add("leijie_dan", "雷劫丹", 9, PillRecipe.EffectType.BREAKTHROUGH, 1, "渡劫晋升", false);

        // ===== 九品 =====
        add("puti_dahuan", "菩提大还丹", 9, PillRecipe.EffectType.SOUL, 60, "增加晋升半圣概率", false);
        add("jiuyin_huangquan", "九阴黄泉丹", 9, PillRecipe.EffectType.SOUL, 50, "九阴之气温养灵魂", true);
        add("jiupin_diwang", "九品帝王丹", 9, PillRecipe.EffectType.SOUL, 60, "帝王之气加身", true);
        add("jiupin_xuandan", "九品玄丹", 9, PillRecipe.EffectType.SOUL, 80, "九品玄丹，丹中孕育灵魂", false);

        // ===== 帝品 =====
        add("puti_shendan", "菩提神丹", 10, PillRecipe.EffectType.SOUL, 100, "菩提神效，帝品神丹", true);
        add("dipin_chudan", "帝品雏丹", 10, PillRecipe.EffectType.BREAKTHROUGH, 1, "帝品雏形，助晋斗帝", false);
    }

    public static List<PillDef> all() { return ALL; }

    public static PillDef byId(String id) {
        for (PillDef d : ALL) if (d.id.equals(id)) return d;
        return null;
    }
}
