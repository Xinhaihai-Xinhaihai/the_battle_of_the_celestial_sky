package com.celestial_sky.battle.blocks;

import com.celestial_sky.battle.registry.HerbBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 灵田（2027-01-02 新增）：修仙者的灵性田地。
 * 手持任意药草对灵田右键即可种植，无视环境条件（不挑群系、光照、季节），
 * 灵气滋养下药草生长更快（灵田上方的药草丛随机刻 100% 生长一档，自然药草为 1/3 概率）。
 */
public class LingTianBlock extends Block {

    public LingTianBlock(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            ItemStack held = player.getItemInHand(hand);
            HerbBlocks.Plantable found = HerbBlocks.findPlantable(held);
            if (found != null) {
                BlockPos above = pos.above();
                if (level.getBlockState(above).isAir()) {
                    HerbBlock herb = (HerbBlock) found.block().get();
                    level.setBlock(above, herb.defaultBlockState().setValue(HerbBlock.AGE, 0), 3);
                    level.playSound(null, pos, net.minecraft.sounds.SoundEvents.CROP_PLANTED,
                            net.minecraft.sounds.SoundSource.BLOCKS, 1.0f, 1.0f);
                    if (!player.isCreative()) held.shrink(1);
                    player.displayClientMessage(Component.literal(
                            "§a已种植，灵田灵气滋养，无需等待天时"), false);
                    return InteractionResult.CONSUME;
                } else {
                    player.displayClientMessage(Component.literal("§7灵田上方已有作物"), false);
                    return InteractionResult.CONSUME;
                }
            }
            player.displayClientMessage(Component.literal("§7手持药草对灵田右键即可种植"), false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
