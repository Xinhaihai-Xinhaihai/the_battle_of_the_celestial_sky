package com.celestial_sky.battle.blocks;

import com.celestial_sky.battle.ability.AlchemyManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 药鼎方块（2027-01-02 新增）：可放置/可交互，提供火焰保存与品质加成入口。
 * 右键打开炼药流程（服务端校验 + 客户端发意图包）。
 */
public class MedicineDingBlock extends Block {

    public MedicineDingBlock(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            // 服务端权威：先清空会话，打开炼药界面由客户端发意图包
            AlchemyManager.clear(sp);
            sp.displayClientMessage(net.minecraft.network.chat.Component.literal("§6药鼎开启：在炼药界面选择丹方"), false);
        }
        return InteractionResult.SUCCESS;
    }
}
