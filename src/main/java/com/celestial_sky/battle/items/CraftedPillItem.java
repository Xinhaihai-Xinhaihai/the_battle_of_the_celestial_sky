package com.celestial_sky.battle.items;

import com.celestial_sky.battle.ability.AlchemyManager;
import com.celestial_sky.battle.ability.ServerAbilityData;
import com.celestial_sky.battle.registry.PillDefs;
import com.celestial_sky.battle.registry.PillRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 炼丹丹药（2027-01-02 新增）：可服用的炼药产物，带品阶与效果。
 * 服务端权威：服用时校验冷却与抗药性，效果按品阶与效果类型计算。
 */
public class CraftedPillItem extends Item {

    public final String recipeId;
    public final String displayName;
    public final int tier;
    public final String effectDesc;

    public CraftedPillItem(String recipeId, String displayName, int tier, String effectDesc, Properties props) {
        super(props);
        this.recipeId = recipeId;
        this.displayName = displayName;
        this.tier = tier;
        this.effectDesc = effectDesc;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(displayName);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§7品阶 §f" + (tier >= 10 ? "帝品" : tier + "品")).withStyle(net.minecraft.ChatFormatting.GRAY));
        tooltip.add(Component.literal("§d" + effectDesc).withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
        PillDefs.PillDef def = PillDefs.byId(recipeId);
        if (def != null && !def.unlocked()) {
            tooltip.add(Component.literal("§8丹方失传（原著仅提及）").withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            float factor = AlchemyManager.takePill(sp, recipeId);
            if (factor <= 0f) {
                return InteractionResultHolder.fail(stack);
            }
            PillDefs.PillDef def = PillDefs.byId(recipeId);
            if (def != null) applyEffect(sp, def, factor);
            if (!player.isCreative()) stack.shrink(1);
            sp.displayClientMessage(Component.literal("§a服用 " + displayName + "（效果×" + String.format("%.2f", factor) + "）"), false);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** 按效果类型生效（服务端） */
    private void applyEffect(ServerPlayer sp, PillDefs.PillDef def, float factor) {
        var cap = ServerAbilityData.get(sp);
        float mag = def.magnitude() * factor;
        switch (def.effect()) {
            case HEAL -> sp.heal(mag);
            case CHI -> cap.chi = Math.min(cap.maxChi, cap.chi + mag);
            case ATTACK -> addMod(sp, Attributes.ATTACK_DAMAGE, "pill_atk", mag * 2f);
            case DEFENSE -> addMod(sp, Attributes.ARMOR, "pill_def", mag * 3f);
            case SPEED -> addMod(sp, Attributes.MOVEMENT_SPEED, "pill_spd", 0.02f * mag);
            case BREAKTHROUGH -> {
                if (cap.realmStage < cap.realm.stageCap()) {
                    cap.realmStage++;
                    sp.displayClientMessage(Component.literal("§d" + displayName + "生效：境界提升一星"), false);
                } else {
                    sp.displayClientMessage(Component.literal("§7当前境界已满星，需走正常突破"), false);
                }
            }
            case CURE -> {
                List<net.minecraft.world.effect.MobEffect> toRemove = new ArrayList<>();
                for (MobEffectInstance e : sp.getActiveEffects()) {
                    if (!e.getEffect().isBeneficial()) toRemove.add(e.getEffect());
                }
                for (var m : toRemove) sp.removeEffect(m);
                sp.displayClientMessage(Component.literal("§d" + displayName + "生效：清除负面状态"), false);
            }
            case SOUL -> {
                cap.soulProgress = Math.min(100f, cap.soulProgress + mag);
                sp.displayClientMessage(Component.literal("§d灵魂温养：进度 " + (int) cap.soulProgress + "/100"), false);
            }
            case LIFE -> {
                cap.lifespanYears += mag;
                sp.displayClientMessage(Component.literal("§d寿元 +" + (int) mag + " 年"), false);
            }
            case BODY -> {
                cap.bodyStrength += mag * 0.5f;
                sp.displayClientMessage(Component.literal("§d体魄增强"), false);
            }
            case FULL -> {
                sp.heal(sp.getMaxHealth());
                cap.chi = cap.maxChi;
                sp.displayClientMessage(Component.literal("§d" + displayName + "生效：气血斗气尽复"), false);
            }
        }
        ServerAbilityData.save(sp);
    }

    private static void addMod(ServerPlayer sp, net.minecraft.world.entity.ai.attributes.Attribute attr,
                               String name, float amount) {
        AttributeInstance inst = sp.getAttribute(attr);
        if (inst == null) return;
        UUID id = UUID.nameUUIDFromBytes(("celestial_pill_" + name).getBytes());
        inst.removeModifier(id);
        inst.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                id, "pill_" + name, amount, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
    }
}
