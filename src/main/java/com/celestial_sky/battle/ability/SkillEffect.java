package com.celestial_sky.battle.ability;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.registry.Attr;
import com.celestial_sky.battle.registry.Skill;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 技能释放表现层：按属性放粒子 + 音效，并做真正的伤害/范围判定。
 */
public class SkillEffect {
    /** 近战/范围判定半径（格） */
    private static final double RADIUS = 4.5;

    public static void play(ServerPlayer player, Skill skill) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position();

        // ===== 粒子 + 音效 =====
        switch (skill.attr) {
            case FIRE:
                level.sendParticles(ParticleTypes.FLAME, pos.x, pos.y + 1.0, pos.z, 20, 0.4, 0.5, 0.4, 0.05);
                level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.8f, 1.0f);
                break;
            case ICE:
                level.sendParticles(ParticleTypes.SNOWFLAKE, pos.x, pos.y + 1.0, pos.z, 20, 0.4, 0.5, 0.4, 0.05);
                level.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.6f, 1.4f);
                break;
            case WATER:
                level.sendParticles(ParticleTypes.DRIPPING_WATER, pos.x, pos.y + 1.2, pos.z, 20, 0.4, 0.5, 0.4, 0.02);
                level.playSound(null, player.blockPosition(), SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.PLAYERS, 0.7f, 1.0f);
                break;
            case EARTH:
                level.sendParticles(ParticleTypes.POOF, pos.x, pos.y + 0.3, pos.z, 20, 0.5, 0.2, 0.5, 0.05);
                level.playSound(null, player.blockPosition(), SoundEvents.GRAVEL_BREAK, SoundSource.PLAYERS, 0.9f, 0.8f);
                break;
            case WIND:
                level.sendParticles(ParticleTypes.CLOUD, pos.x, pos.y + 0.8, pos.z, 20, 0.5, 0.3, 0.5, 0.08);
                level.playSound(null, player.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.7f, 1.2f);
                break;
            case WOOD:
                level.sendParticles(ParticleTypes.COMPOSTER, pos.x, pos.y + 0.8, pos.z, 15, 0.4, 0.4, 0.4, 0.02);
                level.playSound(null, player.blockPosition(), SoundEvents.GRASS_BREAK, SoundSource.PLAYERS, 0.8f, 1.0f);
                break;
            case THUNDER:
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y + 1.0, pos.z, 20, 0.4, 0.6, 0.4, 0.1);
                level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.5f, 1.5f);
                break;
            case GOLD:
                level.sendParticles(ParticleTypes.CRIT, pos.x, pos.y + 1.0, pos.z, 20, 0.4, 0.5, 0.4, 0.1);
                level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.4f, 1.6f);
                break;
            default: // NONE / BEAST
                level.sendParticles(ParticleTypes.ENCHANT, pos.x, pos.y + 1.2, pos.z, 20, 0.4, 0.5, 0.4, 1.0);
                level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 1.2f);
                break;
        }

        // ===== 伤害判定（只有主动斗技且 power > 0 的才打伤害） =====
        if (!skill.isPassive() && skill.power > 0) {
            dealDamage(player, skill);
        }

        TheBattleOfTheCelestialSky.LOGGER.debug("Cast skill {} by {}", skill.key, player.getName().getString());
    }

    /** 对前方范围内的活体目标造成伤害；纯被动功法不触发 */
    private static void dealDamage(ServerPlayer player, Skill skill) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        // 以玩家为中心、朝向方向偏移的判定盒
        Vec3 center = eye.add(look.scale(RADIUS * 0.6));
        AABB box = new AABB(center.x - RADIUS, center.y - RADIUS * 0.6, center.z - RADIUS,
                center.x + RADIUS, center.y + RADIUS * 0.6, center.z + RADIUS);

        // 基础伤害：技能威力 × 品阶倍率
        double baseDamage = 4.0 * skill.power * skill.rank.powerMultiplier();
        // 境界加成：境界越高伤害越高（大境界 tier 0~10）
        CelestialSkyAbilityCapability cap = ServerAbilityData.get(player);
        double realmBonus = 1.0 + cap.realm.tier * 0.15 + (cap.realmStage - 1) * 0.01;

        int hit = 0;
        for (Entity e : level.getEntities(player, box)) {
            if (!(e instanceof LivingEntity living)) continue;
            if (living instanceof Player p && p.isCreative()) continue;
            living.hurt(level.damageSources().playerAttack(player), (float) (baseDamage * realmBonus));
            // 火属性附带点燃，冰/水附带减速，风属性附带击退
            switch (skill.attr) {
                case FIRE:
                    living.setSecondsOnFire(3);
                    break;
                case ICE:
                case WATER:
                    living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0), player);
                    break;
                case WIND:
                    Vec3 push = living.position().subtract(player.position()).normalize().scale(0.8);
                    living.setDeltaMovement(living.getDeltaMovement().add(push.x, 0.35, push.z));
                    break;
                default:
                    break;
            }
            hit++;
        }
        if (hit > 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 0.8f, 1.0f);
        }
    }
}
