package com.reddiamond.client;

import com.reddiamond.net.SyncPacket;
import net.minecraft.client.Minecraft;

/** Só é carregada no cliente (chamada via DistExecutor). */
public final class ClientHooks {
    private ClientHooks() {}

    public static void onSync(SyncPacket m) {
        ClientData.update(m);
        if (m.open) openProgress();
    }

    public static void openProgress() {
        Minecraft.getInstance().setScreen(new ProgressScreen());
    }

    public static void openPowers() {
        Minecraft.getInstance().setScreen(new PowersScreen());
    }
}
