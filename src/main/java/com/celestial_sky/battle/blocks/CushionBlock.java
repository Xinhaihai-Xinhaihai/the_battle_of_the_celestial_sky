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

/** 蒲团矿车：坐进去打坐，斗气回复 ×3；打坐中可在面板入定 */
public class CushionBlock extends Block {
    /** 矿车坐进去的碰撞：底盘+车斗，中间留空 */
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 10, 16);

    public CushionBlock(Properties props) { super(props); }

    @Override
    public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer sp)) return InteractionResult.PASS;
        CelestialSkyAbilityCapability cap = ServerAbilityData.get(sp);
        if (cap.sitting) {
            cap.sitting = false;
            cap.meditating = false;
            sp.displayClientMessage(Component.literal("§7已起身"), true);
        } else {
            cap.sitting = true;
            cap.meditating = false;
            cap.sitX = pos.getX();
            cap.sitY = pos.getY();
            cap.sitZ = pos.getZ();
            // 坐进矿车：玩家位置挪到车斗坐垫上方
            sp.setPos(pos.getX() + 0.5, pos.getY() + 0.38, pos.getZ() + 0.5);
            sp.setDeltaMovement(0, 0, 0);
            sp.displayClientMessage(Component.literal("§b盘膝打坐，斗气回复 ×3（走动自动起身）"), true);
        }
        ServerAbilityData.save(sp);
        Network.syncTo(sp);
        return InteractionResult.CONSUME;
    }
}
