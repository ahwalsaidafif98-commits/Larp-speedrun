package com.mclarp.client;

import com.mclarp.RaceManager;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;

/** Rating Elo lokal (vs bot), disimpan di mclarp_elo.txt di folder game. */
public final class EloStore {
    private static final int START = 1000;
    private static final int K = 24;

    private EloStore() {
    }

    private static File file() {
        return new File(Minecraft.getInstance().gameDirectory, "mclarp_elo.txt");
    }

    public static int get() {
        try {
            File f = file();
            if (f.exists()) {
                String s = new String(Files.readAllBytes(f.toPath()), Charset.forName("UTF-8")).trim();
                return Integer.parseInt(s);
            }
        } catch (IOException e) {
            // pakai nilai awal
        } catch (NumberFormatException e) {
            // pakai nilai awal
        }
        return START;
    }

    /** Terapkan hasil balapan, kembalikan perubahan rating. */
    public static int apply(boolean win, RaceManager.Difficulty d) {
        int rating = get();
        double expected = 1.0 / (1.0 + Math.pow(10.0, (d.rating - rating) / 400.0));
        int delta = (int) Math.round(K * ((win ? 1.0 : 0.0) - expected));
        int next = Math.max(0, rating + delta);
        try {
            Files.write(file().toPath(), String.valueOf(next).getBytes(Charset.forName("UTF-8")));
        } catch (IOException e) {
            // gagal simpan: abaikan
        }
        return next - rating;
    }
}
