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
import net.minecraft.world.entity.Entity;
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

    /** 佛怒火莲蓄力：跟随玩家右手托莲（淡蓝莲花，随蓄力变大） */
    public static class LotusCharge {
        public Entity owner;
        public float ratio;
        public int age;
        public LotusCharge(Entity owner, float ratio) { this.owner = owner; this.ratio = ratio; }
    }

    /** 佛怒火莲出手：<100% 推出去直线飞；>100% 双手举过头顶抛出去带弧线 */
    public static class LotusThrow {
        public final Vec3 start;
        public final Vec3 dir;
        public final float charge;
        public final int duration;
        public final boolean throwPose;
        public final float seconds;
        public int age = 0;
        public LotusThrow(Vec3 start, Vec3 dir, float charge, int duration, boolean throwPose, float seconds) {
            this.start = start; this.dir = dir; this.charge = charge;
            this.duration = duration; this.throwPose = throwPose; this.seconds = seconds;
        }
    }

    private static LotusCharge CHARGE = null;
    private static final List<LotusThrow> THROWS = new ArrayList<>();

    private static final List<Effect> ACTIVE = new ArrayList<>();
    private static final List<SwordEffect> SWORDS = new ArrayList<>();
    private static final List<RingSword> RINGS = new ArrayList<>();

    /** 属性 → 默认特效贴图 */
    private static ResourceLocation attrTexture(Skill s) {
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

    /** 佛怒火莲蓄力开始/持续：右手伸出掌心朝上，上方一朵淡蓝色莲花随蓄力变大；到 100% 左手也伸出双手托住 */
    public static void spawnFlameLotusCharge(Vec3 origin, Vec3 aim, float charge, boolean ring) {
        // 兼容旧调用：只做提示，真正的跟随渲染由 setLotusCharge 驱动
    }

    /** 客户端每 tick 调用：更新蓄力莲花（owner=玩家） */
    public static void setLotusCharge(Entity owner, float ratio) {
        if (CHARGE == null || CHARGE.owner != owner) CHARGE = new LotusCharge(owner, ratio);
        else CHARGE.ratio = ratio;
    }

    /** 停止蓄力莲花（松手/切技能/退出） */
    public static void clearLotusCharge(Entity owner) {
        if (CHARGE != null && (owner == null || CHARGE.owner == owner)) CHARGE = null;
    }

    /** 服务端广播：佛怒火莲出手。charge 为蓄力比例（1.0 = 10 秒）。 */
    public static void spawnFlameLotusRelease(Vec3 origin, Vec3 aim, float charge) {
        Vec3 dir = aim.subtract(origin);
        if (dir.lengthSqr() < 1.0e-5) dir = new Vec3(0, 0, -1);
        dir = dir.normalize();
        float seconds = charge * 10f;
        boolean throwPose = seconds >= 3f;
        Vec3 start = origin.add(0, throwPose ? 2.05 : 1.35, 0).add(dir.scale(0.7));
        THROWS.add(new LotusThrow(start, dir, charge, throwPose ? 16 : 10, throwPose, seconds));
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
        if ("flame_lotus_fury".equals(skillKey)) {
            spawnFlameLotusRelease(origin, aim, charge);
            return;
        }
        if ("flame_lotus_detonate".equals(skillKey)) {
            // 命中爆炸：小尺寸火莲闪光，不再用铺满视野的大公告板
            ACTIVE.add(new Effect(vfx("lotus_burst"), origin, 0.9f + charge * 0.4f, 9, 0.15f));
            return;
        }
        ResourceLocation tex = attrTexture(s);
        float scale = 1.6f + charge * 1.4f;
        int duration = 14 + (int) (charge * 10);
        ACTIVE.add(new Effect(tex, origin, scale, duration, 0.12f + charge * 0.1f));
    }

    /** 客户端 tick：推进动画、移除过期 */
    public static void tick() {
        if (CHARGE != null) {
            if (CHARGE.owner == null || !CHARGE.owner.isAlive()) CHARGE = null;
            else CHARGE.age++;
        }
        Iterator<LotusThrow> li = THROWS.iterator();
        while (li.hasNext()) {
            LotusThrow e = li.next();
            e.age++;
            if (e.age >= e.duration) li.remove();
        }
        if (ACTIVE.isEmpty() && SWORDS.isEmpty() && RINGS.isEmpty() && CHARGE == null && THROWS.isEmpty()) return;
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
        CHARGE = null;
        THROWS.clear();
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
        if (ACTIVE.isEmpty() && SWORDS.isEmpty() && RINGS.isEmpty() && CHARGE == null && THROWS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        if (CHARGE != null) renderLotusCharge(poseStack, buffer, cameraPos, partialTick, mc);
        for (LotusThrow e : THROWS) renderLotusThrow(e, poseStack, buffer, cameraPos, partialTick, mc);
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

    /** 公告板绘制一张贴图（屏幕朝向相机） */
    private static void drawBillboard(PoseStack poseStack, MultiBufferSource.BufferSource buffer, Vec3 pos, Vec3 cameraPos,
                                      ResourceLocation tex, float size, float rot, int alpha, Minecraft mc) {
        poseStack.pushPose();
        poseStack.translate(pos.x - cameraPos.x, pos.y - cameraPos.y, pos.z - cameraPos.z);
        poseStack.mulPose(mc.gameRenderer.getMainCamera().rotation());
        poseStack.mulPose(Axis.ZP.rotation(rot));
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(tex));
        Matrix4f mat = poseStack.last().pose();
        Matrix3f nrm = poseStack.last().normal();
        float h = size / 2f;
        vc.vertex(mat, -h, -h, 0).color(255, 255, 255, alpha).uv(0, 1).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        vc.vertex(mat, h, -h, 0).color(255, 255, 255, alpha).uv(1, 1).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        vc.vertex(mat, h, h, 0).color(255, 255, 255, alpha).uv(1, 0).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        vc.vertex(mat, -h, h, 0).color(255, 255, 255, alpha).uv(0, 0).overlayCoords(0, 10).uv2(240).normal(nrm, 0, 0, 1).endVertex();
        poseStack.popPose();
    }

    /** 蓄力中的淡蓝莲花与双手 */
    private static void renderLotusCharge(PoseStack poseStack, MultiBufferSource.BufferSource buffer, Vec3 cameraPos,
                                          float partialTick, Minecraft mc) {
        LotusCharge c = CHARGE;
        if (c == null || c.owner == null) return;
        float ratio = Math.max(0f, Math.min(1f, c.ratio));
        Vec3 look = c.owner.getLookAngle();
        Vec3 fwd = new Vec3(look.x, 0, look.z);
        if (fwd.lengthSqr() < 1e-4) fwd = new Vec3(0, 0, -1);
        fwd = fwd.normalize();
        Vec3 right = new Vec3(-fwd.z, 0, fwd.x);
        Vec3 base = c.owner.position();
        float bob = (float) Math.sin(c.age * 0.25) * 0.04f;

        boolean both = ratio >= 0.30f; // 3 秒 = 100% 伤害，此时左手伸出双手托莲
        Vec3 rightHand = base.add(right.scale(0.36)).add(fwd.scale(0.36)).add(0, 1.05, 0);
        Vec3 leftHand = base.add(right.scale(-0.36)).add(fwd.scale(0.36)).add(0, 1.05, 0);
        Vec3 lotusPos = both
                ? base.add(fwd.scale(0.36)).add(0, 1.22 + bob, 0)
                : rightHand.add(0, 0.40 + ratio * 0.20 + bob, 0);
        float lotusSize = 0.42f + ratio * 0.62f;

        int handAlpha = 255;
        drawBillboard(poseStack, buffer, rightHand, cameraPos, vfx("hand_palm"), 0.30f, 0f, handAlpha, mc);
        if (both) drawBillboard(poseStack, buffer, leftHand, cameraPos, vfx("hand_palm"), 0.30f, 0f, handAlpha, mc);
        drawBillboard(poseStack, buffer, lotusPos, cameraPos, vfx("lotus_blue"), lotusSize, c.age * 0.03f, 235, mc);
    }

    /** 出手飞行中的莲花：<100% 直线推出；>100% 举过头顶抛出走弧线 */
    private static void renderLotusThrow(LotusThrow e, PoseStack poseStack, MultiBufferSource.BufferSource buffer,
                                         Vec3 cameraPos, float partialTick, Minecraft mc) {
        float t = (e.age + partialTick) / (float) e.duration;
        if (t < 0f || t >= 1f) return;
        float dist = 6.0f + e.charge * 6.0f;
        Vec3 pos = e.start.add(e.dir.scale(dist * t));
        if (e.throwPose) {
            // 抛物线：先向上抬再落向准心
            double arc = Math.sin(Math.PI * Math.min(1f, t)) * 1.1;
            pos = pos.add(0, arc, 0);
        }
        float fade = t < 0.75f ? 1f : 1f - (t - 0.75f) / 0.25f;
        int alpha = (int) (255 * Math.max(0f, fade));
        float size = 0.55f + e.charge * 0.6f;
        drawBillboard(poseStack, buffer, pos, cameraPos, vfx("lotus_blue"), size, (e.age + partialTick) * 0.25f, alpha, mc);
    }
}
