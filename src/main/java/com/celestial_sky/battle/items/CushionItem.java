package com.celestial_sky.battle.items;

import com.celestial_sky.battle.registry.ModBlocks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.ChatFormatting;

import java.util.List;

/** 蒲团：放下后可右键坐上去打坐（斗气回复 ×3），打坐时可在面板入定 */
public class CushionItem extends BlockItem {
    public CushionItem() { super(ModBlocks.CUSHION.get(), new Properties().stacksTo(16)); }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.the_battle_of_the_celestial_sky.cushion");
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("放下蒲团，右键坐上去打坐（修炼速度 ×3）").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("打坐状态下可在面板（G）中入定，速度再 ×2（寿元消耗 ×5）").withStyle(ChatFormatting.GRAY));
    }
}
