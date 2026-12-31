package com.celestial_sky.battle.blocks;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.ability.ServerAbilityData;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 蒲团方块：放下后可右键坐上去打坐，斗气回复 ×3；打坐中可在面板入定 */
public class CushionBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 6, 15);
    /** 打坐时玩家脚底高度：蒲团顶面略上一点 */
    public static final double SIT_HEIGHT = 0.5;

    public CushionBlock(Properties props) { super(props); }

    @Override
    public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    /** 蒲团不挡人：玩家能踩上去也不会被挤出，打坐时由服务端锁位 */
    @Override
    public VoxelShape getCollisionShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return net.minecraft.world.phys.shapes.Shapes.empty();
    }

    /** 右键判定区域放大一点，避免点到边缘没反应 */
    @Override
    public VoxelShape getInteractionShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        return Block.box(0, 0, 0, 16, 9, 16);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer sp)) return InteractionResult.PASS;
        CelestialSkyAbilityCapability cap = ServerAbilityData.get(sp);
        if (cap.sitting) {
            cap.sitting = false;
            cap.meditating = false;
            sp.setPose(net.minecraft.world.entity.Pose.STANDING);
            sp.displayClientMessage(Component.literal("§7已起身"), true);
        } else {
            cap.sitting = true;
            cap.meditating = false;
            cap.sitX = pos.getX();
            cap.sitY = pos.getY();
            cap.sitZ = pos.getZ();
            // 坐到蒲团上：落在蒲团顶面（碰撞箱已去掉，不会再被挤出）
            sp.setPos(pos.getX() + 0.5, pos.getY() + SIT_HEIGHT, pos.getZ() + 0.5);
            sp.setDeltaMovement(0, 0, 0);
            sp.fallDistance = 0f;
            sp.setPose(net.minecraft.world.entity.Pose.SITTING);
            sp.displayClientMessage(Component.literal("§b盘膝打坐，斗气回复 ×3（按住 Shift 起身）"), true);
        }
        ServerAbilityData.save(sp);
        Network.syncTo(sp);
        return InteractionResult.CONSUME;
    }
}
