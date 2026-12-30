package com.celestial_sky.battle.items;

import com.celestial_sky.battle.registry.Attr;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** 属性丹药：对应属性的斗气突破时需要服用（修行路线） */
public class PillItem extends Item {
    public final Attr attr;
    public PillItem(Attr attr) {
        super(new Properties().stacksTo(64));
        this.attr = attr;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(attr.title() + "元丹");
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§6" + attr.title() + "属性修士突破境界时需服用").withStyle(ChatFormatting.GOLD));
    }
}
