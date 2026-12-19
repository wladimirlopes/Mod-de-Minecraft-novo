package com.reddiamond.client;

import com.reddiamond.net.ActionPacket;
import com.reddiamond.net.Network;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Menu de poderes (estágio 2+): Força, Resistência, Agilidade e (estágio 4) Armadura Rubra. */
public class PowersScreen extends Screen {
    private static final String[] NAMES = {"Força", "Resistência", "Agilidade", "Armadura Rubra"};
    private final Button[] buttons = new Button[4];

    public PowersScreen() {
        super(Component.literal("Poderes"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int y0 = height / 2 - 45;
        int count = ClientData.stage() >= 4 ? 4 : 3;
        for (int i = 0; i < count; i++) {
            final int idx = i;
            buttons[i] = addRenderableWidget(Button.builder(label(i), b -> {
                Network.CH.sendToServer(new ActionPacket(idx));
            }).bounds(cx - 100, y0 + i * 26, 200, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Conexão"), b -> ClientHooks.openProgress())
                .bounds(cx - 100, y0 + count * 26 + 6, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Fechar"), b -> onClose())
                .bounds(cx + 2, y0 + count * 26 + 6, 98, 20).build());
        tick();
    }

    private Component label(int i) {
        if (i == 3 && ClientData.armorLeft > 0) {
            return Component.literal("Armadura ativa: " + (ClientData.armorLeft / 20 + 1) + "s");
        }
        int cd = ClientData.cd[i];
        if (cd > 0) return Component.literal(NAMES[i] + " (" + (cd / 20 + 1) + "s)");
        return Component.literal(NAMES[i]);
    }

    @Override
    public void tick() {
        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i] == null) continue;
            buttons[i].setMessage(label(i));
            buttons[i].active = ClientData.cd[i] <= 0 && !(i == 3 && ClientData.armorLeft > 0);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        int cx = width / 2;
        int top = height / 2 - 75;
        int count = ClientData.stage() >= 4 ? 4 : 3;
        int bottom = height / 2 - 45 + count * 26 + 34;
        g.fill(cx - 115, top - 8, cx + 115, bottom, 0xE00B0509);
        g.renderOutline(cx - 115, top - 8, 230, bottom - (top - 8), 0xFF8A0F1E);
        g.drawCenteredString(font, "PODERES DO DIAMANTE", cx, top + 4, 0xFFFF3040);
        g.drawCenteredString(font, "Efeito: 30s | Armadura: 60s", cx, top + 16, 0xFF9A7A7A);
        super.render(g, mx, my, pt);
    }
}
