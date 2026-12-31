package com.celestial_sky.battle.items;

import com.celestial_sky.battle.ability.ServerAbilityData;
import com.celestial_sky.battle.registry.Attr;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** 异火：手持右键打开无尽火域传送门（要求斗气属性为火系，2026-12-31 新增） */
public class DifferentFireItem extends Item {
    public DifferentFireItem(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            var cap = ServerAbilityData.get(sp);
            if (cap.cultivationAttr != Attr.FIRE) {
                sp.displayClientMessage(Component.literal("§c斗气属性非火系，无法驾驭异火"), true);
                return InteractionResultHolder.fail(stack);
            }
            if (cap.realm.tier < 4) {
                sp.displayClientMessage(Component.literal("§c修为不足，至少达到斗灵才能踏入无尽火域"), true);
                return InteractionResultHolder.fail(stack);
            }
            ServerLevel dest = sp.server.getLevel(ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
                    new ResourceLocation("the_battle_of_the_celestial_sky", "endless_fire_realm")));
            if (dest == null) {
                sp.displayClientMessage(Component.literal("§c无尽火域未加载（本版本用坐标折叠模拟）"), true);
                // 退化方案：远处随机落点模拟
                dest = sp.server.overworld();
            }
            BlockPos target = findFireSpot(dest, sp.blockPosition());
            sp.teleportTo(dest, target.getX() + 0.5, target.getY() + 1, target.getZ() + 0.5, sp.getYRot(), sp.getXRot());
            sp.displayClientMessage(Component.literal("§6异火引路，无尽火域的裂缝在你面前撕开…"), false);
        }
        return InteractionResultHolder.success(stack);
    }

    private BlockPos findFireSpot(ServerLevel level, BlockPos around) {
        for (int i = 0; i < 32; i++) {
            BlockPos p = around.offset(level.random.nextInt(64) - 32, 40, level.random.nextInt(64) - 32);
            BlockPos up = p.above();
            if (level.getBlockState(p).isSolidRender(level, p) && level.getBlockState(up).isAir() && level.getBlockState(up.above()).isAir())
                return up;
        }
        return around.above(60);
    }

    @Override
    public Component getName(ItemStack stack) { return Component.literal("异火"); }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§6斗灵以上火系修士右键可打开无尽火域之门").withStyle(ChatFormatting.GOLD));
    }
}
