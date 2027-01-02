package com.celestial_sky.battle.entity;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.network.Network;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

import java.util.List;

/**
 * 佛怒火莲：蓄力后沿玩家准心飞出的异火莲花，命中生物/方块爆炸。
 * 伤害按 SkillDamageCalculator 计算（power 属性已按 1.2.10 → 1.3.0 平衡提高）。
 */
public class FlameLotusProjectile extends Projectile {

    /** 空中最长滞留 tick，超时自动自爆 */
    private static final int MAX_LIFE = 70;
    private float charge = 1.0f;
    private double flightSpeed = 1.25;

    public FlameLotusProjectile(EntityType<? extends FlameLotusProjectile> type, Level level) {
        super(type, level);
        this.noPhysics = false;
        this.setNoGravity(true);
    }

    public FlameLotusProjectile(Level level, LivingEntity owner, float charge) {
        this(ModEntityTypes.FLAME_LOTUS.get(), level);
        this.setOwner(owner);
        this.charge = Math.max(0f, Math.min(1f, charge));
        this.flightSpeed = 1.6 + this.charge * 1.2;
    }

    public float getCharge() { return charge; }

    @Override
    protected void defineSynchedData() {
    }


    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Charge", charge);
        tag.putDouble("FlightSpeed", flightSpeed);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        charge = tag.getFloat("Charge");
        flightSpeed = tag.getDouble("FlightSpeed");
    }

    /** 沿玩家准心发射 */
    private void particles(ParticleOptions type, double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
        if (level() instanceof ServerLevel sl) sl.sendParticles(type, x, y, z, count, dx, dy, dz, speed);
    }

    public void shootFrom(ServerPlayer player) {
        Vec3 look = player.getLookAngle().normalize();
        Vec3 spawn = player.getEyePosition().add(look.scale(0.9)).add(0, -0.05, 0);
        this.setPos(spawn.x, spawn.y, spawn.z);
        this.setDeltaMovement(look.scale(flightSpeed));
        player.level().addFreshEntity(this);
        particles(ParticleTypes.FLAME, spawn.x, spawn.y, spawn.z, 28, 0.25, 0.25, 0.25, 0.08);
        particles(ParticleTypes.END_ROD, spawn.x, spawn.y, spawn.z, 16, 0.18, 0.18, 0.18, 0.05);
        level().playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.1f, 0.72f);
        level().playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.8f, 1.35f);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        Vec3 vel = getDeltaMovement();
        if (vel.lengthSqr() > 1e-5) {
            particles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(), 5, 0.06, 0.06, 0.06, 0.02);
            particles(ParticleTypes.GLOW, getX(), getY(), getZ(), 3, 0.05, 0.05, 0.05, 0.01);
            if (tickCount % 2 == 0) {
                particles(ParticleTypes.END_ROD, getX(), getY(), getZ(), 2, 0.02, 0.02, 0.02, 0.01);
            }
        }
        // 每帧做一次命中检测（距离 0.55 格）
        List<Entity> nearby = level().getEntities(this, getBoundingBox().inflate(0.55),
                e -> e != getOwner() && e.isAlive() && e instanceof LivingEntity);
        if (!nearby.isEmpty()) { detonate(); return; }

        BlockHitResult blockHit = level().clip(new ClipContext(
                new Vec3(getX(), getY(), getZ()),
                new Vec3(getX() + vel.x, getY() + vel.y, getZ() + vel.z),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (blockHit.getType() != HitResult.Type.MISS) { detonate(); return; }

        setDeltaMovement(vel.add(0, -0.006, 0)); // 极轻微下坠，避免完全直线太假
        if (tickCount >= MAX_LIFE) detonate();
    }

    private void detonate() {
        if (level().isClientSide) return;
        Vec3 pos = position();
        ServerLevel sl = (ServerLevel) level();
        float radius = 2.6f + charge * 2.0f;

        // 伤害按 SkillDamageCalculator 公式计算（含 skill.power / realmBonus）
        Entity owner = getOwner();
        DamageSource src;
        if (owner instanceof ServerPlayer sp) {
            src = level().damageSources().playerAttack(sp);
        } else {
            src = level().damageSources().explosion(this, this);
        }
        // 伤害倍率：3 秒（蓄力 30%）= 100%，满蓄 10 秒 = 300%
        float mult = Math.min(3.0f, Math.max(0.3f, charge) / 0.3f);
        float dmg = 12.0f * mult;
        if (owner instanceof ServerPlayer sp && com.celestial_sky.battle.registry.Skills.get("flame_lotus_fury") != null) {
            var skill = com.celestial_sky.battle.registry.Skills.get("flame_lotus_fury");
            var cap = com.celestial_sky.battle.ability.ServerAbilityData.get(sp);
            dmg = (float) (com.celestial_sky.battle.ability.SkillDamageCalculator.baseDamage(skill, mult)
                    * com.celestial_sky.battle.ability.SkillDamageCalculator.realmBonus(cap));
        }

        for (LivingEntity living : sl.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(radius), e -> e.isAlive() && e != getOwner())) {
            living.hurt(src, dmg);
            Vec3 blow = living.getBoundingBox().getCenter().subtract(pos).normalize();
            living.push(blow.x * 1.35, 0.55 + charge * 0.25, blow.z * 1.35);
            living.setSecondsOnFire((int) (4 + charge * 4));
        }

        // 爆炸光效（保守起见不破坏方块，服主友好）
        sl.explode(null, pos.x, pos.y, pos.z, radius, Level.ExplosionInteraction.NONE);

        // 广播客户端 VFX：命中点 + 爆炸
        if (Network.channel != null) {
            Network.channel.send(PacketDistributor.NEAR.with(
                            () -> new PacketDistributor.TargetPoint(pos.x, pos.y, pos.z, 96.0, level().dimension())),
                    new Network.VfxPacket("flame_lotus_detonate", pos.x, pos.y, pos.z, charge,
                            pos.x, pos.y, pos.z, false));
        }
        discard();
    }
}
