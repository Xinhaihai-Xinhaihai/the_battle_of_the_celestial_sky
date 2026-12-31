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

/** 流派玉简：右键循环切换流派（器道/阵道/丹道/御兽/炼魂） */
public class SchoolChoiceItem extends Item {
    private static final String[] SCHOOLS = { "无", "器道", "阵道", "丹道", "御兽", "炼魂" };

    public SchoolChoiceItem() { super(new Properties().stacksTo(1)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            var cap = ServerAbilityData.get(sp);
            int idx = 0;
            for (int i = 0; i < SCHOOLS.length; i++) if (SCHOOLS[i].equals(cap.sectSchool)) idx = i;
            idx = (idx + 1) % SCHOOLS.length;
            cap.sectSchool = SCHOOLS[idx];
            ServerAbilityData.save(sp);
            Network.syncTo(sp);
            sp.displayClientMessage(Component.literal("§b已加入流派：§e" + cap.sectSchool), true);
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    @Override
    public Component getName(ItemStack stack) { return Component.literal("流派玉简"); }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("右键循环选择流派：器道 / 阵道 / 丹道 / 御兽 / 炼魂").withStyle(ChatFormatting.GOLD));
    }
}
