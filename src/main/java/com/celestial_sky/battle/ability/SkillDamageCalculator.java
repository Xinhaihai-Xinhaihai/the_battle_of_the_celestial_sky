package com.celestial_sky.battle.ability;

import com.celestial_sky.battle.registry.Attr;
import com.celestial_sky.battle.registry.Skill;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 伤害公式与命中附带效果统一出口（2026-12-31 从 SkillEffect 抽离）。
 * 以后调平衡只改这里。
 */
public class SkillDamageCalculator {
    public static final double BASE = 4.0;

    public static double baseDamage(Skill skill, double powerBoost) {
        return BASE * skill.power * skill.rank.powerMultiplier() * powerBoost;
    }

    public static double realmBonus(CelestialSkyAbilityCapability cap) {
        return 1.0 + cap.realm.tier * 0.15 + (cap.realmStage - 1) * 0.01;
    }

    /** 属性附带效果：火点燃、冰/水减速、风击退 */
    public static void onHit(LivingEntity target, ServerPlayer caster, Attr attr) {
        if (target == null || target.isDeadOrDying()) return;
        switch (attr) {
            case FIRE:
                target.setSecondsOnFire(3);
                break;
            case ICE:
            case WATER:
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0), caster);
                break;
            case WIND:
                Vec3 push = target.position().subtract(caster.position()).normalize().scale(0.8);
                target.setDeltaMovement(target.getDeltaMovement().add(push.x, 0.35, push.z));
                break;
            default:
                break;
        }
    }
}
