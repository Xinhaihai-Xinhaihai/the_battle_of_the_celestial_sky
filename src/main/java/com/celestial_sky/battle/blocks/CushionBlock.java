package com.celestial_sky.battle.blocks;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.ability.ServerAbilityData;
import com.celestial_sky.battle.entity.SeatEntity;
import com.celestial_sky.battle.network.Network;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/** 蒲团方块：放下后可右键坐上去打坐，斗气回复 ×3；打坐中可在面板入定 */
public class CushionBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 6, 15);
    /** 打坐时玩家脚底高度：蒲团顶面略上一点（仅供旧数据/参考，实际由座位实体定位） */
    public static final double SIT_HEIGHT = 0.5;

    public CushionBlock(Properties props) { super(props); }

    @Override
    public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    /** 蒲团不挡人：玩家能踩上去也不会被挤出，打坐时由座位实体锁位 */
    @Override
    public VoxelShape getCollisionShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return net.minecraft.world.phys.shapes.Shapes.empty();
    }

    /** 右键判定区域放大一点，避免点到边缘没反应 */
    @Override
    public VoxelShape getInteractionShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        return Block.box(0, 0, 0, 16, 9, 16);
    }

    /** 参考洪荒修仙录：右键生成座位实体并让玩家骑上去，按住 Shift 才下来 */
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer sp)) return InteractionResult.PASS;
        if (sp.isPassenger()) return InteractionResult.PASS;

        CelestialSkyAbilityCapability cap = ServerAbilityData.get(sp);

        // 已经在这个蒲团上打坐：再右键直接起身
        if (cap.sitting) {
            sp.stopRiding();
            sp.setPose(net.minecraft.world.entity.Pose.STANDING);
            sp.displayClientMessage(Component.literal("§7已起身"), true);
            return InteractionResult.CONSUME;
        }

        // 已有别的玩家坐在这个蒲团上就不挤了
        AABB box = new AABB(pos).inflate(0.5);
        List<SeatEntity> seats = level.getEntitiesOfClass(SeatEntity.class, box);
        for (SeatEntity seat : seats) {
            if (!seat.getPassengers().isEmpty()) return InteractionResult.PASS;
        }

        SeatEntity seat = new SeatEntity(level, pos);
        level.addFreshEntity(seat);
        sp.startRiding(seat, true); // 强制骑乘：把人钉在蒲团中心

        cap.sitting = true;
        cap.meditating = false;
        cap.sitX = pos.getX();
        cap.sitY = pos.getY();
        cap.sitZ = pos.getZ();
        sp.setPose(net.minecraft.world.entity.Pose.SITTING);
        sp.setDeltaMovement(0, 0, 0);
        sp.fallDistance = 0f;
        sp.displayClientMessage(Component.literal("§b盘膝打坐，斗气回复 ×3（按住 Shift 起身）"), true);

        ServerAbilityData.save(sp);
        Network.syncTo(sp);
        return InteractionResult.CONSUME;
    }

    /** 蒲团被破坏时把座位上的人放下来 */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            AABB box = new AABB(pos).inflate(0.5);
            for (SeatEntity seat : level.getEntitiesOfClass(SeatEntity.class, box)) {
                seat.ejectPassengers();
                seat.discard();
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}
