package com.reddiamond.client;

import com.reddiamond.RedDiamondMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RedDiamondMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent e) {
        e.register(Keys.PROGRESS);
        e.register(Keys.POWERS);
        e.register(Keys.BOOST);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers e) {
        addToSkin(e, "default");
        addToSkin(e, "slim");
    }

    private static void addToSkin(EntityRenderersEvent.AddLayers e, String skin) {
        EntityRenderer<? extends Player> renderer = e.getSkin(skin);
        if (renderer instanceof PlayerRenderer pr) {
            pr.addLayer(new RedWingsLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>(pr, e.getEntityModels()));
        }
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent e) {
        e.registerAboveAll("reddiamond_hud", (gui, g, partialTick, w, h) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!ClientData.has || mc.options.hideGui || mc.player == null) return;
            int stage = ClientData.stage();
            g.drawString(mc.font, "Diamante Vermelho - Estágio " + stage, 6, 6, 0xFFFF3040, true);
            int y = 18;
            if (ClientData.armorLeft > 0) {
                g.drawString(mc.font, "Armadura Rubra: " + (ClientData.armorLeft / 20 + 1) + "s", 6, y, 0xFFFFAA00, true);
            } else if (stage >= 4 && ClientData.cd[3] > 0) {
                g.drawString(mc.font, "Armadura em recarga: " + (ClientData.cd[3] / 20 + 1) + "s", 6, y, 0xFF9A7A7A, true);
            }
        });
    }
}
