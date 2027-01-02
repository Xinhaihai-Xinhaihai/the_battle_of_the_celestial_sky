package com.celestial_sky.battle.network;

import com.celestial_sky.battle.ability.CelestialSkyAbilityCapability;
import com.celestial_sky.battle.ability.ServerAbilityData;
import com.celestial_sky.battle.ability.SkillEffect;
import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.input.KeyMappings;
import com.celestial_sky.battle.registry.Skill;
import com.celestial_sky.battle.registry.Skills;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

/** 网络通道：客户端 → 服务端（放技能/切换/装配），服务端 → 客户端（同步技能状态） */
public class Network {
    public static final String CHANNEL = "the_battle_of_the_celestial_sky:main";

    private static final String PROTOCOL = "1";
    public static SimpleChannel channel;

    public static void register() {
        channel = NetworkRegistry.newSimpleChannel(
                new ResourceLocation("the_battle_of_the_celestial_sky", "main"),
                () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

        int id = 0;
        channel.registerMessage(id++, CastSkillPacket.class, CastSkillPacket::encode, CastSkillPacket::decode, CastSkillPacket::handle);
        channel.registerMessage(id++, SwitchPacket.class, SwitchPacket::encode, SwitchPacket::decode, SwitchPacket::handle);
        channel.registerMessage(id++, EquipPacket.class, EquipPacket::encode, EquipPacket::decode, EquipPacket::handle);
        channel.registerMessage(id++, TogglePassivePacket.class, TogglePassivePacket::encode, TogglePassivePacket::decode, TogglePassivePacket::handle);
        channel.registerMessage(id++, BreakthroughPacket.class, BreakthroughPacket::encode, BreakthroughPacket::decode, BreakthroughPacket::handle);
        channel.registerMessage(id++, ToggleMeditatePacket.class, ToggleMeditatePacket::encode, ToggleMeditatePacket::decode, ToggleMeditatePacket::handle);
        channel.registerMessage(id++, AbilityStatePacket.class, AbilityStatePacket::encode, AbilityStatePacket::decode, AbilityStatePacket::handle);
        channel.registerMessage(id++, VfxPacket.class, VfxPacket::encode, VfxPacket::decode, VfxPacket::handle);
        channel.registerMessage(id++, IdentityPacket.class, IdentityPacket::encode, IdentityPacket::decode, IdentityPacket::handle);
        channel.registerMessage(id++, SoulPacket.class, SoulPacket::encode, SoulPacket::decode, SoulPacket::handle);
        channel.registerMessage(id++, SectMissionPacket.class, SectMissionPacket::encode, SectMissionPacket::decode, SectMissionPacket::handle);
        channel.registerMessage(id++, UpgradeSkillPacket.class, UpgradeSkillPacket::encode, UpgradeSkillPacket::decode, UpgradeSkillPacket::handle);
        channel.registerMessage(id++, AlchemyActionPacket.class, AlchemyActionPacket::encode, AlchemyActionPacket::decode, AlchemyActionPacket::handle);
        channel.registerMessage(id++, FlameCapturePacket.class, FlameCapturePacket::encode, FlameCapturePacket::decode, FlameCapturePacket::handle);
        channel.registerMessage(id++, SoulRefinePacket.class, SoulRefinePacket::encode, SoulRefinePacket::decode, SoulRefinePacket::handle);
    }

    /** 每个玩家最近一次接受的客户端包序号：防止乱序/重放包导致状态回滚（2026-12-31 心海海要求） */
    private static final java.util.Map<java.util.UUID, Integer> LAST_SEQ = new java.util.HashMap<>();

    /** 状态变更类包统一走这里：返回 false 表示这个包过期，应当丢弃 */
    private static boolean acceptSeq(ServerPlayer player, int seq) {
        if (seq <= 0) return true; // 未带序号的旧客户端，放行
        Integer last = LAST_SEQ.get(player.getUUID());
        if (last != null && seq <= last) return false;
        LAST_SEQ.put(player.getUUID(), seq);
        return true;
    }

    public static void clearSeq(ServerPlayer player) { LAST_SEQ.remove(player.getUUID()); }

    /** 把服务端能力数据整包同步给该玩家客户端 */
    public static void syncTo(ServerPlayer player) {
        if (channel == null) return;
        channel.send(PacketDistributor.PLAYER.with(() -> player),
                new AbilityStatePacket(ServerAbilityData.get(player)));
    }

    // ===== 客户端 → 服务端：释放斗技 =====
    public static class CastSkillPacket {
        public final int slot;
        /** 蓄力比例 0~1 */
        public final float charge;
        /** 客户端包序号，服务端丢弃乱序/重放包 */
        public final int seq;

        public CastSkillPacket(int slot) { this(slot, 1f); }
        public CastSkillPacket(int slot, float charge) { this(slot, charge, ClientAbilityData.nextSeq()); }
        public CastSkillPacket(int slot, float charge, int seq) { this.slot = slot; this.charge = charge; this.seq = seq; }

        public static void encode(CastSkillPacket msg, FriendlyByteBuf buf) { buf.writeVarInt(msg.slot); buf.writeFloat(msg.charge); buf.writeVarInt(msg.seq); }
        public static CastSkillPacket decode(FriendlyByteBuf buf) { return new CastSkillPacket(buf.readVarInt(), buf.readFloat(), buf.readVarInt()); }

        public static void handle(CastSkillPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null) return;
                if (!acceptSeq(player, msg.seq)) { ctx.get().setPacketHandled(true); return; }
                long now = player.level().getGameTime();
                CelestialSkyAbilityCapability cap = ServerAbilityData.get(player);
                Skill s = cap.equippedAt(msg.slot);
                if (s == null) {
                    player.displayClientMessage(net.minecraft.network.chat.Component.literal("§c该斗技槽还没装配斗技，先在面板里选斗技再装"), true);
                    ctx.get().setPacketHandled(true);
                    return;
                }
                if (cap.bodyRequirementMissing(s) != null) {
                    player.displayClientMessage(net.minecraft.network.chat.Component.literal("§c" + cap.bodyRequirementMissing(s)), true);
                    ctx.get().setPacketHandled(true);
                    return;
                }
                // 失败原因逐条给出，不再静默（创造模式/未学/冷却/斗气不足都会说清楚）
                if (s.isPassive()) {
                    player.displayClientMessage(net.minecraft.network.chat.Component.literal("§c被动功法不能主动释放"), true);
                    ctx.get().setPacketHandled(true);
                    return;
                }
                if (!cap.has(s)) {
                    player.displayClientMessage(net.minecraft.network.chat.Component.literal("§c还没学会这门斗技（用卷轴学）"), true);
                    ctx.get().setPacketHandled(true);
                    return;
                }
                long cdLeft = cap.remainingCooldownTicks(s.key, now);
                if (cdLeft > 0) {
                    player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                            String.format("§c斗技冷却中，还剩 %.1f 秒", cdLeft / 20f)), true);
                    ctx.get().setPacketHandled(true);
                    return;
                }
                double need = cap.cost(s);
                if (cap.chi < need) {
                    player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                            "§c斗气不足：需要 " + (int) Math.ceil(need) + "，当前 " + (int) cap.chi), true);
                    ctx.get().setPacketHandled(true);
                    return;
                }
                if (ServerAbilityData.tryUse(player, msg.slot, now)) {
                    SkillEffect.play(player, s, msg.charge);
                    // 广播特效给附近玩家（客户端生成模型）
                    if (channel != null) {
                        Vec3 pos = player.position();
                        Vec3 aim = player.getEyePosition().add(player.getLookAngle().scale(8.0));
                        float vcharge = msg.charge;
                        if ("flame_lotus_fury".equals(s.key)) {
                            // 佛怒火莲：按蓄力秒数给倍数（3s=100%，10s=300%），客户端按 charge/10 还原时长
                            vcharge = Math.min(1f, Math.max(0f, msg.charge));
                        }
                        channel.send(PacketDistributor.NEAR.with(
                                                () -> new PacketDistributor.TargetPoint(pos.x, pos.y, pos.z, 48.0, player.level().dimension())),
                                new VfxPacket(s.key, pos.x, pos.y + 1.0, pos.z, vcharge, aim.x, aim.y, aim.z, false));
                    }
                }
                syncTo(player);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // ===== 客户端 → 服务端：循环切换斗技槽 =====
    public static class SwitchPacket {
        public final int step;
        public final int seq;

        public SwitchPacket(int step) { this(step, ClientAbilityData.nextSeq()); }
        public SwitchPacket(int step, int seq) { this.step = step; this.seq = seq; }
        public static void encode(SwitchPacket msg, FriendlyByteBuf buf) { buf.writeVarInt(msg.step); buf.writeVarInt(msg.seq); }
        public static SwitchPacket decode(FriendlyByteBuf buf) { return new SwitchPacket(buf.readVarInt(), buf.readVarInt()); }

        public static void handle(SwitchPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null) return;
                if (!acceptSeq(player, msg.seq)) { ctx.get().setPacketHandled(true); return; }
                // 客户端本地直接改选中槽位，这里只做一次状态回执同步
                syncTo(player);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // ===== 客户端 → 服务端：装配斗技到槽位 =====
    public static class EquipPacket {
        public final int slot;
        public final String skillKey;
        public final int seq;

        public EquipPacket(int slot, String skillKey) { this(slot, skillKey, ClientAbilityData.nextSeq()); }
        public EquipPacket(int slot, String skillKey, int seq) { this.slot = slot; this.skillKey = skillKey == null ? "" : skillKey; this.seq = seq; }
        public static void encode(EquipPacket msg, FriendlyByteBuf buf) { buf.writeVarInt(msg.slot); buf.writeUtf(msg.skillKey); buf.writeVarInt(msg.seq); }
        public static EquipPacket decode(FriendlyByteBuf buf) { return new EquipPacket(buf.readVarInt(), buf.readUtf(), buf.readVarInt()); }

        public static void handle(EquipPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null) return;
                if (!acceptSeq(player, msg.seq)) { ctx.get().setPacketHandled(true); return; }
                ServerAbilityData.get(player).equip(msg.slot, msg.skillKey.isEmpty() ? null : msg.skillKey);
                ServerAbilityData.save(player);
                syncTo(player);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // ===== 客户端 → 服务端：学/卸一门功法（最多 10 门，全部同时生效，不分主副） =====
    public static class TogglePassivePacket {
        public final String skillKey;
        public final int seq;

        public TogglePassivePacket(String skillKey) { this(skillKey, ClientAbilityData.nextSeq()); }
        public TogglePassivePacket(String skillKey, int seq) { this.skillKey = skillKey == null ? "" : skillKey; this.seq = seq; }
        public static void encode(TogglePassivePacket msg, FriendlyByteBuf buf) { buf.writeUtf(msg.skillKey); buf.writeVarInt(msg.seq); }
        public static TogglePassivePacket decode(FriendlyByteBuf buf) { return new TogglePassivePacket(buf.readUtf(), buf.readVarInt()); }

        public static void handle(TogglePassivePacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null) return;
                if (!acceptSeq(player, msg.seq)) { ctx.get().setPacketHandled(true); return; }
                CelestialSkyAbilityCapability cap = ServerAbilityData.get(player);
                Skill s = Skills.get(msg.skillKey);
                if (s != null && s.isPassive() && cap.has(s)) {
                    cap.learnedPassives.remove(s.key);
                    cap.learned.remove(s.key);
                    player.displayClientMessage(net.minecraft.network.chat.Component.literal("§7已卸下功法 " + s.displayName), true);
                } else if (s != null && s.isPassive() && !cap.has(s)) {
                    if (cap.learn(s)) {
                        player.displayClientMessage(net.minecraft.network.chat.Component.literal("§b功法已修：" + s.displayName
                                + " §7(" + cap.learnedPassives.size() + "/" + CelestialSkyAbilityCapability.MAX_PASSIVE + ")"), true);
                    } else {
                        player.displayClientMessage(net.minecraft.network.chat.Component.literal("§c功法已满 "
                                + CelestialSkyAbilityCapability.MAX_PASSIVE + " 门，先卸一门再修"), true);
                    }
                }
                cap.refreshMaxChi();
                ServerAbilityData.save(player);
                syncTo(player);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // ===== 客户端 → 服务端：升级技能（消耗斗气，2027-01-02） =====
    public static class UpgradeSkillPacket {
        public final String skillKey;
        public final int seq;

        public UpgradeSkillPacket(String skillKey) { this(skillKey, ClientAbilityData.nextSeq()); }
        public UpgradeSkillPacket(String skillKey, int seq) { this.skillKey = skillKey == null ? "" : skillKey; this.seq = seq; }
        public static void encode(UpgradeSkillPacket msg, FriendlyByteBuf buf) { buf.writeUtf(msg.skillKey); buf.writeVarInt(msg.seq); }
        public static UpgradeSkillPacket decode(FriendlyByteBuf buf) { return new UpgradeSkillPacket(buf.readUtf(), buf.readVarInt()); }

        public static void handle(UpgradeSkillPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null) return;
                if (!acceptSeq(player, msg.seq)) { ctx.get().setPacketHandled(true); return; }
                CelestialSkyAbilityCapability cap = ServerAbilityData.get(player);
                Skill s = Skills.get(msg.skillKey);
                if (s != null && cap.has(s)) {
                    int lv = cap.skillLevel(s.key);
                    if (lv >= 10) {
                        player.displayClientMessage(net.minecraft.network.chat.Component.literal("§c技能已满级"), true);
                    } else {
                        int cost = cap.upgradeCost(s.key);
                        if (cap.chi >= cost) {
                            cap.chi -= cost;
                            cap.skillLevels.put(s.key, lv + 1);
                            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                                    "§a技能升级：" + s.displayName + " → " + (lv + 1) + "级"), true);
                        } else {
                            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                                    "§c斗气不足，升级需要 " + cost), true);
                        }
                    }
                }
                ServerAbilityData.save(player);
                syncTo(player);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // ===== 客户端 → 服务端：突破修炼（满斗气消耗后晋升一小阶段） =====
    public static class BreakthroughPacket {
        public final int seq;
        public BreakthroughPacket() { this(ClientAbilityData.nextSeq()); }
        public BreakthroughPacket(int seq) { this.seq = seq; }
        public static void encode(BreakthroughPacket msg, FriendlyByteBuf buf) { buf.writeVarInt(msg.seq); }
        public static BreakthroughPacket decode(FriendlyByteBuf buf) { return new BreakthroughPacket(buf.readVarInt()); }

        public static void handle(BreakthroughPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null) return;
                if (!acceptSeq(player, msg.seq)) { ctx.get().setPacketHandled(true); return; }
                ServerAbilityData.breakthrough(player);
                syncTo(player);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** 从背包扣掉一枚指定丹药 */
    private static boolean consumePill(ServerPlayer p, net.minecraft.world.item.Item item) {
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var st = inv.getItem(i);
            if (st.is(item)) { st.shrink(1); return true; }
        }
        return false;
    }
    private static long connectPillCount(ServerPlayer p, net.minecraft.world.item.Item item) {
        long c = 0;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(item)) c += inv.getItem(i).getCount();
        return c;
    }

    // ===== 客户端 → 服务端：切换入定（需先打坐） =====
    public static class ToggleMeditatePacket {
        public final int seq;
        public ToggleMeditatePacket() { this(ClientAbilityData.nextSeq()); }
        public ToggleMeditatePacket(int seq) { this.seq = seq; }
        public static void encode(ToggleMeditatePacket msg, FriendlyByteBuf buf) { buf.writeVarInt(msg.seq); }
        public static ToggleMeditatePacket decode(FriendlyByteBuf buf) { return new ToggleMeditatePacket(buf.readVarInt()); }

        public static void handle(ToggleMeditatePacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null) return;
                if (!acceptSeq(player, msg.seq)) { ctx.get().setPacketHandled(true); return; }
                CelestialSkyAbilityCapability cap = ServerAbilityData.get(player);
                if (!cap.sitting) {
                    player.displayClientMessage(net.minecraft.network.chat.Component.literal("§c需先在蒲团上打坐才能入定"), true);
                } else {
                    cap.meditating = !cap.meditating;
                    player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                            cap.meditating ? "§b入定：修炼速度 ×2，寿元消耗 ×5（再按一次退出）" : "§7已退出入定"), true);
                }
                ServerAbilityData.save(player);
                syncTo(player);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // ===== 客户端 → 服务端：确认身份（轮回罗盘） =====
    public static class IdentityPacket {
        public final String gender, origin, talent, attr;
        public final int seq;
        public IdentityPacket(String gender, String origin, String talent, String attr) {
            this(gender, origin, talent, attr, ClientAbilityData.nextSeq());
        }
        public IdentityPacket(String gender, String origin, String talent, String attr, int seq) {
            this.gender = gender; this.origin = origin; this.talent = talent; this.attr = attr; this.seq = seq;
        }
        public static void encode(IdentityPacket m, FriendlyByteBuf b) { b.writeUtf(m.gender); b.writeUtf(m.origin); b.writeUtf(m.talent); b.writeUtf(m.attr); b.writeVarInt(m.seq); }
        public static IdentityPacket decode(FriendlyByteBuf b) { return new IdentityPacket(b.readUtf(), b.readUtf(), b.readUtf(), b.readUtf(), b.readVarInt()); }
        public static void handle(IdentityPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null) return;
                if (!acceptSeq(p, msg.seq)) { ctx.get().setPacketHandled(true); return; }
                var cap = ServerAbilityData.get(p);
                // 轮回罗盘：可无限次更换身份/天赋/斗气属性（2026-12-31 心海海要求）
                boolean first = !cap.identityChosen;
                cap.identityChosen = true;
                cap.identityGender = msg.gender;
                cap.identityOrigin = msg.origin;
                cap.identityTalent = msg.talent;
                try { cap.cultivationAttr = com.celestial_sky.battle.registry.Attr.valueOf(msg.attr); } catch (Exception ignored) {}
                // 出身附带只在首次选定时发放铜币；属性加成改为动态计算（见 CelestialSkyAbilityCapability）
                if (first) {
                    int oi = com.celestial_sky.battle.registry.IdentityData.originIndex(msg.origin);
                    cap.coins += com.celestial_sky.battle.registry.IdentityData.ORIGIN_COINS[oi];
                }
                cap.refreshMaxChi();
                ServerAbilityData.save(p);
                syncTo(p);
                p.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "§b身份已换：§e" + msg.gender + " · " + msg.origin + " · " + msg.talent + " · " + cap.cultivationAttr.title() + "系"), false);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // ===== 客户端 → 服务端：消耗魂力强化斗气（魂修） =====
    public static class SoulPacket {
        public final int seq;
        public SoulPacket() { this(ClientAbilityData.nextSeq()); }
        public SoulPacket(int seq) { this.seq = seq; }
        public static void encode(SoulPacket m, FriendlyByteBuf b) { b.writeVarInt(m.seq); }
        public static SoulPacket decode(FriendlyByteBuf b) { return new SoulPacket(b.readVarInt()); }
        public static void handle(SoulPacket m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null) return;
                if (!acceptSeq(p, m.seq)) { ctx.get().setPacketHandled(true); return; }
                var cap = ServerAbilityData.get(p);
                if (cap.soulPower < 1f) {
                    p.displayClientMessage(net.minecraft.network.chat.Component.literal("§c魂力不足，先去击杀灵兽或敌人攥取魂魄"), true);
                    return;
                }
                cap.soulPower -= 1f;
                cap.refreshMaxChi();
                cap.chi = Math.min(cap.maxChi, cap.chi + 5f);
                ServerAbilityData.save(p);
                syncTo(p);
                p.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "§d以魂养气：斗气上限提升，当前魂力 " + String.format("%.1f", cap.soulPower)), false);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // ===== 客户端 → 服务端：宗门派遣 NPC 下副本 =====
    public static class SectMissionPacket {
        public final int seq;
        public SectMissionPacket() { this(ClientAbilityData.nextSeq()); }
        public SectMissionPacket(int seq) { this.seq = seq; }
        public static void encode(SectMissionPacket m, FriendlyByteBuf b) { b.writeVarInt(m.seq); }
        public static SectMissionPacket decode(FriendlyByteBuf b) { return new SectMissionPacket(b.readVarInt()); }
        public static void handle(SectMissionPacket m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null) return;
                if (!acceptSeq(p, m.seq)) { ctx.get().setPacketHandled(true); return; }
                com.celestial_sky.battle.ability.SectMission.run(p);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // ===== 服务端 → 客户端：同步能力状态 =====
    public static class AbilityStatePacket {
        public final CompoundTagSnapshot snapshot;

        public AbilityStatePacket(CelestialSkyAbilityCapability cap) { this.snapshot = CompoundTagSnapshot.of(cap); }

        public static void encode(AbilityStatePacket msg, FriendlyByteBuf buf) { buf.writeNbt(msg.snapshot.tag); }
        public static AbilityStatePacket decode(FriendlyByteBuf buf) { return new AbilityStatePacket(buf.readNbt()); }

        private AbilityStatePacket(net.minecraft.nbt.CompoundTag tag) { this.snapshot = new CompoundTagSnapshot(tag); }

        public static void handle(AbilityStatePacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> ClientAbilityData.apply(msg.snapshot.tag));
            ctx.get().setPacketHandled(true);
        }
    }

    // ===== 服务端 → 客户端：广播斗技特效模型（在三维场景生成特效贴图模型） =====
    public static class VfxPacket {
        public final String skillKey;
        public final double x, y, z;
        public final float charge;
        /** 是否蓄力开始时要先放一圈围人剑 */
        public final boolean ring;
        /** 攻击瞄准点（准心） */
        public final double aimX, aimY, aimZ;

        public VfxPacket(String skillKey, double x, double y, double z, float charge) {
            this(skillKey, x, y, z, charge, 0, 0, -1, false);
        }

        public VfxPacket(String skillKey, double x, double y, double z, float charge, double aimX, double aimY, double aimZ, boolean ring) {
            this.skillKey = skillKey;
            this.x = x; this.y = y; this.z = z; this.charge = charge;
            this.aimX = aimX; this.aimY = aimY; this.aimZ = aimZ;
            this.ring = ring;
        }

        public static void encode(VfxPacket msg, FriendlyByteBuf buf) {
            buf.writeUtf(msg.skillKey);
            buf.writeDouble(msg.x); buf.writeDouble(msg.y); buf.writeDouble(msg.z);
            buf.writeFloat(msg.charge);
            buf.writeDouble(msg.aimX); buf.writeDouble(msg.aimY); buf.writeDouble(msg.aimZ);
            buf.writeBoolean(msg.ring);
        }

        public static VfxPacket decode(FriendlyByteBuf buf) {
            return new VfxPacket(buf.readUtf(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readBoolean());
        }

        public static void handle(VfxPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> ClientAbilityData.onVfx(msg));
            ctx.get().setPacketHandled(true);
        }
    }


    // ===== 客户端 → 服务端：炼药意图包（2027-01-02 新增） =====
    public static class AlchemyActionPacket {
        /** 0=选丹方 1=投入药材 2=切换火种 3=取消 */
        public final int action;
        public final String recipeId;
        public final String itemId;
        public final float fire;
        public final String fireSource;
        public final String flameId;

        public AlchemyActionPacket(int action, String recipeId, String itemId, float fire, String fireSource, String flameId) {
            this.action = action;
            this.recipeId = recipeId == null ? "" : recipeId;
            this.itemId = itemId == null ? "" : itemId;
            this.fire = fire;
            this.fireSource = fireSource == null ? "QI_FLAME" : fireSource;
            this.flameId = flameId == null ? "" : flameId;
        }

        public static void encode(AlchemyActionPacket m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.action);
            buf.writeUtf(m.recipeId); buf.writeUtf(m.itemId); buf.writeFloat(m.fire);
            buf.writeUtf(m.fireSource); buf.writeUtf(m.flameId);
        }

        public static AlchemyActionPacket decode(FriendlyByteBuf buf) {
            return new AlchemyActionPacket(buf.readVarInt(), buf.readUtf(), buf.readUtf(), buf.readFloat(),
                    buf.readUtf(), buf.readUtf());
        }

        public static void handle(AlchemyActionPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null) return;
                switch (msg.action) {
                    case 0 -> com.celestial_sky.battle.ability.AlchemyManager.selectRecipe(p, msg.recipeId);
                    case 1 -> com.celestial_sky.battle.ability.AlchemyManager.addIngredient(p, msg.itemId, msg.fire);
                    case 2 -> com.celestial_sky.battle.ability.AlchemyManager.switchFire(p, msg.fireSource, msg.flameId);
                    case 3 -> com.celestial_sky.battle.ability.AlchemyManager.clear(p);
                    default -> { }
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // ===== 客户端 → 服务端：异火收服意图包（2027-01-02 新增） =====
    public static class FlameCapturePacket {
        public final String flameId;

        public FlameCapturePacket(String flameId) { this.flameId = flameId == null ? "" : flameId; }

        public static void encode(FlameCapturePacket m, FriendlyByteBuf buf) { buf.writeUtf(m.flameId); }
        public static FlameCapturePacket decode(FriendlyByteBuf buf) { return new FlameCapturePacket(buf.readUtf()); }

        public static void handle(FlameCapturePacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null) return;
                com.celestial_sky.battle.ability.FlameManager.startCapture(p, msg.flameId);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // ===== 客户端 → 服务端：灵魂淬炼意图包（2027-01-02 新增） =====
    public static class SoulRefinePacket {
        public final float chiCost;

        public SoulRefinePacket(float chiCost) { this.chiCost = chiCost; }

        public static void encode(SoulRefinePacket m, FriendlyByteBuf buf) { buf.writeFloat(m.chiCost); }
        public static SoulRefinePacket decode(FriendlyByteBuf buf) { return new SoulRefinePacket(buf.readFloat()); }

        public static void handle(SoulRefinePacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null) return;
                com.celestial_sky.battle.ability.SoulManager.attemptRefine(p, msg.chiCost);
            });
            ctx.get().setPacketHandled(true);
        }
    }

}
