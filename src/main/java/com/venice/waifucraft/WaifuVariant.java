package com.venice.waifucraft;

public enum WaifuVariant {
    MORGANA("morgana", "Morgana", 0x2A1B36, 0x6B3FA0),
    SAKURA("sakura", "Sakura", 0xF2D5E1, 0xE78CB4),
    NOIRE("noire", "Noire", 0x14141A, 0xE9E9E9),
    VESPER("vesper", "Vesper", 0x2C1A3D, 0x9A6BD6),
    AURELIA("aurelia", "Aurelia", 0x241C17, 0xC9A227),
    MOMO("momo", "Momo", 0xF6C6D8, 0xEE9ABB),
    SERAPHINA("seraphina", "Seraphina", 0xD9D5E4, 0x1A1A20),
    CARMINE("carmine", "Carmine", 0x16161A, 0xB01F2E),
    NOVA("nova", "Nova", 0x2A0B33, 0xB026D6);

    private final String id;
    private final String display;
    private final int eggBg;
    private final int eggHl;

    WaifuVariant(String id, String display, int eggBg, int eggHl) {
        this.id = id;
        this.display = display;
        this.eggBg = eggBg;
        this.eggHl = eggHl;
    }

    public String getId() { return id; }
    public String getDisplay() { return display; }
    public int getEggBg() { return eggBg; }
    public int getEggHl() { return eggHl; }

    public static WaifuVariant byOrdinal(int o) {
        WaifuVariant[] v = values();
        return v[Math.max(0, Math.min(v.length - 1, o))];
    }
}
