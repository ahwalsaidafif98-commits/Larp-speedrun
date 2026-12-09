package com.mclarp.client;

import com.mclarp.Mclarp;
import com.mclarp.RaceManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.Util;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;

import com.mojang.blaze3d.matrix.MatrixStack;

@Mod.EventBusSubscriber(modid = Mclarp.MODID, value = Dist.CLIENT)
public class ClientEvents {

    /** Tombol "mclarp" di menu utama. */
    @SubscribeEvent
    public static void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!(event.getGui() instanceof MainMenuScreen)) {
            return;
        }
        final Screen gui = event.getGui();
        int y = gui.height / 4 + 48 + 108;
        if (y > gui.height - 24) {
            y = gui.height - 24;
        }
        event.addWidget(new Button(gui.width / 2 - 100, y, 200, 20,
                new StringTextComponent("mclarp"),
                b -> Minecraft.getInstance().setScreen(new MclarpScreen(gui))));
    }

    /** Update balapan + tampilkan pesan bot/pemain di chat. */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        boolean inWorld = mc.level != null && mc.player != null;
        RaceManager.clientTick(inWorld, mc.isPaused());
        if (inWorld) {
            for (String m : RaceManager.drainMessages()) {
                mc.player.sendMessage(new StringTextComponent(m), Util.NIL_UUID);
            }
        }
    }

    /** HUD kecil: waktu, progres kamu vs bot. */
    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        RaceManager.State st = RaceManager.getState();
        if (st != RaceManager.State.RUNNING && st != RaceManager.State.FINISHED) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        MatrixStack ms = event.getMatrixStack();
        int total = RaceManager.total();
        int x = 4;
        int y = 4;
        mc.font.drawShadow(ms, "mclarp  " + RaceManager.format(RaceManager.getSeconds()), x, y, 0xFFFFFF);
        mc.font.drawShadow(ms, "Kamu: " + RaceManager.playerCount() + "/" + total
                + "   Bot: " + RaceManager.botCount() + "/" + total, x, y + 10, 0xFFFF55);
        if (st == RaceManager.State.FINISHED) {
            mc.font.drawShadow(ms, RaceManager.getResult(), x, y + 20, 0x55FF55);
        } else {
            mc.font.drawShadow(ms, "Target: " + RaceManager.nextTarget(), x, y + 20, 0xAAAAAA);
        }
    }
}
