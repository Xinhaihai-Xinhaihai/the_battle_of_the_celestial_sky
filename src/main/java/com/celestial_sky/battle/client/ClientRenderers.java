package com.celestial_sky.battle.client;

import com.celestial_sky.battle.entity.ModEntityTypes;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 客户端渲染器注册（2027-01-01）：
 * 座位实体 SeatEntity 没有渲染器时 EntityRenderDispatcher 会抛 NullPointerException 崩溃，
 * 这里注册一个无渲染的 NoopRenderer 兜底。
 */
@Mod.EventBusSubscriber(modid = "the_battle_of_the_celestial_sky", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientRenderers {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.SEAT.get(), NoopRenderer::new);
        // 佛怒火莲：投射物本身无模型（粒子+billboard vfx 呈现），这里用 NoopRenderer 兜底避免崩溃
        event.registerEntityRenderer(ModEntityTypes.FLAME_LOTUS.get(), NoopRenderer::new);
    }
}
