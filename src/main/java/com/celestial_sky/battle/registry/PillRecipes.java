package com.celestial_sky.battle.registry;

import java.util.ArrayList;
import java.util.List;

/**
 * 丹方注册表（2027-01-02 新增，纯数据）。
 * 一品止血丹 / 二品回血丹 / 四品紫心破障丹先做成可炼制闭环；
 * 更高品阶先占位注册（unlocked=false），显示"未解锁丹方"。
 */
public class PillRecipes {

    private static final List<PillRecipe> ALL = new ArrayList<>();
    public static final PillRecipe ZHIXUE_DAN;
    public static final PillRecipe HUIXUE_DAN;
    public static final PillRecipe ZIXIN_POZHANG;
    public static final PillRecipe HUIQI_SAN;
    public static final PillRecipe POZONG_DAN;

    static {
        // 一品止血丹：快速止血、外伤恢复（一品，凡境，一品初级即可）
        ZHIXUE_DAN = reg(new PillRecipe("zhixue_dan", "止血丹", 1, 1.0f, SoulRealm.FAN,
                AlchemistRank.YI_CHU, true,
                new PillRecipe.Ingredient("yaoyu", 1, 20f, 40f, 6f),
                new PillRecipe.Ingredient("yaoyu", 1, 45f, 70f, 5f)));

        // 二品回血丹：刺激造血、大量失血急救（二品，凡境，二品初级）
        HUIXUE_DAN = reg(new PillRecipe("huixue_dan", "回血丹", 2, 1.4f, SoulRealm.FAN,
                AlchemistRank.ER_CHU, true,
                new PillRecipe.Ingredient("yaoyu", 2, 25f, 45f, 6f),
                new PillRecipe.Ingredient("sect_token", 1, 50f, 75f, 5f),
                new PillRecipe.Ingredient("yaoyu", 1, 40f, 60f, 4f)));

        // 四品紫心破障丹：大斗师级别提升一星（四品，凡境，四品初级）
        ZIXIN_POZHANG = reg(new PillRecipe("zixin_pozhang", "紫心破障丹", 4, 2.2f, SoulRealm.FAN,
                AlchemistRank.SI_CHU, true,
                new PillRecipe.Ingredient("yaoyu", 3, 30f, 50f, 6f),
                new PillRecipe.Ingredient("sect_token", 1, 60f, 85f, 5f),
                new PillRecipe.Ingredient("yaoyu", 2, 45f, 70f, 4f),
                new PillRecipe.Ingredient("fire_crystal", 1, 70f, 95f, 4f)));

        // 占位：五品回气散（未解锁丹方）
        HUIQI_SAN = reg(new PillRecipe("huiqi_san", "回气散", 5, 2.6f, SoulRealm.FAN,
                AlchemistRank.WU_CHU, false,
                new PillRecipe.Ingredient("yaoyu", 3, 30f, 50f, 5f)));

        // 占位：七品破宗丹（未解锁丹方）
        POZONG_DAN = reg(new PillRecipe("pozong_dan", "破宗丹", 7, 3.2f, SoulRealm.FAN,
                AlchemistRank.QI_GAO, false,
                new PillRecipe.Ingredient("yaoyu", 4, 35f, 55f, 5f)));
    }

    private static PillRecipe reg(PillRecipe r) { ALL.add(r); return r; }

    public static List<PillRecipe> all() { return ALL; }

    public static PillRecipe byId(String id) {
        for (PillRecipe r : ALL) if (r.id.equals(id)) return r;
        return null;
    }

    /** 按丹药名找丹方（服务端校验用） */
    public static PillRecipe byName(String name) {
        for (PillRecipe r : ALL) if (r.name.equals(name)) return r;
        return null;
    }
}
