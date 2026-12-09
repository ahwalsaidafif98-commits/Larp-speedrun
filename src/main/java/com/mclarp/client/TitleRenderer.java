package com.mclarp.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.FontRenderer;

/** Judul "LARPRUN" dengan gradasi kuning ke hijau. */
public final class TitleRenderer {
    public static final String TITLE = "LARPRUN";

    private static final int YELLOW = 0xFFE81A;
    private static final int GREEN = 0x4CFF3A;

    private TitleRenderer() {
    }

    /** Menggambar teks gradasi, rata tengah di cx. y = tepi atas teks (sebelum diskalakan). */
    public static void draw(MatrixStack ms, FontRenderer font, String text, float cx, float y, float scale) {
        ms.pushPose();
        ms.translate(cx, y, 0.0F);
        ms.scale(scale, scale, 1.0F);
        float x = -font.width(text) / 2.0F;
        int n = text.length();
        for (int i = 0; i < n; i++) {
            String ch = text.substring(i, i + 1);
            float t = n > 1 ? i / (float) (n - 1) : 0.0F;
            font.drawShadow(ms, ch, x, 0.0F, lerp(YELLOW, GREEN, t));
            x += font.width(ch);
        }
        ms.popPose();
    }

    private static int lerp(int a, int b, float t) {
        int r = (int) (((a >> 16) & 0xFF) + (((b >> 16) & 0xFF) - ((a >> 16) & 0xFF)) * t);
        int g = (int) (((a >> 8) & 0xFF) + (((b >> 8) & 0xFF) - ((a >> 8) & 0xFF)) * t);
        int bl = (int) ((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * t);
        return (r << 16) | (g << 8) | bl;
    }
}
