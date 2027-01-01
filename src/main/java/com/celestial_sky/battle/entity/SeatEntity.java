package com.celestial_sky.battle.entity;

import com.celestial_sky.battle.blocks.CushionBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/**
 * 蒲团座位实体：参考洪荒修仙录的 SeatEntity 实现。
 * 玩家右键蒲团后生成并骑上去，由原版骑乘机制把人钉在蒲团中心；
 * 只有按下 Shift（潜行）或蒲团被破坏才会下来。
 */
public class SeatEntity extends Entity {
    /** 座位相对方块底面的高度（蒲团顶面 6/16） */
    private static final double SEAT_Y_OFFSET = 0.375;

    public SeatEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true; // 不参与碰撞，纯座位
    }

    public SeatEntity(Level level, BlockPos pos) {
        this(ModEntityTypes.SEAT.get(), level);
        setPos(pos.getX() + 0.5, pos.getY() + SEAT_Y_OFFSET, pos.getZ() + 0.5);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        // 没人坐了，或者蒲团没了，就自动清理
        if (getPassengers().isEmpty()) {
            discard();
            return;
        }
        if (!(level().getBlockState(blockPosition()).getBlock() instanceof CushionBlock)) {
            ejectPassengers();
            discard();
        }
    }

    @Override
    public boolean isPickable() { return false; }

    @Override
    public boolean isPushable() { return false; }

    @Override
    public boolean canBeCollidedWith() { return false; }

    @Override
    protected void defineSynchedData() {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    /** 乘客骑乘偏移：负值把人压低到蒲团顶面（洪荒修仙录同款） */
    @Override
    public double getMyRidingOffset() {
        return -0.5 + 0.05;
    }

    /** 骑乘中每 tick 把乘客锁回座位中心（洪荒修仙录同款做法） */
    @Override
    protected void positionRider(Entity passenger, MoveFunction moveFunction) {
        moveFunction.accept(passenger, getX(), getY(), getZ());
    }

    @Override
    public boolean isAttackable() { return false; }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (passenger instanceof LivingEntity living) {
            living.setPose(net.minecraft.world.entity.Pose.SITTING);
            living.setDeltaMovement(Vec3.ZERO);
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (passenger instanceof LivingEntity living) {
            living.setPose(net.minecraft.world.entity.Pose.STANDING);
        }
    }
}
