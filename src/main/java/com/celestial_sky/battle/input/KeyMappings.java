package com.celestial_sky.battle.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/**
 * 按键绑定：
 *  - R：释放当前选中的斗技
 *  - V：循环切换（已装斗技槽位 -> 当前修炼功法）
 *  - G：打开功法/斗技总面板
 */
public class KeyMappings {
    public static final String CATEGORY = "key.category.the_battle_of_the_celestial_sky";

    public static final KeyMapping CAST = new KeyMapping(
            "key.the_battle_of_the_celestial_sky.cast", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);
    public static final KeyMapping SWITCH = new KeyMapping(
            "key.the_battle_of_the_celestial_sky.switch", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY);
    public static final KeyMapping PANEL = new KeyMapping(
            "key.the_battle_of_the_celestial_sky.panel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);
    /** X：入定 / 退出入定 */
    public static final KeyMapping MEDITATE = new KeyMapping(
            "key.the_battle_of_the_celestial_sky.meditate", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, CATEGORY);

    public static final KeyMapping[] ALL = { CAST, SWITCH, PANEL, MEDITATE };
}
