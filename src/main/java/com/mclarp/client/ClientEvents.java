package com.mclarp.client;

import com.mclarp.Mclarp;
import com.mclarp.RaceManager;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.MovementInput;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;

@Mod.EventBusSubscriber(modid = Mclarp.MODID, value = Dist.CLIENT)
public class ClientEvents {

    private static boolean resultShown = false;
    private static final ResourceLocation ICON = new ResourceLocation(Mclarp.MODID, "textures/gui/icon.png");

    private static int buttonY(Screen gui) {
        int y = gui.height / 4 + 48 + 108;
        return y > gui.height - 24 ? gui.height - 24 : y;
    }

    /** Tombol "mclarp" di menu utama. */
    @SubscribeEvent
    public static void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!(event.getGui() instanceof MainMenuScreen)) {
            return;
        }
        final Screen gui = event.getGui();
        int y = buttonY(gui);
        event.addWidget(new Button(gui.width / 2 - 100, y, 200, 20,
                new StringTextComponent("mclarp"),
                b -> Minecraft.getInstance().setScreen(new MclarpScreen(gui))));
    }

    /** Judul LARPRUN (kuning-hijau) di tengah menu utama, di atas deretan tombol. */
    @SubscribeEvent
    public static void onDrawScreen(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!(event.getGui() instanceof MainMenuScreen)) {
            return;
        }
        Screen gui = event.getGui();
        float y = gui.height / 4.0F + 48 - 22;
        TitleRenderer.draw(event.getMatrixStack(), Minecraft.getInstance().font, TitleRenderer.TITLE,
                gui.width / 2.0F, y, 2.0F);

        // ikon mclarp di sebelah kiri tombol mclarp
        Minecraft.getInstance().getTextureManager().bind(ICON);
        AbstractGui.blit(event.getMatrixStack(), gui.width / 2 - 100 - 24, buttonY(gui), 0.0F, 0.0F, 20, 20, 20, 20);
    }

    /** Pemain tidak bisa bergerak selama hitung mundur (seperti MCSR). */
    @SubscribeEvent
    public static void onInput(InputUpdateEvent event) {
        if (RaceManager.getState() == RaceManager.State.COUNTDOWN) {
            MovementInput in = event.getMovementInput();
            in.forwardImpulse = 0.0F;
            in.leftImpulse = 0.0F;
            in.jumping = false;
            in.shiftKeyDown = false;
        }
    }

    /** Update balapan, keybind, penunjuk struktur, pesan di chat, layar hasil. */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        boolean inWorld = mc.level != null && mc.player != null;
        RaceManager.clientTick(inWorld, mc.isPaused());
        if (inWorld && mc.screen == null) {
            while (KeyBinds.NIGHT_VISION.consumeClick()) {
                CheatManager.toggleNightVision();
            }
            while (KeyBinds.ESP.consumeClick()) {
                CheatManager.toggleEsp();
            }
            while (KeyBinds.ESP_MODE.consumeClick()) {
                CheatManager.toggleMode();
            }
        }
        CheatManager.tick();
        StructurePointer.tick(mc);
        if (inWorld) {
            for (String m : RaceManager.drainMessages()) {
                mc.player.sendMessage(new StringTextComponent(m), Util.NIL_UUID);
            }
        }

        if (RaceManager.getState() == RaceManager.State.FINISHED) {
            if (!resultShown) {
                resultShown = true;
                int delta = EloStore.apply(RaceManager.didPlayerWin(), RaceManager.getDifficulty());
                mc.setScreen(new ResultScreen(delta, EloStore.get()));
            }
        } else {
            resultShown = false;
        }
    }

    /** HUD: hitung mundur, timer, progres kamu vs bot, penunjuk struktur. */
    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        MatrixStack ms = event.getMatrixStack();
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        RaceManager.State st = RaceManager.getState();

        if (st == RaceManager.State.COUNTDOWN) {
            String c = String.valueOf(RaceManager.getCountdown());
            TitleRenderer.draw(ms, mc.font, c, sw / 2.0F, sh / 3.0F, 5.0F);
        }

        if (st != RaceManager.State.RUNNING && st != RaceManager.State.FINISHED
                && st != RaceManager.State.COUNTDOWN) {
            return;
        }

        int total = RaceManager.total();
        int x = 4;
        int y = 4;
        mc.font.drawShadow(ms, "LARPRUN  " + RaceManager.format(RaceManager.getSeconds()), x, y, 0xFFFFFF);
        mc.font.drawShadow(ms, "Kamu: " + RaceManager.playerCount() + "/" + total
                + "   Bot: " + RaceManager.botCount() + "/" + total, x, y + 10, 0xFFFF55);
        if (st == RaceManager.State.FINISHED) {
            mc.font.drawShadow(ms, RaceManager.getResult(), x, y + 20, 0x55FF55);
        } else {
            mc.font.drawShadow(ms, "Target: " + RaceManager.nextTarget(), x, y + 20, 0xAAAAAA);
        }

        if (RaceManager.isActive() && mc.player != null) {
            int py = 58;
            for (Map.Entry<String, BlockPos> e : StructurePointer.getTargets().entrySet()) {
                mc.font.drawShadow(ms, StructurePointer.describe(mc, e.getKey(), e.getValue()),
                        x, py, 0x55FFFF);
                py += 10;
            }
        }
    }
}
