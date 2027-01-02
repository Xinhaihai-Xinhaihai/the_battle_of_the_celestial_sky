package com.celestial_sky.battle.ability;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.entity.FlameLotusProjectile;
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
        play(player, skill, 1.0f);
    }

    public static void play(ServerPlayer player, Skill skill, float chargeRatio) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position();
        double powerBoost = 1.0 + Math.max(0f, Math.min(1f, chargeRatio)) * 0.8;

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

        // ===== 蓄力/范围光效：玩家前方光柱 + 环形冲击波 =====
        spawnBurst(level, skill.attr, pos, powerBoost);

        // ===== 佛怒火莲：发射投射物（远程爆炸），跳过原有的前方近身伤害 =====
        if ("flame_lotus_fury".equals(skill.key)) {
            FlameLotusProjectile lotus = new FlameLotusProjectile(level, player, Math.max(0f, Math.min(1f, chargeRatio)));
            lotus.shootFrom(player);
            level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.1f, 0.72f);
            level.playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.8f, 1.35f);
            return; // 不走原 dealDamage 近身范围判定
        }

        // ===== 伤害判定（只有主动斗技且 power > 0 的才打伤害） =====
        if (!skill.isPassive() && skill.power > 0) {
            if ("wan_jian_gui_zong".equals(skill.key)) {
                dealSwordRain(player, skill, Math.max(0f, Math.min(1f, chargeRatio)));
            } else {
                dealDamage(player, skill, powerBoost);
            }
        }

        TheBattleOfTheCelestialSky.LOGGER.debug("Cast skill {} by {}", skill.key, player.getName().getString());
    }

    /** 判定：实体碰撞箱与攻击中心距离是否在半径内（按碰撞箱尺寸修正） */
    private static boolean inRange(ServerPlayer player, LivingEntity living, double radius) {
        double halfW = living.getBbWidth() * 0.5;
        double halfH = living.getBbHeight() * 0.5;
        double cx = living.getX(), cy = living.getY() + halfH, cz = living.getZ();
        Vec3 center = player.getEyePosition().add(player.getLookAngle().scale(radius * 0.6));
        double dx = Math.max(0, Math.abs(cx - center.x) - halfW);
        double dy = Math.max(0, Math.abs(cy - center.y) - halfH);
        double dz = Math.max(0, Math.abs(cz - center.z) - halfW);
        return Math.sqrt(dx * dx + dy * dy + dz * dz) <= radius;
    }

    /** 对前方范围内的活体目标造成伤害；纯被动功法不触发 */
    /** 属性专属光效：前方光柱 + 冲击环 */
    private static void spawnBurst(ServerLevel level, Attr attr, Vec3 pos, double boost) {
        Vec3 fwd = pos.add(0, 0, 0);
        int n = (int) (12 * boost);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            double r = 1.5;
            double x = pos.x + Math.cos(a) * r, z = pos.z + Math.sin(a) * r;
            switch (attr) {
                case FIRE -> level.sendParticles(ParticleTypes.FLAME, x, pos.y + 0.8, z, 1, 0, 0.05, 0, 0.01);
                case ICE -> level.sendParticles(ParticleTypes.SNOWFLAKE, x, pos.y + 0.8, z, 1, 0, 0.05, 0, 0.01);
                case WATER -> level.sendParticles(ParticleTypes.DRIPPING_WATER, x, pos.y + 0.8, z, 1, 0, 0.05, 0, 0.01);
                case EARTH -> level.sendParticles(ParticleTypes.POOF, x, pos.y + 0.3, z, 1, 0, 0.05, 0, 0.01);
                case WIND -> level.sendParticles(ParticleTypes.CLOUD, x, pos.y + 0.8, z, 1, 0, 0.05, 0, 0.01);
                case WOOD -> level.sendParticles(ParticleTypes.COMPOSTER, x, pos.y + 0.8, z, 1, 0, 0.05, 0, 0.01);
                case THUNDER -> level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, pos.y + 1.0, z, 1, 0, 0.05, 0, 0.01);
                case GOLD -> level.sendParticles(ParticleTypes.CRIT, x, pos.y + 1.0, z, 1, 0, 0.05, 0, 0.01);
                default -> level.sendParticles(ParticleTypes.ENCHANT, x, pos.y + 1.2, z, 1, 0, 0.05, 0, 0.01);
            }
        }
    }

    private static void dealDamage(ServerPlayer player, Skill skill) {
        dealDamage(player, skill, 1.0);
    }

    private static void dealDamage(ServerPlayer player, Skill skill, double powerBoost) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        // 以玩家为中心、朝向方向偏移的判定盒
        Vec3 center = eye.add(look.scale(RADIUS * 0.6));
        AABB box = new AABB(center.x - RADIUS, center.y - RADIUS * 0.6, center.z - RADIUS,
                center.x + RADIUS, center.y + RADIUS * 0.6, center.z + RADIUS);

        // 基础伤害：统一由 SkillDamageCalculator 计算
        CelestialSkyAbilityCapability cap = ServerAbilityData.get(player);
        double baseDamage = SkillDamageCalculator.baseDamage(skill, powerBoost);
        double realmBonus = SkillDamageCalculator.realmBonus(cap);

        int hit = 0;
        for (Entity e : level.getEntities(player, box)) {
            if (!(e instanceof LivingEntity living)) continue;
            if (living == player) continue;
            if (living.isDeadOrDying()) continue;
            if (living instanceof Player p && p.isCreative()) continue;
            // 半径按碰撞箱判定，避免“贴着怪却打不到”
            if (!inRange(player, living, RADIUS)) continue;
            living.hurt(level.damageSources().playerAttack(player), (float) (baseDamage * realmBonus));
            SkillDamageCalculator.onHit(living, player, skill.attr);
            hit++;
        }
        if (hit > 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 0.8f, 1.0f);
        }
    }

    /** 万剑归宗：朝准心方向一条长剑潮，蓄力越满范围越大、伤害越高 */
    private static void dealSwordRain(ServerPlayer player, Skill skill, float charge) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        double range = 12.0 + charge * 6.0;
        double halfWidth = 1.6 + charge * 1.4;
        CelestialSkyAbilityCapability cap = ServerAbilityData.get(player);
        double dmg = SkillDamageCalculator.baseDamage(skill, 1.0 + charge * 0.8) * SkillDamageCalculator.realmBonus(cap);

        AABB box = new AABB(eye, eye.add(look.scale(range))).inflate(halfWidth + 3.0);
        int hit = 0;
        for (Entity e : level.getEntities(player, box)) {
            if (!(e instanceof LivingEntity living)) continue;
            if (living == player || living.isDeadOrDying()) continue;
            if (living instanceof Player p && p.isCreative()) continue;
            Vec3 rel = living.getBoundingBox().getCenter().subtract(eye);
            double along = rel.dot(look);
            if (along < 0 || along > range) continue;
            double perp = rel.subtract(look.scale(along)).length();
            if (perp > halfWidth + living.getBbWidth() * 0.5) continue;
            living.hurt(level.damageSources().playerAttack(player), (float) dmg);
            SkillDamageCalculator.onHit(living, player, skill.attr);
            hit++;
        }
        if (hit > 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 0.9f, 1.0f);
        }
    }
}
