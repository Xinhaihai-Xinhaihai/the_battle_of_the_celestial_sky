package com.celestial_sky.battle.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** 药草/素材类物品（2027-01-02 新增）：原著炼丹药材，显示中文名与登记名。 */
public class HerbItem extends Item {
    private final String displayName;
    private final String tip;

    public HerbItem(String displayName, String tip) {
        super(new Properties());
        this.displayName = displayName;
        this.tip = tip;
    }

    public HerbItem(String displayName) {
        this(displayName, "炼丹药材");
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(displayName);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§7" + tip).withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
