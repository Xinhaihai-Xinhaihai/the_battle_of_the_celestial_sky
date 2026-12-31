package com.celestial_sky.battle.items;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.ability.ServerAbilityData;
import com.celestial_sky.battle.network.Network;
import com.celestial_sky.battle.registry.IdentityData;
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

/** 轮回罗盘：右键打开身份选择界面（性别 / 出身 / 天赋 / 斗气属性，可随机） */
public class IdentityCompassItem extends Item {
    public IdentityCompassItem() { super(new Properties().stacksTo(1)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            com.celestial_sky.battle.client.ClientHooks.openIdentityScreen();
            return InteractionResultHolder.success(stack);
        }
        if (player instanceof ServerPlayer sp) {
            CelestialSkyAbilityCapability cap = ServerAbilityData.get(sp);
            sp.displayClientMessage(Component.literal(cap.identityChosen
                    ? "§7你的身份已定：§e" + cap.identityGender + " · " + cap.identityOrigin + " · " + cap.identityTalent + " · " + cap.cultivationAttr.title() + "系"
                    : "§b请选择身份"), true);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.the_battle_of_the_celestial_sky.identity_compass");
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("右键打开轮回罗盘，选择性别 / 出身 / 天赋 / 斗气属性，也可以随机").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("可无限次重选（2026-12-31）").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("可无限次使用，随时更换身份 / 天赋 / 斗气属性").withStyle(ChatFormatting.GRAY));
    }
}
