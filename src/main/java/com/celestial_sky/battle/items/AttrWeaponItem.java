package com.celestial_sky.battle.items;

import com.celestial_sky.battle.ability.ServerAbilityData;
import com.celestial_sky.battle.registry.Attr;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

import javax.annotation.Nullable;
import java.util.List;

/** 属性专属武器：持有者斗气属性匹配时威力 ×1.5 并附加属性效果，不匹配则威力衰减 */
public class AttrWeaponItem extends SwordItem {
    public final Attr attr;

    public AttrWeaponItem(Tier tier, int damage, float speed, Attr attr) {
        super(tier, damage, speed, new Properties());
        this.attr = attr;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof ServerPlayer sp) {
            var cap = ServerAbilityData.get(sp);
            boolean matched = cap.cultivationAttr == attr;
            float mul = matched ? 1.5f : 0.6f;
            target.hurt(sp.damageSources().mobAttack(sp), 1.0f * mul);
            switch (attr) {
                case FIRE -> target.setSecondsOnFire(matched ? 4 : 1);
                case ICE, WATER -> {
                    target.setDeltaMovement(target.getDeltaMovement().multiply(0.5, 1, 0.5));
                }
                case THUNDER -> target.hurt(sp.damageSources().lightningBolt(), matched ? 4f : 1f);
                case WIND -> target.push(0, matched ? 0.6 : 0.2, 0);
                case EARTH -> target.setDeltaMovement(0, -0.5, 0);
                case WOOD -> {
                    if (matched) sp.heal(2.0f);
                }
                case GOLD -> target.hurt(sp.damageSources().mobAttack(sp), matched ? 3f : 1f);
                case BEAST -> sp.getFoodData().eat(2, 0.2f);
                default -> {}
            }
            if (matched) {
                sp.displayClientMessage(Component.literal("§a同属性共鸣！"), true);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§6" + attr.title() + "属性专属武器"));
        tooltip.add(Component.literal("§a同属性修士威力 ×1.5 并附加属性效果"));
        tooltip.add(Component.literal("§c属性不符威力衰减"));
    }
}
