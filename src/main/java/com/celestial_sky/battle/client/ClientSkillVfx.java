package com.celestial_sky.battle.client;

import com.celestial_sky.battle.TheBattleOfTheCelestialSky;
import com.celestial_sky.battle.registry.Skill;
import com.celestial_sky.battle.registry.Skills;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 斗技特效模型（客户端）：释放时在三维空间生成一张带贴图的特效模型（公告板），
 * 逐帧缩放淡出，像技能特效模型一样在场景里展示。
 */
public class ClientSkillVfx {

    /** 一条正在播放的特效 */
    public static class Effect {
        public final ResourceLocation texture;
        public final Vec3 pos;
        public final float scale;
        public final int duration;
        public int age = 0;
        public float rot;
        public float spin;

        public Effect(ResourceLocation texture, Vec3 pos, float scale, int duration, float spin) {
            this.texture = texture;
            this.pos = pos;
            this.scale = scale;
            this.duration = duration;
            this.spin = spin;
        }
    }

    private static final List<Effect> ACTIVE = new ArrayList<>();

    /** 属性 → 默认特效贴图 */
    private static ResourceLocation attrTexture(Skill s) {
        // 代表性斗技单独用专属模型
        if ("flame_lotus_fury".equals(s.key)) return vfx("lotus_burst");
        if ("mystic_ice_dragon_soar".equals(s.key)) return vfx("ice_dragon_ai");
        return switch (s.attr) {
            case FIRE -> vfx("fire_explosion_burst");
            case ICE -> vfx("ice_crystal_burst");
            case WATER -> vfx("water_mirror_shield");
            case EARTH -> vfx("earth_quake");
            case WIND -> vfx("wind_slash_burst");
            case WOOD -> vfx("wood_burst");
            case THUNDER -> vfx("thunder_burst");
            case GOLD -> vfx("gold_slash");
            case BEAST -> vfx("beast_claw");
            default -> vfx("none_mystic");
        };
    }

    private static ResourceLocation vfx(String name) {
        return new ResourceLocation(TheBattleOfTheCelestialSky.MOD_ID, "textures/vfx/" + name + ".png");
    }

    /** 服务端广播后：客户端生成一条特效 */
    public static void spawn(String skillKey, double x, double y, double z, float charge) {
        Skill s = Skills.get(skillKey);
        if (s == null) return;
        ResourceLocation tex = attrTexture(s);
        float scale = 1.6f + charge * 1.4f;
        int duration = 14 + (int) (charge * 10);
        ACTIVE.add(new Effect(tex, new Vec3(x, y, z), scale, duration, 0.12f + charge * 0.1f));
    }

    /** 客户端 tick：推进动画、移除过期 */
    public static void tick() {
        if (ACTIVE.isEmpty()) return;
        Iterator<Effect> it = ACTIVE.iterator();
        while (it.hasNext()) {
            Effect e = it.next();
            e.age++;
            e.rot += e.spin;
            if (e.age >= e.duration) it.remove();
        }
    }

    /** 清空（退出世界时） */
    public static void clear() {
        ACTIVE.clear();
    }

    /** 在三维场景里渲染所有特效（相机朝向的公告板） */
    public static void render(PoseStack poseStack, Vec3 cameraPos, float partialTick) {
        if (ACTIVE.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        for (Effect e : ACTIVE) {
            float t = (e.age + partialTick) / e.duration;
            float fade = 1f - t;
            float grow = 1f + t * 0.9f;
            float size = e.scale * grow;

            poseStack.pushPose();
            poseStack.translate(e.pos.x - cameraPos.x, e.pos.y - cameraPos.y, e.pos.z - cameraPos.z);
            // 面向相机 + 自身旋转
            poseStack.mulPose(mc.gameRenderer.getMainCamera().rotation());
            poseStack.mulPose(Axis.ZP.rotation(e.rot));

            VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(e.texture));
            Matrix4f mat = poseStack.last().pose();
            Matrix3f nrm = poseStack.last().normal();
            float h = size / 2f;
            int alpha = (int) (255 * Math.min(1f, fade * 1.6f));

            vc.vertex(mat, -h, -h, 0).color(255, 255, 255, alpha).uv(0, 1).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
            vc.vertex(mat, h, -h, 0).color(255, 255, 255, alpha).uv(1, 1).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
            vc.vertex(mat, h, h, 0).color(255, 255, 255, alpha).uv(1, 0).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
            vc.vertex(mat, -h, h, 0).color(255, 255, 255, alpha).uv(0, 0).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();

            poseStack.popPose();
        }
        buffer.endBatch();
    }
}
