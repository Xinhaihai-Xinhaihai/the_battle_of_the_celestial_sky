package com.celestial_sky.battle.ability;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.registry.Attr;
import com.celestial_sky.battle.registry.Skill;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * 技能释放的简单表现层：按属性放粒子 + 音效。
 * 后续要做真正的伤害/范围判定，可以在这里继续扩展。
 */
public class SkillEffect {
    public static void play(ServerPlayer player, Skill skill) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position();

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
        TheBattleOfTheCelestialSky.LOGGER.debug("Cast skill {} by {}", skill.key, player.getName().getString());
    }
}
