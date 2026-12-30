package com.celestial_sky.battle.ability;

import com.celestial_sky.battle.registry.Realm;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Random;

/** 宗门派遣：让 NPC 下副本搜资源，修为越高越安全，失败可能翻车死亡 */
public class SectMission {
    private static final Random RAND = new Random();

    public static void run(ServerPlayer player) {
        var cap = ServerAbilityData.get(player);
        long now = player.level().getGameTime();
        if (cap.sectMissionCooldown > 0) {
            player.displayClientMessage(Component.literal("§c宗门弟子还没回来，稍等片刻"), true);
            return;
        }
        // 失败率随境界升高而降低：斗之气 60% → 斗帝 8%
        float fail = Math.max(0.08f, 0.60f - cap.realm.tier * 0.05f);
        int n = 1 + RAND.nextInt(4);
        StringBuilder sb = new StringBuilder("§6宗门弟子历练归来：");
        if (RAND.nextFloat() < fail) {
            int loss = 20 + RAND.nextInt(60);
            cap.sectContribution = Math.max(0, cap.sectContribution - loss);
            sb.append("§c历练失败，弟子不幸陨落（贡献 -").append(loss).append("）");
        } else {
            int gain = 10 + RAND.nextInt(40) + cap.realm.tier * 6;
            cap.sectContribution += gain;
            cap.coins += 20 * n;
            player.addItem(new ItemStack(Items.EMERALD, n));
            if (RAND.nextFloat() < 0.25f) cap.soulPower += 1f;
            sb.append("§a带回资源（贡献 +").append(gain).append("，铜币 +").append(20 * n).append("）");
        }
        cap.sectMissionCooldown = 20 * 60 * 5; // 5 分钟冷却
        ServerAbilityData.save(player);
        com.celestial_sky.battle.network.Network.syncTo(player);
        player.displayClientMessage(Component.literal(sb.toString()), false);
    }
}
