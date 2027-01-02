package com.celestial_sky.battle.client;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;

/** 客户端本地缓存的技能状态（服务端 AbilityStatePacket 同步过来） */
import net.minecraft.world.phys.Vec3;

public class ClientAbilityData {
    public static final CelestialSkyAbilityCapability CAP = new CelestialSkyAbilityCapability();
    /** 当前选中的斗技槽（V 切换的就是这个） */
    public static int selectedSlot = 0;
    /** 是否正按住 V 显示轮盘 */
    public static boolean wheelOpen = false;
    /** 轮盘当前页（1 开始） */
    public static int wheelPage = 1;
    /** 鼠标滚轮累计偏移（用于翻页） */
    public static double wheelScroll = 0;
    /** 轮盘打开时刻（ms），用于 100ms 防误触阈值 */
    public static long wheelOpenTime = 0;

    /** 是否已选过身份（没初始化时快捷键不生效） */
    public static boolean identityReady() {
        return CAP != null && CAP.identityChosen;
    }

    /** 打开轮盘时释放鼠标，避免镜头跟着鼠标转 */
    public static void releaseMouseForWheel(Minecraft mc) {
        if (mc.mouseHandler.isMouseGrabbed()) mc.mouseHandler.releaseMouse();
    }

    /** 关闭轮盘时重新抓回鼠标 */
    public static void grabMouseAfterWheel(Minecraft mc) {
        if (!mc.mouseHandler.isMouseGrabbed()) mc.mouseHandler.grabMouse();
    }
    /** 蓄力中已累积的 tick（客户端本地） */
    public static int chargingTicks = 0;
    /** 蓄力已释放（等待松开） */
    public static boolean chargeReleased = false;
    /** 蓄力开始的一圈围人剑是否已经放出来（客户端本地，避免重复） */
    public static boolean chargeRingSent = false;

    /** 客户端包序号：每次发状态变更包自增，服务端丢弃过期包（2026-12-31） */
    private static int seq = 0;
    public static int nextSeq() { return ++seq; }

    public static void apply(CompoundTag tag) {
        if (tag == null) return;
        CAP.load(tag);
    }

    /** 收到服务端广播的斗技特效包 */
    public static void onVfx(com.celestial_sky.battle.network.Network.VfxPacket msg) {
        Vec3 origin = new Vec3(msg.x, msg.y, msg.z);
        Vec3 aim = new Vec3(msg.aimX, msg.aimY, msg.aimZ);
        ClientSkillVfx.spawn(msg.skillKey, origin, aim, msg.charge, msg.ring);
    }
}
