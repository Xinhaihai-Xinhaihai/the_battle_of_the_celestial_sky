package com.celestial_sky.battle.items;

import com.celestial_sky.battle.ability.ServerAbilityData;
import com.celestial_sky.battle.network.Network;
import net.minecraft.ChatFormatting;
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

/** 宗门令：右键派遣宗门弟子下副本搜寻资源（有翻车概率） */
public class SectTokenItem extends Item {
    public SectTokenItem() { super(new Properties().stacksTo(1)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            var cap = ServerAbilityData.get(sp);
            sp.displayClientMessage(Component.literal("§b宗门贡献：§e" + cap.sectContribution), true);
            com.celestial_sky.battle.ability.SectMission.run(sp);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.the_battle_of_the_celestial_sky.sect_token");
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("右键派遣弟子下副本搜集资源").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("修为越高越安全，失败会翻车").withStyle(ChatFormatting.GRAY));
    }
}
