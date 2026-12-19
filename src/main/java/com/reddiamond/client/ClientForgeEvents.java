package com.reddiamond.client;

import com.reddiamond.RedDiamondMod;
import com.reddiamond.net.ActionPacket;
import com.reddiamond.net.Network;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RedDiamondMod.MODID, value = Dist.CLIENT)
public final class ClientForgeEvents {
    private ClientForgeEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!mc.isPaused()) ClientData.tick();

        while (Keys.PROGRESS.consumeClick()) {
            if (mc.screen == null) ClientHooks.openProgress();
        }
        while (Keys.POWERS.consumeClick()) {
            if (mc.screen == null && ClientData.has && ClientData.stage() >= 2) ClientHooks.openPowers();
        }
        while (Keys.BOOST.consumeClick()) {
            if (ClientData.has && ClientData.stage() >= 3 && mc.player.isFallFlying()) {
                Network.CH.sendToServer(new ActionPacket(4));
            }
        }
    }
}
