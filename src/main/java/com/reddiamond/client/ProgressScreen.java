package com.reddiamond.client;

import com.reddiamond.BondData;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Tela de progresso da conexão com o diamante (4 estágios). */
public class ProgressScreen extends Screen {
    private static final int W = 320;
    private static final int H = 210;
    private static final String[] NAMES = {"Despertar", "Sintonia", "Ascensão", "Fusão"};
    private static final String[] DESC = {
            "I: bênçãos aleatórias e bônus leves",
            "II: atributos maiores + menu de poderes (G)",
            "III: Asas Rubras com impulso (V)",
            "IV: Armadura Rubra temporária"
    };

    public ProgressScreen() {
        super(Component.literal("Conexão"));
    }

    @Override
    protected void init() {
        int x = (width - W) / 2;
        int y = (height - H) / 2;
        if (ClientData.stage() >= 2) {
            addRenderableWidget(Button.builder(Component.literal("Poderes"), b -> ClientHooks.openPowers())
                    .bounds(x + W / 2 - 105, y + H - 30, 100, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Fechar"), b -> onClose())
                    .bounds(x + W / 2 + 5, y + H - 30, 100, 20).build());
        } else {
            addRenderableWidget(Button.builder(Component.literal("Fechar"), b -> onClose())
                    .bounds(x + W / 2 - 50, y + H - 30, 100, 20).build());
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static String fmt(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        int x = (width - W) / 2;
        int y = (height - H) / 2;
        int stage = ClientData.stage();
        int pts = ClientData.points;

        double wave = 0.5 + 0.5 * Math.sin(Util.getMillis() / 300.0);
        int pulse = (int) (150 + 100 * wave);
        int pulseColor = 0xFF000000 | (pulse << 16) | (0x10 << 8) | 0x25;

        g.fill(x, y, x + W, y + H, 0xE00B0509);
        g.renderOutline(x, y, W, H, 0xFF8A0F1E);
        g.renderOutline(x + 2, y + 2, W - 4, H - 4, 0xFF3A0610);

        g.drawCenteredString(font, "CONEXÃO COM O DIAMANTE", width / 2, y + 12, pulseColor);
        g.drawCenteredString(font, "Estágio " + stage + " - " + NAMES[stage - 1], width / 2, y + 28, 0xFFE8C0C0);

        // Barra: 3 segmentos (rumo aos estágios 2, 3 e 4) e 4 nós (estágios 1..4)
        int bx = x + 40;
        int seg = 80;
        int by = y + 70;
        int bh = 10;
        for (int i = 0; i < 3; i++) {
            int sx = bx + i * seg;
            g.fill(sx, by, sx + seg - 2, by + bh, 0xFF1C0B0F);
            int a = BondData.THRESHOLDS[i];
            int b = BondData.THRESHOLDS[i + 1];
            double frac = Math.max(0.0, Math.min(1.0, (pts - a) / (double) (b - a)));
            int fw = (int) ((seg - 2) * frac);
            if (fw > 0) g.fill(sx, by, sx + fw, by + bh, pulseColor);
            g.renderOutline(sx, by, seg - 2, bh, 0xFF4A1018);
        }
        for (int i = 0; i < 4; i++) {
            int nx = bx + i * seg - 1;
            int cy = by + bh / 2;
            boolean reached = stage >= i + 1;
            int col = reached ? pulseColor : 0xFF3A2A2E;
            for (int r = -6; r <= 6; r++) {
                int half = 6 - Math.abs(r);
                g.fill(nx - half, cy + r, nx + half + 1, cy + r + 1, col);
            }
            g.drawCenteredString(font, "Estágio " + (i + 1), nx, by + 22, reached ? 0xFFFF8A94 : 0xFF6A5A5E);
        }

        g.drawCenteredString(font, "Tempo de conexão: " + fmt(pts), width / 2, y + 108, 0xFFFFFFFF);
        if (stage < 4) {
            int remaining = BondData.THRESHOLDS[stage] - pts;
            g.drawCenteredString(font, "Próximo estágio em " + fmt(Math.max(0, remaining)), width / 2, y + 120, 0xFFC09090);
        } else {
            g.drawCenteredString(font, "Conexão completa.", width / 2, y + 120, 0xFFFF6070);
        }

        for (int i = 0; i < 4; i++) {
            boolean unlocked = stage >= i + 1;
            String line = unlocked ? DESC[i] : DESC[i].substring(0, DESC[i].indexOf(':') + 1) + " ???";
            g.drawString(font, line, x + 30, y + 142 + i * 12, unlocked ? 0xFFFFD0D0 : 0xFF5A4A4E, false);
        }
        if (!ClientData.has) {
            g.drawCenteredString(font, "(carregue o diamante para continuar a conexão)", width / 2, y + H - 44, 0xFF9A6A6A);
        }

        super.render(g, mx, my, pt);
    }
}
