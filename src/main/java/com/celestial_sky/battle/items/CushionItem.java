package com.celestial_sky.battle.items;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.ability.ServerAbilityData;
import com.celestial_sky.battle.network.Network;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** 蒲团：右键打坐修炼，斗气回复速度 ×3；打坐后可在面板里入定（再 ×2） */
public class CushionItem extends Item {
    public CushionItem() { super(new Properties().stacksTo(1)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
            CelestialSkyAbilityCapability cap = ServerAbilityData.get(sp);
            if (cap.sitting) {
                cap.sitting = false;
                cap.meditating = false;
                sp.displayClientMessage(Component.literal("§7已起身"), true);
            } else {
                cap.sitting = true;
                cap.meditating = false;
                cap.sitX = sp.getBlockX();
                cap.sitY = sp.getBlockY();
                cap.sitZ = sp.getBlockZ();
                sp.displayClientMessage(Component.literal("§b盘膝打坐，斗气回复 ×3"), true);
            }
            ServerAbilityData.save(sp);
            Network.syncTo(sp);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.the_battle_of_the_celestial_sky.cushion");
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("右键坐在蒲团上打坐（修炼速度 ×3）").withStyle(net.minecraft.ChatFormatting.GOLD));
        tooltip.add(Component.literal("打坐状态下可在面板（G）中入定，速度再 ×2（寿元消耗 ×5）").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
