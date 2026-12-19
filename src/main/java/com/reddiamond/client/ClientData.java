package com.reddiamond.client;

import com.reddiamond.BondData;
import com.reddiamond.net.SyncPacket;

public final class ClientData {
    private ClientData() {}

    public static int points;
    public static final int[] cd = new int[4];
    public static int armorLeft;
    public static boolean has;

    public static int stage() {
        return BondData.stageFor(points);
    }

    public static void update(SyncPacket m) {
        points = m.points;
        System.arraycopy(m.cd, 0, cd, 0, 4);
        armorLeft = m.armorLeft;
        has = m.has;
    }

    public static void tick() {
        for (int i = 0; i < cd.length; i++) if (cd[i] > 0) cd[i]--;
        if (armorLeft > 0) armorLeft--;
    }
}
