package com.celestial_sky.battle.registry;

public enum Attr {
    GOLD, WOOD, WATER, FIRE, EARTH, ICE, THUNDER, WIND, NONE, BEAST;

    public static Attr[] all() { return values(); }

    public static Attr byName(String s) {
        for (Attr a : values()) if (a.name().equalsIgnoreCase(s)) return a;
        throw new IllegalArgumentException("Unknown attr: " + s);
    }

    public String title() {
        switch (this) {
            case GOLD: return "金";
            case WOOD: return "木";
            case WATER: return "水";
            case FIRE: return "火";
            case EARTH: return "土";
            case ICE: return "冰";
            case THUNDER: return "雷";
            case WIND: return "风";
            case NONE: return "无";
            case BEAST: return "兽";
        }
        return name();
    }

    public int color() {
        switch (this) {
            case GOLD: return 0xE8C441;
            case WOOD: return 0x55C04A;
            case WATER: return 0x4AA5E8;
            case FIRE: return 0xFF6B4A;
            case EARTH: return 0xB08B5B;
            case ICE: return 0x9FEFEF;
            case THUNDER: return 0xFFE34A;
            case WIND: return 0xB7F3E3;
            case NONE: return 0xC8C8C8;
            case BEAST: return 0xA87848;
        }
        return 0xFFFFFF;
    }
}
