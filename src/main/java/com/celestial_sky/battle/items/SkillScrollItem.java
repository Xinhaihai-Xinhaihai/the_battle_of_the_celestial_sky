package com.celestial_sky.battle.items;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.ability.ServerAbilityData;
import com.celestial_sky.battle.network.Network;
import com.celestial_sky.battle.registry.Skill;
import com.celestial_sky.battle.registry.Skills;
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

/** 功法卷轴：使用即给玩家学习对应功法/斗技 */
public class SkillScrollItem extends Item {
    private final String skillKey;

    public SkillScrollItem(String skillKey) {
        super(new Properties().stacksTo(1));
        this.skillKey = skillKey;
    }

    public String skillKey() { return skillKey; }

    public Skill skill() { return Skills.get(skillKey); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Skill s = skill();
        if (s == null) return InteractionResultHolder.pass(stack);
        if (level.isClientSide) return InteractionResultHolder.success(stack);

        if (player instanceof ServerPlayer sp) {
            CelestialSkyAbilityCapability cap = ServerAbilityData.get(sp);
            if (cap.has(s)) {
                sp.displayClientMessage(Component.literal("§7已经学会 " + s.displayName + " 了"), true);
                return InteractionResultHolder.pass(stack);
            }
            cap.learn(s);
            ServerAbilityData.save(sp);
            Network.syncTo(sp);
            sp.displayClientMessage(Component.literal("§b学会了 " + s.displayName + " §7[" + s.attr.title() + "·" + s.rank.title() + "]"), false);
            if (!sp.getAbilities().instabuild) stack.shrink(1);
            // 首次学会的主动斗技自动塞进空槽位，省得手动配
            if (!s.isPassive()) {
                for (int i = 0; i < CelestialSkyAbilityCapability.SLOTS; i++) {
                    if (cap.equipped[i] == null) {
                        cap.equip(i, s.key);
                        ServerAbilityData.save(sp);
                        Network.syncTo(sp);
                        break;
                    }
                }
            }
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.the_battle_of_the_celestial_sky.scroll_" + skillKey);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        Skill s = skill();
        if (s == null) return;
        tooltip.add(Component.literal(s.attr.title() + " · " + s.rank.title() + " · " + (s.isPassive() ? "功法" : "斗技"))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal(s.description).withStyle(ChatFormatting.GRAY));
    }
}
