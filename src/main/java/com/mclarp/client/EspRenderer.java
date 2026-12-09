package com.mclarp.client;

import com.mclarp.Mclarp;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL11;

import java.util.List;

/** Menggambar kotak ESP tembus dinding (tanpa depth test). */
@Mod.EventBusSubscriber(modid = Mclarp.MODID, value = Dist.CLIENT)
public class EspRenderer {

    @SubscribeEvent
    public static void onRenderWorld(RenderWorldLastEvent event) {
        if (!CheatManager.isEsp()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        List<CheatManager.Hit> hits = CheatManager.currentHits();
        if (hits.isEmpty()) {
            return;
        }

        Vector3d cam = mc.gameRenderer.getMainCamera().getPosition();
        MatrixStack ms = event.getMatrixStack();
        Matrix4f m = ms.last().pose();

        RenderSystem.disableTexture();
        RenderSystem.disableDepthTest();
        RenderSystem.lineWidth(2.0F);

        BufferBuilder bb = Tessellator.getInstance().getBuilder();
        bb.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
        for (CheatManager.Hit h : hits) {
            float x1 = (float) (h.box.minX - cam.x);
            float y1 = (float) (h.box.minY - cam.y);
            float z1 = (float) (h.box.minZ - cam.z);
            float x2 = (float) (h.box.maxX - cam.x);
            float y2 = (float) (h.box.maxY - cam.y);
            float z2 = (float) (h.box.maxZ - cam.z);
            box(bb, m, x1, y1, z1, x2, y2, z2, h.target.r, h.target.g, h.target.b);
        }
        Tessellator.getInstance().end();

        RenderSystem.enableDepthTest();
        RenderSystem.enableTexture();
    }

    private static void line(BufferBuilder bb, Matrix4f m, float ax, float ay, float az,
                             float bx, float by, float bz, float r, float g, float b) {
        bb.vertex(m, ax, ay, az).color(r, g, b, 1.0F).endVertex();
        bb.vertex(m, bx, by, bz).color(r, g, b, 1.0F).endVertex();
    }

    private static void box(BufferBuilder bb, Matrix4f m, float x1, float y1, float z1,
                            float x2, float y2, float z2, float r, float g, float b) {
        // alas
        line(bb, m, x1, y1, z1, x2, y1, z1, r, g, b);
        line(bb, m, x2, y1, z1, x2, y1, z2, r, g, b);
        line(bb, m, x2, y1, z2, x1, y1, z2, r, g, b);
        line(bb, m, x1, y1, z2, x1, y1, z1, r, g, b);
        // atas
        line(bb, m, x1, y2, z1, x2, y2, z1, r, g, b);
        line(bb, m, x2, y2, z1, x2, y2, z2, r, g, b);
        line(bb, m, x2, y2, z2, x1, y2, z2, r, g, b);
        line(bb, m, x1, y2, z2, x1, y2, z1, r, g, b);
        // tiang
        line(bb, m, x1, y1, z1, x1, y2, z1, r, g, b);
        line(bb, m, x2, y1, z1, x2, y2, z1, r, g, b);
        line(bb, m, x2, y1, z2, x2, y2, z2, r, g, b);
        line(bb, m, x1, y1, z2, x1, y2, z2, r, g, b);
    }
}
