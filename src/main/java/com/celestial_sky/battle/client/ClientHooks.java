package com.celestial_sky.battle.client;

import com.celestial_sky.battle.ui.IdentityScreen;
import net.minecraft.client.Minecraft;

/** 客户端界面跳转小工具（物品 use 里也能调） */
public class ClientHooks {
    public static void openIdentityScreen() {
        Minecraft.getInstance().setScreen(new IdentityScreen());
    }
}
