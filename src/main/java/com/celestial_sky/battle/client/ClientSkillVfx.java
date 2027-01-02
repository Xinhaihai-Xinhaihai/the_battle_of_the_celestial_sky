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
import java.util.Random;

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
    private static final List<SwordEffect> SWORDS = new ArrayList<>();

    /** 万剑归宗：一把从身后穿出的铁剑，沿释放方向飞掠而出 */
    public static class SwordEffect {
        private final Vec3 start;
        private final Vec3 direction;
        private final Vec3 side;
        private final Vec3 up;
        private final float distance;
        private final int delay;
        private final int duration;
        private final float scale;
        public int age = 0;

        public SwordEffect(Vec3 start, Vec3 direction, Vec3 side, Vec3 up, float distance, int delay, int duration, float scale) {
            this.start = start; this.direction = direction; this.side = side; this.up = up;
            this.distance = distance; this.delay = delay; this.duration = duration; this.scale = scale;
        }
    }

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

    /** 万剑归宗专用：生成一串从身后飞到身前的铁剑 */
    private static void spawnWanJian(Vec3 origin, Vec3 look, float charge) {
        Vec3 direction = look.normalize();
        if (direction.lengthSqr() < 1.0e-5) direction = new Vec3(0, 0, -1);
        Vec3 worldUp = Math.abs(direction.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 side = direction.cross(worldUp).normalize();
        Vec3 up = side.cross(direction).normalize();
        int count = 10 + Math.round(charge * 6f); // 基础 10 把，满蓄力 16 把
        float distance = 12.0f + charge * 4.0f;
        Random random = new Random(System.nanoTime());
        for (int i = 0; i < count; i++) {
            float offset = count == 1 ? 0f : ((float) i / (count - 1) - 0.5f);
            float lateral = offset * (3.2f + charge * 1.6f) + (random.nextFloat() - 0.5f) * 0.35f;
            float vertical = (random.nextFloat() - 0.5f) * 1.7f + Math.abs(offset) * 0.8f;
            float back = 2.0f + random.nextFloat() * 1.6f;
            Vec3 start = origin.add(direction.scale(-back)).add(side.scale(lateral)).add(up.scale(vertical));
            int delay = i % 5; // 分批错开，形成剑潮
            int duration = 11 + (int) (charge * 4);
            float scale = 0.75f + random.nextFloat() * 0.35f + charge * 0.15f;
            SWORDS.add(new SwordEffect(start, direction, side, up, distance, delay, duration, scale));
        }
        // 给一点金色剑意，衬托整段剑潮
        ACTIVE.add(new Effect(vfx("gold_slash"), origin.add(direction.scale(1.2)), 1.0f + charge * 0.8f, 10, 0.02f));
    }

    /** 服务端广播后：客户端生成一条特效 */
    public static void spawn(String skillKey, double x, double y, double z, float charge) {
        spawn(skillKey, x, y, z, charge, new Vec3(0, 0, -1));
    }

    /** 服务端广播后：客户端按释放朝向生成特效 */
    public static void spawn(String skillKey, double x, double y, double z, float charge, Vec3 look) {
        Skill s = Skills.get(skillKey);
        if (s == null) return;
        Vec3 origin = new Vec3(x, y, z);
        if ("wan_jian_gui_zong".equals(skillKey)) {
            spawnWanJian(origin, look, charge);
            return;
        }
        ResourceLocation tex = attrTexture(s);
        float scale = 1.6f + charge * 1.4f;
        int duration = 14 + (int) (charge * 10);
        ACTIVE.add(new Effect(tex, origin, scale, duration, 0.12f + charge * 0.1f));
    }

    /** 客户端 tick：推进动画、移除过期 */
    public static void tick() {
        if (ACTIVE.isEmpty() && SWORDS.isEmpty()) return;
        Iterator<Effect> it = ACTIVE.iterator();
        while (it.hasNext()) {
            Effect e = it.next();
            e.age++;
            e.rot += e.spin;
            if (e.age >= e.duration) it.remove();
        }
        Iterator<SwordEffect> si = SWORDS.iterator();
        while (si.hasNext()) {
            SwordEffect e = si.next();
            e.age++;
            if (e.age >= e.delay + e.duration) si.remove();
        }
    }

    /** 清空（退出世界时） */
    public static void clear() {
        ACTIVE.clear();
        SWORDS.clear();
    }

    private static void renderSwordEffect(SwordEffect e, PoseStack poseStack, Vec3 cameraPos, float partialTick, Minecraft mc, MultiBufferSource.BufferSource buffer) {
        float t = (e.age + partialTick - e.delay) / (float) e.duration;
        if (t < 0f || t >= 1f) return;
        float eased = 1f - (1f - t) * (1f - t); // ease-out quad
        Vec3 pos = e.start.add(e.direction.scale(e.distance * eased));
        float fade = t < 0.55f ? 1f : 1f - (t - 0.55f) / 0.45f;
        float size = 0.9f * e.scale;
        float swordLength = 1.35f * e.scale;
        float yaw = (float) Math.atan2(-e.direction.x, -e.direction.z);
        float elevation = (float) Math.asin(Math.max(-1f, Math.min(1f, e.direction.y)));
        int alpha = (int) (255 * Math.min(1f, fade * 1.4f));

        poseStack.pushPose();
        poseStack.translate(pos.x - cameraPos.x, pos.y - cameraPos.y, pos.z - cameraPos.z);
        poseStack.mulPose(Axis.YP.rotation(yaw));
        poseStack.mulPose(Axis.XP.rotation(elevation - (float) Math.PI / 2f));

        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(vfx("iron_sword")));
        Matrix4f mat = poseStack.last().pose();
        Matrix3f nrm = poseStack.last().normal();
        float w = size / 2f, h = swordLength / 2f;
        // 主平面
        vc.vertex(mat, -w, -h, 0).color(255, 255, 255, alpha).uv(0, 1).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        vc.vertex(mat, w, -h, 0).color(255, 255, 255, alpha).uv(1, 1).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        vc.vertex(mat, w, h, 0).color(255, 255, 255, alpha).uv(1, 0).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        vc.vertex(mat, -w, h, 0).color(255, 255, 255, alpha).uv(0, 0).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        // 90° 交叉平面，背面/侧面依旧清楚
        poseStack.mulPose(Axis.YP.rotation((float) Math.PI / 2f));
        vc = buffer.getBuffer(RenderType.entityTranslucent(vfx("iron_sword")));
        mat = poseStack.last().pose();
        nrm = poseStack.last().normal();
        vc.vertex(mat, -w, -h, 0).color(255, 255, 255, alpha).uv(0, 1).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        vc.vertex(mat, w, -h, 0).color(255, 255, 255, alpha).uv(1, 1).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        vc.vertex(mat, w, h, 0).color(255, 255, 255, alpha).uv(1, 0).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        vc.vertex(mat, -w, h, 0).color(255, 255, 255, alpha).uv(0, 0).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        poseStack.popPose();
    }

    /** 在三维场景里渲染所有特效（相机朝向的公告板） */
    public static void render(PoseStack poseStack, Vec3 cameraPos, float partialTick) {
        if (ACTIVE.isEmpty() && SWORDS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        for (SwordEffect e : SWORDS) {
            renderSwordEffect(e, poseStack, cameraPos, partialTick, mc, buffer);
        }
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
