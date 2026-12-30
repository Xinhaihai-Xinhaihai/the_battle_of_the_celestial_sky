package com.celestial_sky.battle.items;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.ability.ServerAbilityData;
import com.celestial_sky.battle.network.Network;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** 药浴：强化身体机能，30 秒内修炼速度 ×10，并累积身体素质进度 */
public class YaoyuItem extends Item {
    /** 药浴持续时间（tick）= 30 秒 */
    public static final int DURATION = 600;

    public YaoyuItem() { super(new Properties().stacksTo(16)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        if (player instanceof ServerPlayer sp) {
            CelestialSkyAbilityCapability cap = ServerAbilityData.get(sp);
            cap.yaoyuTicks = DURATION;
            boolean up = cap.addBodyExp(2);
            ServerAbilityData.save(sp);
            Network.syncTo(sp);
            sp.displayClientMessage(Component.literal("§b药浴开始：修炼速度 ×10（30秒）"
                    + (up ? " §a身体素质提升至 " + (int) cap.bodyStrength + " 级" : "")), false);
            if (!sp.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.the_battle_of_the_celestial_sky.yaoyu");
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("药浴：强化身体机能，修炼速度 ×10 持续 30 秒").withStyle(net.minecraft.ChatFormatting.AQUA));
        tooltip.add(Component.literal("同时提升身体素质修炼进度").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
