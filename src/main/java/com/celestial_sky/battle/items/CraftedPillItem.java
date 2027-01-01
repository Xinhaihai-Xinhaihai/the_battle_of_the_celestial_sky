package com.celestial_sky.battle.items;

import com.celestial_sky.battle.ability.AlchemyManager;
import com.celestial_sky.battle.ability.ServerAbilityData;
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

/**
 * 炼丹丹药（2027-01-02 新增）：可服用的炼药产物，带品阶与效果。
 * 服务端权威：服用时校验冷却与抗药性，效果按品阶计算。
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
        tooltip.add(Component.literal("§7品阶 §f" + tier + "品").withStyle(net.minecraft.ChatFormatting.GRAY));
        tooltip.add(Component.literal("§d" + effectDesc).withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            float factor = AlchemyManager.takePill(sp, recipeId);
            if (factor <= 0f) {
                return InteractionResultHolder.fail(stack);
            }
            // 效果：按品阶与抗药性系数给与
            if ("zhixue_dan".equals(recipeId)) {
                sp.heal(4f * factor);
            } else if ("huixue_dan".equals(recipeId)) {
                sp.heal(8f * factor);
            } else if ("zixin_pozhang".equals(recipeId)) {
                var cap = ServerAbilityData.get(sp);
                if (cap.realm.name().equals("DA_DOU_SHI") && cap.realmStage < cap.realm.stageCap()) {
                    cap.realmStage++;
                    ServerAbilityData.save(sp);
                    sp.displayClientMessage(Component.literal("§d紫心破障丹生效：大斗师提升一星"), false);
                }
            }
            if (!player.isCreative()) stack.shrink(1);
            sp.displayClientMessage(Component.literal("§a服用 " + displayName + "（效果×" + String.format("%.2f", factor) + "）"), false);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
