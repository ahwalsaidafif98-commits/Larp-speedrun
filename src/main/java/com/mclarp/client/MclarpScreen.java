package com.mclarp.client;

import com.mclarp.RaceManager;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;

public class MclarpScreen extends Screen {
    private final Screen parent;
    private Button startButton;

    public MclarpScreen(Screen parent) {
        super(new StringTextComponent("mclarp"));
        this.parent = parent;
    }

    private static ITextComponent diffText() {
        return new StringTextComponent("Bot: " + RaceManager.getDifficulty().label);
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = this.height / 4 + 20;

        startButton = this.addButton(new Button(x, y, 200, 20,
                new StringTextComponent("Mulai Speedrun (seed acak)"),
                b -> WorldLauncher.start()));

        this.addButton(new Button(x, y + 24, 200, 20, diffText(), b -> {
            RaceManager.cycleDifficulty();
            b.setMessage(diffText());
        }));

        this.addButton(new Button(x, y + 48, 200, 20,
                new StringTextComponent("Tata Cara Speedrun"),
                b -> this.minecraft.setScreen(new GuideScreen(this))));

        this.addButton(new Button(x, y + 82, 200, 20,
                new StringTextComponent("Kembali"),
                b -> this.onClose()));
    }

    @Override
    public void tick() {
        boolean busy = WorldLauncher.isSearching();
        startButton.active = !busy;
        startButton.setMessage(new StringTextComponent(
                busy ? "Mencari seed..." : "Mulai Speedrun (seed acak)"));
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(ms);
        TitleRenderer.draw(ms, this.font, TitleRenderer.TITLE, this.width / 2.0F, 12.0F, 3.0F);
        drawCenteredString(ms, this.font, "Speedrun vs Bot", this.width / 2, 42, 0xFFFFFF);
        drawCenteredString(ms, this.font, "Seed acak tiap main: ada desa + ruined portal dekat spawn",
                this.width / 2, 54, 0xAAAAAA);
        if (WorldLauncher.isSearching()) {
            drawCenteredString(ms, this.font, "Mencari seed bagus...", this.width / 2, 66, 0xFFFF55);
        }
        super.render(ms, mouseX, mouseY, partialTicks);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }
}
