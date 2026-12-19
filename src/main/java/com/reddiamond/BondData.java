package com.reddiamond;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/** Dados da conexão guardados no NBT persistente do jogador. */
public final class BondData {
    public static final String KEY = "reddiamond";

    /** Segundos com o diamante no inventário necessários para cada estágio (1..4). */
    public static final int[] THRESHOLDS = {0, 300, 900, 1800};

    private BondData() {}

    public static CompoundTag tag(Player p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(KEY, 10)) {
            root.put(KEY, new CompoundTag());
        }
        return root.getCompound(KEY);
    }

    public static int stageFor(int points) {
        int stage = 1;
        for (int i = 1; i < THRESHOLDS.length; i++) {
            if (points >= THRESHOLDS[i]) stage = i + 1;
        }
        return stage;
    }

    public static int getPoints(Player p) { return tag(p).getInt("Points"); }
    public static void setPoints(Player p, int v) { tag(p).putInt("Points", Math.max(0, v)); }
    public static boolean isBonded(Player p) { return tag(p).getBoolean("Bonded"); }
    public static void setBonded(Player p, boolean v) { tag(p).putBoolean("Bonded", v); }
    public static int getAnnounced(Player p) { return tag(p).getInt("Announced"); }
    public static void setAnnounced(Player p, int v) { tag(p).putInt("Announced", v); }
}
