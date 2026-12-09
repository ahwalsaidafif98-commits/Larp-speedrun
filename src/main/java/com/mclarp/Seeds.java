package com.mclarp;

import java.util.Random;

/**
 * Daftar seed untuk speedrun 1.16.1.
 *
 * PENTING: seed di bawah adalah KANDIDAT dan belum diverifikasi oleh pembuat mod.
 * Cek sendiri di dalam game (desa / ruined portal / lava dekat spawn, dll.), lalu
 * ganti atau tambah seed yang sudah kamu uji di array ini.
 */
public final class Seeds {
    public static final long[] SEEDS = {
        2483313382402348964L,
        -4530634556500121041L
    };

    private Seeds() {
    }

    public static long pick() {
        return SEEDS[new Random().nextInt(SEEDS.length)];
    }
}
