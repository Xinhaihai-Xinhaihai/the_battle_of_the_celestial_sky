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

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * 斗技特效模型（客户端）：在三维空间生成带贴图的特效模型。
 * 万剑归宗：蓄力开始时一圈铁剑围住人物，蓄力期间不断有铁剑朝准心飞掠，松手后一次性成潮。
 */
public class ClientSkillVfx {

    /** 一条正在播放的公告板特效 */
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

    /** 一把飞行的铁剑 */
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

    /** 围在人物身边转圈的一圈铁剑 */
    public static class RingSword {
        public final Vec3 center;
        public final int count;
        public final float radius;
        public final int duration;
        public final float spin;
        public int age = 0;

        public RingSword(Vec3 center, int count, float radius, int duration, float spin) {
            this.center = center; this.count = count; this.radius = radius; this.duration = duration; this.spin = spin;
        }
    }

    private static final List<Effect> ACTIVE = new ArrayList<>();
    private static final List<SwordEffect> SWORDS = new ArrayList<>();
    private static final List<RingSword> RINGS = new ArrayList<>();

    /** 属性 → 默认特效贴图 */
    private static ResourceLocation attrTexture(Skill s) {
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

    /** 万剑归宗：ring=true 时生成一圈围人铁剑；否则生成一拨朝准心飞去的铁剑，
     * charge 越大剑越多、飞得越远。
     */
    public static void spawnWanJian(Vec3 origin, Vec3 aim, float charge, boolean ring) {
        Vec3 direction = aim.subtract(origin);
        if (direction.lengthSqr() < 1.0e-5) direction = new Vec3(0, 0, -1);
        direction = direction.normalize();
        float targetDist = (float) Math.max(4.0, origin.distanceTo(aim));
        Vec3 worldUp = Math.abs(direction.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 side = direction.cross(worldUp).normalize();
        Vec3 up = side.cross(direction).normalize();
        Random random = new Random(System.nanoTime());

        if (ring) {
            int n = 16;
            RINGS.add(new RingSword(origin.add(0, 0.6, 0), n, 1.7f, 300, 0.03f));
            ACTIVE.add(new Effect(vfx("gold_slash"), origin.add(0, 1.0, 0), 1.0f, 12, 0.03f));
            return;
        }

        int count = 3 + Math.round(charge * 5f);             // 3 → 8 把，随蓄力变多
        for (int i = 0; i < count; i++) {
            float offset = count == 1 ? 0f : ((float) i / (count - 1) - 0.5f);
            float lateral = offset * (2.6f + charge * 2.4f) + (random.nextFloat() - 0.5f) * 0.3f;
            float vertical = (random.nextFloat() - 0.5f) * 1.2f;
            float back = 1.2f + random.nextFloat() * 1.4f;
            Vec3 start = origin.add(direction.scale(-back)).add(side.scale(lateral)).add(up.scale(vertical));
            int delay = i % 3;
            int duration = 10 + (int) (charge * 6);
            float scale = 0.7f + random.nextFloat() * 0.3f + charge * 0.2f;
            SWORDS.add(new SwordEffect(start, direction, side, up, targetDist, delay, duration, scale));
        }
    }

    /** 佛怒火莲：蓄力期间掌心火旋涡 + 外环火莲；命中后由服务端 VfxPacket 再次触发 lotus_burst 爆炸图。 */
    public static void spawnFlameLotusCharge(Vec3 origin, Vec3 aim, float charge, boolean ring) {
        if (ring) {
            // 蓄力开始：掌心一圈火莲
            ACTIVE.add(new Effect(vfx("lotus_burst"), origin.add(0, 1.0, 0), 1.1f + charge * 0.5f, 14, 0.05f));
            return;
        }
        // 蓄力期间：周期性补粒子，越多越密
        int count = 3 + Math.round(charge * 4f);
        for (int i = 0; i < count; i++) {
            ACTIVE.add(new Effect(vfx("fire_explosion_burst"), origin.add(0, 0.9 + i * 0.08, 0), 0.8f + charge * 0.5f, 10, 0.08f + charge * 0.05f));
        }
    }

    /** 服务端广播后：客户端生成一条特效（旧签名兼容） */
    public static void spawn(String skillKey, double x, double y, double z, float charge) {
        spawn(skillKey, new Vec3(x, y, z), new Vec3(x, y, z + 8), charge, false);
    }

    /** 服务端广播后：按瞄准点生成特效 */
    public static void spawn(String skillKey, Vec3 origin, Vec3 aim, float charge, boolean ring) {
        Skill s = Skills.get(skillKey);
        if (s == null) return;
        if ("wan_jian_gui_zong".equals(skillKey)) {
            spawnWanJian(origin, aim, charge, ring);
            return;
        }
        ResourceLocation tex = attrTexture(s);
        float scale = 1.6f + charge * 1.4f;
        int duration = 14 + (int) (charge * 10);
        ACTIVE.add(new Effect(tex, origin, scale, duration, 0.12f + charge * 0.1f));
    }

    /** 客户端 tick：推进动画、移除过期 */
    public static void tick() {
        if (ACTIVE.isEmpty() && SWORDS.isEmpty() && RINGS.isEmpty()) return;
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
        Iterator<RingSword> ri = RINGS.iterator();
        while (ri.hasNext()) {
            RingSword r = ri.next();
            r.age++;
            if (r.age >= r.duration) ri.remove();
        }
    }

    /** 清空（退出世界时） */
    public static void clear() {
        ACTIVE.clear();
        SWORDS.clear();
        RINGS.clear();
    }

    /** 画一把朝指定方向飞行的铁剑（两个交叉平面，侧看也清楚） */
    private static void drawSword(PoseStack poseStack, MultiBufferSource.BufferSource buffer, Vec3 pos, Vec3 direction, float scale, int alpha, Vec3 cameraPos) {
        float size = 0.9f * scale;
        float swordLength = 1.35f * scale;
        float yaw = (float) Math.atan2(-direction.x, -direction.z);
        float elevation = (float) Math.asin(Math.max(-1f, Math.min(1f, direction.y)));

        poseStack.pushPose();
        poseStack.translate(pos.x - cameraPos.x, pos.y - cameraPos.y, pos.z - cameraPos.z);
        poseStack.mulPose(Axis.YP.rotation(yaw));
        poseStack.mulPose(Axis.XP.rotation(elevation - (float) Math.PI / 2f));

        Matrix4f mat = poseStack.last().pose();
        Matrix3f nrm = poseStack.last().normal();
        float w = size / 2f, h = swordLength / 2f;
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(vfx("iron_sword")));
        vc.vertex(mat, -w, -h, 0).color(255, 255, 255, alpha).uv(0, 1).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        vc.vertex(mat, w, -h, 0).color(255, 255, 255, alpha).uv(1, 1).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        vc.vertex(mat, w, h, 0).color(255, 255, 255, alpha).uv(1, 0).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        vc.vertex(mat, -w, h, 0).color(255, 255, 255, alpha).uv(0, 0).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(pos.x - cameraPos.x, pos.y - cameraPos.y, pos.z - cameraPos.z);
        poseStack.mulPose(Axis.YP.rotation(yaw));
        poseStack.mulPose(Axis.XP.rotation(elevation - (float) Math.PI / 2f));
        poseStack.mulPose(Axis.YP.rotation((float) Math.PI / 2f));
        mat = poseStack.last().pose();
        nrm = poseStack.last().normal();
        vc = buffer.getBuffer(RenderType.entityTranslucent(vfx("iron_sword")));
        vc.vertex(mat, -w, -h, 0).color(255, 255, 255, alpha).uv(0, 1).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        vc.vertex(mat, w, -h, 0).color(255, 255, 255, alpha).uv(1, 1).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        vc.vertex(mat, w, h, 0).color(255, 255, 255, alpha).uv(1, 0).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        vc.vertex(mat, -w, h, 0).color(255, 255, 255, alpha).uv(0, 0).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        poseStack.popPose();
    }

    private static void renderSwordEffect(SwordEffect e, PoseStack poseStack, Vec3 cameraPos, float partialTick, Minecraft mc, MultiBufferSource.BufferSource buffer) {
        float t = (e.age + partialTick - e.delay) / (float) e.duration;
        if (t < 0f || t >= 1f) return;
        float eased = 1f - (1f - t) * (1f - t);
        Vec3 pos = e.start.add(e.direction.scale(e.distance * eased));
        float fade = t < 0.6f ? 1f : 1f - (t - 0.6f) / 0.4f;
        int alpha = (int) (255 * Math.min(1f, fade * 1.4f));
        drawSword(poseStack, buffer, pos, e.direction.scale(-1), e.scale, alpha, cameraPos);
    }

    /** 环绕人物的一圈铁剑：竖直朝上，缓慢绕人物转 */
    private static void renderRing(RingSword r, PoseStack poseStack, Vec3 cameraPos, float partialTick, Minecraft mc, MultiBufferSource.BufferSource buffer) {
        float fade = 1f;
        if (r.age > r.duration - 20) fade = Math.max(0f, (r.duration - r.age) / 20f);
        int alpha = (int) (255 * fade);
        float progress = (r.age + partialTick) * r.spin;
        Vec3 up = new Vec3(0, 1, 0);
        for (int i = 0; i < r.count; i++) {
            double angle = progress + (Math.PI * 2 * i) / r.count;
            Vec3 pos = r.center.add(Math.cos(angle) * r.radius, 0.0, Math.sin(angle) * r.radius);
            drawSword(poseStack, buffer, pos, up.scale(-1), 0.9f, alpha, cameraPos);
        }
    }

    /** 在三维场景里渲染所有特效 */
    public static void render(PoseStack poseStack, Vec3 cameraPos, float partialTick) {
        if (ACTIVE.isEmpty() && SWORDS.isEmpty() && RINGS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        for (RingSword r : RINGS) {
            renderRing(r, poseStack, cameraPos, partialTick, mc, buffer);
        }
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
