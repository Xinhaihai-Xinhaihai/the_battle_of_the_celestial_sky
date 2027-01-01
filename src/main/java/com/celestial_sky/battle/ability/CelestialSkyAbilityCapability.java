package com.celestial_sky.battle.ability;

import com.celestial_sky.battle.registry.Attr;
import com.celestial_sky.battle.registry.Realm;
import com.celestial_sky.battle.registry.Skill;
import com.celestial_sky.battle.registry.Skills;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 玩家技能能力数据：已学功法/斗技、4 个斗技槽、当前修炼功法、斗气与冷却。
 * 内部统一用技能的 key（如 "sui_shi_zhang"）做标识，方便存 NBT 与网络同步。
 */
public class CelestialSkyAbilityCapability {

    /** 斗技装配槽：56 个，只能装主动斗技（2026-12-31 心海海指定） */
    public static final int SLOTS = 56;
    /** 功法最多能学 10 门，不分主副、不分系（2026-12-31 心海海指定） */
    public static final int MAX_PASSIVE = 10;

    /** 已学的技能 key */
    public List<String> learned = new ArrayList<>();
    /** 斗技槽：每个槽存一个技能 key，null 表示空 */
    public String[] equipped = new String[SLOTS];
    /** 已学功法（最多 MAX_PASSIVE 门，全部同时生效，不分主副） */
    public List<String> learnedPassives = new ArrayList<>();
    /** 兼容旧字段：等于第一门已学功法，不再参与计算 */
    public String activePassive = null;
    /** 修炼境界（2027-01-02 按原著重构）：斗之气一~九段，斗者以上一~九星 */
    public Realm realm = Realm.DOU_ZHI_QI;
    /** 小阶段：斗之气 1~9 段（duanLevel），斗者及以上 1~9 星（starLevel） */
    public int realmStage = 1;

    public float chi = 100f;
    public float maxChi = 100f;

    // ===== 2027-01-02 新增：炼药 / 异火 / 灵魂（独立子 Tag）=====
    /** 炼药师等级 */
    public com.celestial_sky.battle.registry.AlchemistRank alchemistRank = com.celestial_sky.battle.registry.AlchemistRank.NONE;
    /** 灵魂境界：凡/灵/天/帝 */
    public com.celestial_sky.battle.registry.SoulRealm soulRealm = com.celestial_sky.battle.registry.SoulRealm.FAN;
    /** 灵魂境界细分：初/中/高/大圆满 0~3 */
    public int soulSubStage = 0;
    /** 灵魂淬炼进度（0~100，满 100 且为凡境可破灵境） */
    public float soulProgress = 0f;
    /** 当前激活的火种类型 */
    public com.celestial_sky.battle.registry.FireSource activeFireSource = com.celestial_sky.battle.registry.FireSource.QI_FLAME;
    /** 已收服的异火 id 列表 */
    public List<String> ownedFlames = new ArrayList<>();
    /** 当前激活的异火 id（为空则用斗气火焰） */
    public String activeFlameId = "";
    /** 已解锁丹方 id 列表 */
    public List<String> unlockedRecipes = new ArrayList<>();
    /** 各丹药服用冷却（毫秒时间戳） */
    public Map<String, Long> pillCooldownUntil = new HashMap<>();
    /** 服用次数（用于抗药性递减） */
    public Map<String, Integer> pillUseCount = new HashMap<>();

    /** 技能等级（功法/斗技通用，1~10 级，2027-01-02 新增） */
    public Map<String, Integer> skillLevels = new HashMap<>();

    /** 取技能等级，默认 1 级 */
    public int skillLevel(String key) {
        return skillLevels.getOrDefault(key, 1);
    }

    /** 技能升级消耗斗气（每级递增） */
    public int upgradeCost(String key) {
        return (key != null && Skills.get(key) != null && Skills.get(key).isPassive() ? 30 : 40) * skillLevel(key);
    }

    // ===== 体修 / 寿元 / 打坐（2026-12-30 新增） =====
    /** 是否正坐在蒲团上 */
    public boolean sitting = false;
    /** 是否已入定（需先坐在蒲团上） */
    public boolean meditating = false;
    public int sitX, sitY, sitZ;
    /** 身体素质 1~10，八极崩需 3 级 */
    public float bodyStrength = 1f;
    /** 身体素质修炼进度（满 bodyStrength*5 升 1 级） */
    public int bodyExp = 0;
    /** 寿元（年），自然缓慢消耗，入定消耗 5 倍 */
    public float lifespanYears = 100f;
    /** 药浴剩余 tick（期间修炼速度 ×10） */
    public int yaoyuTicks = 0;
    /** 寿元耗尽后的伤害计时 */
    public int lifespanDamageTimer = 0;

    /** 寿元上限：100 年 + 大境界 ×50 + 身体素质 ×10 */
    public float maxLifespanYears() {
        return 100f + realm.tier * 50f + effectiveBodyStrength() * 10f;
    }

    /** 实际体魄 = 修炼体魄 + 轮回罗盘身份加成（天生神力 +2 等，动态计算） */
    public float effectiveBodyStrength() {
        return Math.min(10f, bodyStrength + identityBodyBonus());
    }

    /** 当前修炼速度倍率：打坐 ×3、入定 ×2、药浴 ×10 */
    public float cultivationMultiplier() {
        float m = 1f;
        if (sitting) m *= 3f;
        if (meditating) m *= 2f;
        if (yaoyuTicks > 0) m *= 10f;
        m *= identityCultivationMultiplier();
        return m;
    }

    /** 八极崩等体术类斗技的身体素质要求，不满足返回提示文本，满足返回 null */
    public String bodyRequirementMissing(Skill skill) {
        if (skill != null && "eight_extremes_crash".equals(skill.key) && effectiveBodyStrength() < 3f) {
            return "八极崩需要身体素质达到 3 级（当前 " + (int) effectiveBodyStrength() + " 级）";
        }
        return null;
    }

    /** 药浴提升身体素质：进度满则 +1 级（上限 10） */
    public boolean addBodyExp(int amount) {
        if (bodyStrength >= 10f) return false;
        bodyExp += amount;
        boolean up = false;
        while (bodyStrength < 10f && bodyExp >= bodyStrength * 5f) {
            bodyExp -= (int) (bodyStrength * 5f);
            bodyStrength += 1f;
            up = true;
        }
        if (bodyStrength >= 10f) bodyExp = 0;
        return up;
    }
    // ===== 身份 / 修行路线 / 魂修（2026-12-31 新增） =====
    /** 是否已用轮回罗盘确定身份 */
    public boolean identityChosen = false;
    public String identityGender = "男";
    public String identityOrigin = "散修";
    public String identityTalent = "凡骨";
    /** 斗气属性（修行路线主属性） */
    public Attr cultivationAttr = Attr.NONE;
    /** 铜币 */
    public int coins = 0;
    /** 宗门贡献 */
    public int sectContribution = 0;
    /** 流派：器道/阵道/丹道/御兽/炼魂/无 */
    public String sectSchool = "无";
    /** 魂力（魂修，击杀他人/灵兽攥取魂魄累积） */
    public float soulPower = 0f;
    /** 斗气回复累积值（每 20 tick 结算一次） */
    public transient float chiRegenAccum = 0f;
    /** 派遣历练的冷却计时 tick */
    public int sectMissionCooldown = 0;

    /** 数据结构版本号：老存档读取时按此迁移 */
    public static final int DATA_VERSION = 2;

    private void migrate(int from) {
        if (from >= DATA_VERSION) return;
        // 1 -> 2：8 槽扩到 56 槽，其余字段兼容
        // 2 -> 3（2027-01-02）：境界改为原著化 斗之气九段 + 斗者以上九星，旧 10 段上限收拢到 9
        realmStage = Math.max(1, Math.min(realm.stageCap(), realmStage));
    }

    /** 冷却结束的世界时间（tick），key -> tick */
    public Map<String, Long> cooldownUntil = new HashMap<>();

    // ===== 境界 =====

    /** 当前境界全称，如 斗之气 三段 / 斗者 一星 */
    public String realmName() {
        return realm.stageName(realmStage);
    }

    /** 境界进度（小阶段 / 10） */
    public float realmProgress() {
        return realmStage / (float) realm.stageCap();
    }

    /** 修炼提升一小阶段；满 10 段自动晋升下一大境界，返回是否晋升成功 */
    public boolean advanceStage() {
        if (realmStage < realm.stageCap()) {
            realmStage++;
            return true;
        }
        if (!realm.hasNext()) return false;
        realm = realm.next();
        realmStage = 1;
        return true;
    }

    // ===== 2027-01-02 新增：炼药 / 异火 / 灵魂 业务方法 =====
    /** 已解锁丹方 */
    public boolean hasRecipe(String id) {
        return unlockedRecipes.contains(id);
    }

    public void unlockRecipe(String id) {
        if (!unlockedRecipes.contains(id)) unlockedRecipes.add(id);
    }

    /** 是否炼药师（有职业等级） */
    public boolean isAlchemist() {
        return alchemistRank != com.celestial_sky.battle.registry.AlchemistRank.NONE;
    }

    /** 是否有焚诀（焚诀 = 可进化特殊功法，可容纳多异火） */
    public boolean hasFenJue() {
        return learnedPassives.contains("fen_jue");
    }

    /** 是否拥有某异火 */
    public boolean hasFlame(String flameId) {
        return ownedFlames.contains(flameId);
    }

    /** 当前激活异火定义（未激活返回 null） */
    public com.celestial_sky.battle.registry.HeavenlyFlame.FlameDef activeFlame() {
        return com.celestial_sky.battle.registry.HeavenlyFlame.byId(activeFlameId);
    }

    /** 当前火种的品质上限修正（异火用异火表，其余用 FireSource） */
    public int flameQualityBonus() {
        var f = activeFlame();
        if (activeFireSource == com.celestial_sky.battle.registry.FireSource.HEAVENLY_FLAME && f != null) return f.qualityBonus;
        return activeFireSource.qualityBonus;
    }

    /** 当前火种的稳定度 */
    public float fireStability() {
        var f = activeFlame();
        if (activeFireSource == com.celestial_sky.battle.registry.FireSource.HEAVENLY_FLAME && f != null) return f.stability;
        return activeFireSource.stability;
    }

    /** 当前火种的炼制速度 */
    public float fireSpeed() {
        var f = activeFlame();
        if (activeFireSource == com.celestial_sky.battle.registry.FireSource.HEAVENLY_FLAME && f != null) return f.speed;
        return activeFireSource.speed;
    }

    /** 是否处于丹药冷却中（毫秒时间戳 now） */
    public boolean isPillOnCooldown(String recipeId, long now) {
        return pillCooldownUntil.getOrDefault(recipeId, 0L) > now;
    }

    /** 服用某丹药后的抗药性倍数（服用次数越多，效果越低，最少 0.3） */
    public float pillResistanceFactor(String recipeId) {
        int n = pillUseCount.getOrDefault(recipeId, 0);
        return Math.max(0.3f, 1.0f - n * 0.15f);
    }

    /** 当前境界的斗气形态标志（2027-01-02 新增） */
    public com.celestial_sky.battle.registry.QiForm qiForm() {
        return com.celestial_sky.battle.registry.QiForm.byRealm(realm, realmStage);
    }

    /** 当前境界是否可以突破到下一境界 */
    public boolean canAdvance() {
        return realmStage < realm.stageCap() || realm.hasNext();
    }

    /** 下一阶段/境界的称号 */
    public String nextStageName() {
        if (realmStage < realm.stageCap()) return realm.stageName(realmStage + 1);
        return realm.hasNext() ? realm.next().stageName(1) : "已达斗帝";
    }

    /** 是否为大境界突破（当前境界满阶段 → 下一大境界一星/一段） */
    public boolean isMajorBreakthrough() {
        return realmStage >= realm.stageCap();
    }

    // ===== 学习 / 装配 =====

    public boolean learn(Skill skill) {
        if (skill == null) return false;
        if (learned.contains(skill.key)) return false;
        if (skill.isPassive() && learnedPassives.size() >= MAX_PASSIVE) return false;
        learned.add(skill.key);
        if (skill.isPassive()) learnedPassives.add(skill.key);
        return true;
    }

    /** 还能不能再学这门功法 */
    public boolean canLearnPassive() { return learnedPassives.size() < MAX_PASSIVE; }

    public boolean has(String key) { return key != null && learned.contains(key); }
    public boolean has(Skill skill) { return skill != null && learned.contains(skill.key); }

    /** 装配斗技到槽位；被动功法不能进斗技槽 */
    public boolean equip(int slot, String key) {
        if (slot < 0 || slot >= SLOTS) return false;
        Skill s = Skills.get(key);
        if (s == null) { equipped[slot] = null; return true; }
        if (s.isPassive() || !has(s)) return false;
        // 同一门斗技只能装一个槽，防止重复
        for (int i = 0; i < SLOTS; i++) if (key.equals(equipped[i])) equipped[i] = null;
        equipped[slot] = key;
        return true;
    }

    public Skill equippedAt(int slot) {
        if (slot < 0 || slot >= SLOTS) return null;
        return Skills.get(equipped[slot]);
    }

    /** 兼容旧接口：直接学一门功法（受 10 门上限约束） */
    public boolean setActivePassive(String key) {
        Skill s = Skills.get(key);
        if (s == null) return true;
        if (!s.isPassive() || !has(s)) return false;
        return true;
    }

    /** 所有已学功法同时生效 */
    public List<Skill> learnedPassiveSkills() {
        List<Skill> out = new ArrayList<>();
        for (String k : learnedPassives) {
            Skill s = Skills.get(k);
            if (s != null) out.add(s);
        }
        return out;
    }

    public Skill activePassiveSkill() {
        List<Skill> ps = learnedPassiveSkills();
        return ps.isEmpty() ? null : ps.get(0);
    }

    // ===== 数值计算（含被动功法加成） =====

    public double cost(Skill skill) {
        double c = skill.chiCost * skill.rank.costMultiplier();
        for (Skill p : learnedPassiveSkills()) {
            if ("rou_shui_jue".equals(p.key)) c *= 0.85;   // 柔水诀：斗气消耗降低
            if ("wu_ding_jue".equals(p.key)) c *= 0.95;    // 无定诀：均衡，微降
        }
        return c;
    }

    public double cooldownSeconds(Skill skill) {
        double cd = skill.cooldownSeconds;
        for (Skill p : learnedPassiveSkills())
            if ("yu_feng_jue".equals(p.key) && skill.attr == Attr.WIND) cd *= 0.9; // 御风诀
        return cd;
    }

    public double damageMultiplier(Skill skill) {
        double m = skill.power * skill.rank.powerMultiplier();
        m *= 1.0 + (skillLevel(skill.key) - 1) * 0.08; // 技能等级每级 +8% 威力（2027-01-02）
        for (Skill p : learnedPassiveSkills()) {
            switch (p.key) {
                case "fen_jue":      // 焚决：火系小幅提升
                    if (skill.attr == Attr.FIRE) m *= 1.15;
                    break;
                case "lian_huo_fen": // 炼火焚：火系提升更明显
                    if (skill.attr == Attr.FIRE) m *= 1.25;
                    break;
                default:
                    break;
            }
        }
        m *= identityDamageMultiplier(skill); // 轮回罗盘身份加成
        return m;
    }

    // ===== 轮回罗盘身份加成（2026-12-31：动态计算，换身份即时生效、不叠加） =====
    public float identityMaxChiMultiplier() {
        float m = 1f;
        String o = identityOrigin, t = identityTalent;
        if ("古家子弟".equals(o)) m *= 1.15f;
        else if ("纳兰家".equals(o)) m *= 1.10f;
        else if ("黑角域散修".equals(o)) m *= 1.05f;
        else if ("天焚炼气塔守卫".equals(o)) m *= 1.08f;
        if ("斗气双修".equals(t)) m *= 1.30f;
        if ("血脉觉醒".equals(t)) m *= 1.20f;
        return m;
    }

    public float identityDamageMultiplier(Skill skill) {
        if (skill == null) return 1f;
        float m = 1f;
        String o = identityOrigin, t = identityTalent;
        Attr a = skill.attr;
        if ("萧家子弟".equals(o) && a == Attr.FIRE) m *= 1.10f;
        if ("异火亲和".equals(t) && a == Attr.FIRE) m *= 1.20f;
        if ("冰灵体质".equals(t) && (a == Attr.ICE || a == Attr.WATER)) m *= 1.15f;
        if ("木灵体质".equals(t) && a == Attr.WOOD) m *= 1.15f;
        if ("风灵体质".equals(t) && a == Attr.WIND) m *= 1.15f;
        if ("雷灵体质".equals(t) && a == Attr.THUNDER) m *= 1.15f;
        if ("火灵体质".equals(t) && a == Attr.FIRE) m *= 1.15f;
        if ("厚土之体".equals(t) && a == Attr.EARTH) m *= 1.15f;
        if ("金锐之体".equals(t) && a == Attr.GOLD) m *= 1.15f;
        if ("蛇人族".equals(o) && a == Attr.BEAST) m *= 1.10f;
        if ("远古血脉".equals(t)) m *= 1.10f;
        return m;
    }

    public float identityCooldownMultiplier() {
        return "空间天赋".equals(identityTalent) ? 0.85f : 1f;
    }

    public float identityRegenMultiplier() {
        float m = 1f;
        if ("云岚宗弟子".equals(identityOrigin) || "星陨阁".equals(identityOrigin)) m *= 1.10f;
        return m;
    }

    public float identityCultivationMultiplier() {
        return "迦南学院学员".equals(identityOrigin) ? 1.05f : 1f;
    }

    public float identityBodyBonus() {
        float b = 0f;
        if ("天生神力".equals(identityTalent)) b += 2f;
        else if ("佣兵出身".equals(identityOrigin) || "魔兽山脉猎户".equals(identityOrigin)) b += 1f;
        return b;
    }

    public float identitySoulGainMultiplier() {
        float m = 1f;
        if ("魂修天才".equals(identityTalent)) m *= 2.0f;
        if ("魂殿".equals(identityOrigin)) m *= 1.25f;
        return m;
    }

    public boolean identitySoulDrain() { return "噬灵之体".equals(identityTalent); }

    /** 无定诀提升斗气上限；魂修积攒的魂力额外加成斗气上限；轮回罗盘身份再加成 */
    public void refreshMaxChi() {
        // 2027-01-02：容量按境界/星数系数表计算（CultivationScaling），不再写死 100
        float base = com.celestial_sky.battle.registry.CultivationScaling.maxChi(realm, realmStage) + soulPower * 0.5f;
        for (Skill p : learnedPassiveSkills())
            if ("wu_ding_jue".equals(p.key)) base += 20f;
        maxChi = base * identityMaxChiMultiplier();
        if (chi > maxChi) chi = maxChi;
    }

    /** 每 tick 斗气回复量 */
    public float chiRegenPerTick() {
        // 2027-01-02：恢复按境界/星数系数表（每 20 tick 结算一次，调用方保证频率）
        float regen = com.celestial_sky.battle.registry.CultivationScaling.regenPer20T(realm, realmStage) / 20f * (1f + soulPower * 0.01f);
        regen *= cultivationMultiplier();
        regen *= identityRegenMultiplier();
        for (Skill p : learnedPassiveSkills()) {
            regen *= 1f + (skillLevel(p.key) - 1) * 0.05f; // 技能等级每级 +5% 恢复（2027-01-02）
            switch (p.key) {
                case "li_chen_jue": regen *= 1.20f; break; // 离尘诀
                case "wu_ding_jue": regen *= 1.25f; break; // 无定诀
                case "lian_huo_fen": regen *= 1.30f; break; // 炼火焚
                case "fen_jue": regen *= 0.75f; break;     // 焚决：转化效率偏低
                default: break;
            }
        }
        return regen;
    }

    // ===== 使用判定 =====

    public boolean canUse(Skill skill, long now) {
        if (skill == null || skill.isPassive() || !has(skill)) return false;
        Long until = cooldownUntil.get(skill.key);
        if (until != null && now < until) return false;
        return chi >= cost(skill);
    }

    public boolean use(Skill skill, long now) {
        if (!canUse(skill, now)) return false;
        chi -= (float) cost(skill);
        cooldownUntil.put(skill.key, now + (long) (cooldownSeconds(skill) * 20.0));
        return true;
    }

    public long remainingCooldownTicks(String key, long now) {
        Long until = cooldownUntil.get(key);
        if (until == null) return 0;
        long left = until - now;
        return Math.max(0, left);
    }

    public float chiPercent() { return Math.max(0f, Math.min(1f, chi / maxChi)); }

    // ===== NBT 存读 =====

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (String k : learned) list.add(StringTag.valueOf(k));
        tag.put("Learned", list);
        ListTag eq = new ListTag();
        for (int i = 0; i < SLOTS; i++) eq.add(StringTag.valueOf(equipped[i] == null ? "" : equipped[i]));
        tag.put("Equipped", eq);
        tag.putString("ActivePassive", activePassive == null ? "" : activePassive);
        tag.putInt("DataVersion", DATA_VERSION);
        tag.putInt("dataVersion", DATA_VERSION); // 2027-01-02 新增小写字段，便于后续迁移
        ListTag lp = new ListTag();
        for (String k : learnedPassives) lp.add(StringTag.valueOf(k));
        tag.put("LearnedPassives", lp);
        tag.putString("Realm", realm.name());
        tag.putInt("RealmStage", realmStage);
        // 2027-01-02 新增：原著化境界字段（保留 Realm/RealmStage 兼容旧档）
        tag.putString("cultivationRealm", realm.name());
        tag.putInt("starLevel", realm == Realm.DOU_ZHI_QI ? 0 : realmStage);
        tag.putInt("duanLevel", realm == Realm.DOU_ZHI_QI ? realmStage : 0);
        tag.putString("qiForm", qiForm().name());
        tag.putFloat("Chi", chi);
        tag.putBoolean("Sitting", sitting);
        tag.putBoolean("Meditating", meditating);
        tag.putInt("SitX", sitX);
        tag.putInt("SitY", sitY);
        tag.putInt("SitZ", sitZ);
        tag.putFloat("BodyStrength", bodyStrength);
        tag.putInt("BodyExp", bodyExp);
        tag.putFloat("LifespanYears", lifespanYears);
        tag.putInt("YaoyuTicks", yaoyuTicks);
        tag.putBoolean("IdentityChosen", identityChosen);
        tag.putString("IdentityGender", identityGender);
        tag.putString("IdentityOrigin", identityOrigin);
        tag.putString("IdentityTalent", identityTalent);
        tag.putString("CultivationAttr", cultivationAttr == null ? "NONE" : cultivationAttr.name());
        tag.putInt("Coins", coins);
        tag.putInt("SectContribution", sectContribution);
        tag.putFloat("SoulPower", soulPower);
        tag.putString("SectSchool", sectSchool);
        CompoundTag lv = new CompoundTag();
        for (Map.Entry<String, Integer> e : skillLevels.entrySet()) lv.putInt(e.getKey(), e.getValue());
        tag.put("SkillLevels", lv);
        CompoundTag cd = new CompoundTag();
        for (Map.Entry<String, Long> e : cooldownUntil.entrySet()) cd.putLong(e.getKey(), e.getValue());
        tag.put("Cooldowns", cd);
        // 2027-01-02 新增：修炼/炼药/异火/灵魂 四个子 Tag，各自独立 dataVersion，互不扁平混写
        tag.put("cultivation", saveCultivationSub());
        tag.put("alchemy", saveAlchemySub());
        tag.put("flames", saveFlamesSub());
        tag.put("soul", saveSoulSub());
        return tag;
    }

    // ===== 子 Tag 读写（2027-01-02）=====
    private CompoundTag saveCultivationSub() {
        CompoundTag c = new CompoundTag();
        c.putInt("dataVersion", 1);
        c.putString("realm", realm.name());
        c.putInt("stage", realmStage);
        c.putString("qiForm", qiForm().name());
        return c;
    }

    private CompoundTag saveAlchemySub() {
        CompoundTag c = new CompoundTag();
        c.putInt("dataVersion", 1);
        c.putString("alchemistRank", alchemistRank.name());
        c.putString("activeFireSource", activeFireSource.name());
        ListTag rec = new ListTag();
        for (String r : unlockedRecipes) rec.add(net.minecraft.nbt.StringTag.valueOf(r));
        c.put("unlockedRecipes", rec);
        CompoundTag cd = new CompoundTag();
        for (Map.Entry<String, Long> e : pillCooldownUntil.entrySet()) cd.putLong(e.getKey(), e.getValue());
        c.put("pillCooldownUntil", cd);
        CompoundTag uc = new CompoundTag();
        for (Map.Entry<String, Integer> e : pillUseCount.entrySet()) uc.putInt(e.getKey(), e.getValue());
        c.put("pillUseCount", uc);
        return c;
    }

    private CompoundTag saveFlamesSub() {
        CompoundTag c = new CompoundTag();
        c.putInt("dataVersion", 1);
        ListTag fl = new ListTag();
        for (String f : ownedFlames) fl.add(net.minecraft.nbt.StringTag.valueOf(f));
        c.put("ownedFlames", fl);
        c.putString("activeFlameId", activeFlameId == null ? "" : activeFlameId);
        return c;
    }

    private CompoundTag saveSoulSub() {
        CompoundTag c = new CompoundTag();
        c.putInt("dataVersion", 1);
        c.putString("soulRealm", soulRealm.name());
        c.putInt("soulSubStage", soulSubStage);
        c.putFloat("soulProgress", soulProgress);
        return c;
    }

    /** 读取子 Tag（缺字段补默认值，不因旧档缺新字段而崩） */
    private void loadSubTags(CompoundTag tag) {
        CompoundTag c = tag.getCompound("cultivation");
        if (!c.isEmpty()) {
            try { realm = com.celestial_sky.battle.registry.Realm.byName(c.getString("realm")); } catch (Exception ignored) {}
            realmStage = Math.max(1, Math.min(realm.stageCap(), c.getInt("stage")));
        }
        CompoundTag a = tag.getCompound("alchemy");
        if (!a.isEmpty()) {
            alchemistRank = com.celestial_sky.battle.registry.AlchemistRank.byName(a.getString("alchemistRank"));
            activeFireSource = com.celestial_sky.battle.registry.FireSource.valueOf(
                    a.contains("activeFireSource") ? a.getString("activeFireSource") : "QI_FLAME");
            unlockedRecipes.clear();
            ListTag rec = a.getList("unlockedRecipes", 8);
            for (int i = 0; i < rec.size(); i++) unlockedRecipes.add(rec.getString(i));
            pillCooldownUntil.clear();
            CompoundTag cd = a.getCompound("pillCooldownUntil");
            for (String k : cd.getAllKeys()) pillCooldownUntil.put(k, cd.getLong(k));
            pillUseCount.clear();
            CompoundTag uc = a.getCompound("pillUseCount");
            for (String k : uc.getAllKeys()) pillUseCount.put(k, uc.getInt(k));
        }
        CompoundTag f = tag.getCompound("flames");
        if (!f.isEmpty()) {
            ownedFlames.clear();
            ListTag fl = f.getList("ownedFlames", 8);
            for (int i = 0; i < fl.size(); i++) ownedFlames.add(fl.getString(i));
            activeFlameId = f.getString("activeFlameId");
        }
        CompoundTag so = tag.getCompound("soul");
        if (!so.isEmpty()) {
            soulRealm = com.celestial_sky.battle.registry.SoulRealm.byName(so.getString("soulRealm"));
            soulSubStage = Math.max(0, Math.min(3, so.getInt("soulSubStage")));
            soulProgress = Math.max(0f, Math.min(100f, so.getFloat("soulProgress")));
        }
    }

    public void load(CompoundTag tag) {
        learned.clear();
        ListTag list = tag.getList("Learned", 8); // 8 = StringTag
        for (int i = 0; i < list.size(); i++) learned.add(list.getString(i));
        ListTag eq = tag.getList("Equipped", 8);
        for (int i = 0; i < SLOTS; i++) {
            equipped[i] = i < eq.size() && !eq.getString(i).isEmpty() ? eq.getString(i) : null;
        }
        String ap = tag.getString("ActivePassive");
        activePassive = ap.isEmpty() ? null : ap;
        learnedPassives.clear();
        ListTag lp = tag.getList("LearnedPassives", 8);
        for (int i = 0; i < lp.size(); i++) learnedPassives.add(lp.getString(i));
        if (learnedPassives.isEmpty()) {
            // 旧存档迁移：所有已学功法直接全部生效（上限内）
            for (String k : learned) {
                Skill s = Skills.get(k);
                if (s != null && s.isPassive() && learnedPassives.size() < MAX_PASSIVE) learnedPassives.add(k);
            }
        }
        skillLevels.clear();
        CompoundTag lvTag = tag.getCompound("SkillLevels");
        for (String k : lvTag.getAllKeys()) skillLevels.put(k, lvTag.getInt(k));
        migrate(tag.contains("DataVersion") ? tag.getInt("DataVersion") : tag.getInt("dataVersion"));
        loadSubTags(tag);
        try {
            realm = Realm.valueOf(tag.getString("Realm"));
        } catch (Exception e) {
            realm = Realm.DOU_ZHI_QI;
        }
        realmStage = Math.max(1, Math.min(realm.stageCap(), tag.getInt("RealmStage")));
        // 2027-01-02 新增字段：优先读新字段，老档回退 RealmStage
        if (tag.contains("cultivationRealm")) {
            try { realm = Realm.byName(tag.getString("cultivationRealm")); } catch (Exception ignored) {}
        }
        if (realm == Realm.DOU_ZHI_QI) {
            int duan = tag.contains("duanLevel") ? tag.getInt("duanLevel") : realmStage;
            realmStage = Math.max(1, Math.min(realm.stageCap(), duan));
        } else {
            int star = tag.contains("starLevel") ? tag.getInt("starLevel") : realmStage;
            realmStage = Math.max(1, Math.min(realm.stageCap(), star));
        }
        chi = tag.getFloat("Chi");
        sitting = tag.getBoolean("Sitting");
        meditating = tag.getBoolean("Meditating");
        sitX = tag.getInt("SitX");
        sitY = tag.getInt("SitY");
        sitZ = tag.getInt("SitZ");
        bodyStrength = tag.contains("BodyStrength") ? tag.getFloat("BodyStrength") : 1f;
        bodyExp = tag.getInt("BodyExp");
        lifespanYears = tag.contains("LifespanYears") ? tag.getFloat("LifespanYears") : 100f;
        yaoyuTicks = tag.getInt("YaoyuTicks");
        identityChosen = tag.getBoolean("IdentityChosen");
        identityGender = tag.contains("IdentityGender") ? tag.getString("IdentityGender") : "男";
        identityOrigin = tag.contains("IdentityOrigin") ? tag.getString("IdentityOrigin") : "散修";
        identityTalent = tag.contains("IdentityTalent") ? tag.getString("IdentityTalent") : "凡骨";
        try { cultivationAttr = Attr.valueOf(tag.getString("CultivationAttr")); }
        catch (Exception e) { cultivationAttr = Attr.NONE; }
        coins = tag.getInt("Coins");
        sectContribution = tag.getInt("SectContribution");
        soulPower = tag.getFloat("SoulPower");
        sectSchool = tag.contains("SectSchool") ? tag.getString("SectSchool") : "无";
        cooldownUntil.clear();
        CompoundTag cd = tag.getCompound("Cooldowns");
        for (String k : cd.getAllKeys()) cooldownUntil.put(k, cd.getLong(k));
        refreshMaxChi();
    }
}
