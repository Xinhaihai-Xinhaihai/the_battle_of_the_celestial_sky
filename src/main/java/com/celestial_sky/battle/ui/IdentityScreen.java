package com.celestial_sky.battle.ui;

import com.celestial_sky.battle.client.ClientAbilityData;
import com.celestial_sky.battle.network.Network;
import com.celestial_sky.battle.registry.IdentityData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Random;

/** 轮回罗盘界面：性别 / 出身 / 天赋 / 斗气属性，四个都能随机或手选 */
public class IdentityScreen extends Screen {
    private int genderIdx = 0;
    private int originIdx = 0;
    private int talentIdx = 0;
    private int attrIdx = 0;

    private int px, py, pw, ph;

    public IdentityScreen() {
        super(Component.literal("轮回罗盘"));
        var cap = ClientAbilityData.CAP;
        if (cap.identityChosen) {
            genderIdx = Math.max(0, indexOf(IdentityData.GENDERS, cap.identityGender));
            originIdx = IdentityData.originIndex(cap.identityOrigin);
            talentIdx = IdentityData.talentIndex(cap.identityTalent);
            for (int i = 0; i < IdentityData.ATTRS.length; i++)
                if (IdentityData.ATTRS[i] == cap.cultivationAttr) attrIdx = i;
        }
    }

    private static int indexOf(String[] arr, String v) {
        for (int i = 0; i < arr.length; i++) if (arr[i].equals(v)) return i;
        return 0;
    }

    @Override
    protected void init() {
        pw = 260; ph = 170;
        px = (width - pw) / 2; py = (height - ph) / 2;
        int y = py + 30;
        int btnW = 150;

        addRenderableWidget(Button.builder(Component.literal("性别：" + IdentityData.GENDERS[genderIdx]), b -> {
            genderIdx = (genderIdx + 1) % IdentityData.GENDERS.length; rebuild();
        }).bounds(px + 16, y, btnW, 18).build());
        addRenderableWidget(Button.builder(Component.literal("出身：" + IdentityData.ORIGINS[originIdx]), b -> {
            originIdx = (originIdx + 1) % IdentityData.ORIGINS.length; rebuild();
        }).bounds(px + 16, y + 30, btnW, 18).build());
        addRenderableWidget(Button.builder(Component.literal("天赋：" + IdentityData.TALENTS[talentIdx]), b -> {
            talentIdx = (talentIdx + 1) % IdentityData.TALENTS.length; rebuild();
        }).bounds(px + 16, y + 60, btnW, 18).build());
        addRenderableWidget(Button.builder(Component.literal("斗气属性：" + IdentityData.ATTRS[attrIdx].title() + "系"), b -> {
            attrIdx = (attrIdx + 1) % IdentityData.ATTRS.length; rebuild();
        }).bounds(px + 16, y + 90, btnW, 18).build());

        addRenderableWidget(Button.builder(Component.literal("§d随机"), b -> {
            Random r = new Random();
            genderIdx = r.nextInt(IdentityData.GENDERS.length);
            originIdx = r.nextInt(IdentityData.ORIGINS.length);
            talentIdx = r.nextInt(IdentityData.TALENTS.length);
            attrIdx = r.nextInt(IdentityData.ATTRS.length);
            rebuild();
        }).bounds(px + 176, y, 68, 18).build());

        addRenderableWidget(Button.builder(Component.literal("§a确认"), b -> {
            Network.channel.sendToServer(new Network.IdentityPacket(
                    IdentityData.GENDERS[genderIdx], IdentityData.ORIGINS[originIdx],
                    IdentityData.TALENTS[talentIdx], IdentityData.ATTRS[attrIdx].name()));
            onClose();
        }).bounds(px + 176, y + 90, 68, 18).build());

        addRenderableWidget(Button.builder(Component.literal("关闭"), b -> onClose())
                .bounds(px + pw / 2 - 30, py + ph - 24, 60, 16).build());
    }

    private void rebuild() { clearWidgets(); init(); }

    @Override
    public void render(GuiGraphics gg, int mx, int my, float pt) {
        renderBackground(gg);
        gg.fill(px, py, px + pw, py + ph, 0xC0101420);
        gg.renderOutline(px, py, pw, ph, 0xFF8A6A3A);
        gg.drawString(font, "§6§l轮回罗盘", px + 12, py + 10, 0xFFFFFF, true);
        if (ClientAbilityData.CAP.identityChosen) {
            gg.drawString(font, "§7可随时更换（无限次）", px + 110, py + 10, 0xFFFFFF, true);
        }
        int tx = px + 176;
        int ty = py + 50;
        for (var l : font.split(Component.literal("§7" + IdentityData.ORIGIN_DESC[originIdx]), 100)) {
            gg.drawString(font, l, tx, ty, 0xFFFFFF, false); ty += 10;
        }
        ty = py + 84;
        for (var l : font.split(Component.literal("§7" + IdentityData.TALENT_DESC[talentIdx]), 100)) {
            gg.drawString(font, l, tx, ty, 0xFFFFFF, false); ty += 10;
        }
        super.render(gg, mx, my, pt);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
