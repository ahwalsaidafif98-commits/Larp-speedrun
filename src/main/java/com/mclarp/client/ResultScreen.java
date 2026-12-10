package com.mclarp.client;

import com.mclarp.RaceManager;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;

/** Layar hasil balapan ala MCSR: menang/kalah, split kamu vs bot, perubahan Elo. */
public class ResultScreen extends Screen {
    private final int eloDelta;
    private final int elo;
    private final boolean cheated;

    public ResultScreen(int eloDelta, int elo, boolean cheated) {
        super(new StringTextComponent("Hasil"));
        this.eloDelta = eloDelta;
        this.elo = elo;
        this.cheated = cheated;
    }

    @Override
    protected void init() {
        this.addButton(new Button(this.width / 2 - 60, this.height - 30, 120, 20,
                new StringTextComponent("Tutup"), b -> this.onClose()));
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(ms);
        boolean win = RaceManager.didPlayerWin();
        drawCenteredString(ms, this.font, win ? "KAMU MENANG" : "KAMU KALAH",
                this.width / 2, 14, win ? 0x55FF55 : 0xFF5555);
        drawCenteredString(ms, this.font, RaceManager.getResult(), this.width / 2, 28, 0xFFFFFF);

        int cx = this.width / 2;
        int y = 46;
        drawString(ms, this.font, "Tahap", cx - 130, y, 0xAAAAAA);
        drawString(ms, this.font, "Kamu", cx + 10, y, 0xAAAAAA);
        drawString(ms, this.font, "Bot", cx + 70, y, 0xAAAAAA);
        y += 12;
        for (int i = 0; i < RaceManager.total(); i++) {
            long p = RaceManager.splitPlayer(i);
            long b = RaceManager.splitBot(i);
            int color = (p >= 0 && (b < 0 || p <= b)) ? 0x55FF55 : 0xDDDDDD;
            drawString(ms, this.font, RaceManager.splitLabel(i), cx - 130, y, 0xDDDDDD);
            drawString(ms, this.font, p >= 0 ? RaceManager.format(p) : "-", cx + 10, y, color);
            drawString(ms, this.font, b >= 0 ? RaceManager.format(b) : "-", cx + 70, y, 0xDDDDDD);
            y += 12;
        }

        y += 8;
        String eloText;
        if (cheated) {
            eloText = "Elo tidak berubah (memakai night vision/ESP): " + elo;
        } else {
            eloText = "Elo: " + elo + "  (" + (eloDelta >= 0 ? "+" : "") + eloDelta + ")";
        }
        drawCenteredString(ms, this.font, eloText, cx, y, cheated ? 0xFFAA00 : 0xFFFF55);
        super.render(ms, mouseX, mouseY, partialTicks);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(null);
    }
}
