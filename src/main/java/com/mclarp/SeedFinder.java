package com.mclarp;

import net.minecraft.util.SharedSeedRandom;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.provider.OverworldBiomeProvider;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.gen.settings.DimensionStructuresSettings;
import net.minecraft.world.gen.settings.StructureSeparationSettings;

import java.util.Random;

/**
 * Mencari seed acak yang bagus untuk speedrun, seperti seed terfilter di MCSR Ranked:
 * spawn bukan di laut, ada desa dan ruined portal yang dekat dengan spawn.
 * Struktur dihitung langsung dari seed (tanpa membuat dunia), jadi cepat.
 */
public final class SeedFinder {
    /** Jarak maksimum (blok dari 0,0) agar dianggap "dekat". */
    private static final int VILLAGE_MAX = 350;
    private static final int PORTAL_MAX = 400;
    private static final int GOOD_SCORE = 4;

    private SeedFinder() {
    }

    /** Cari seed bagus dalam batas waktu; bila tidak ada yang sempurna, pakai yang terbaik. */
    public static long find(long budgetMs) {
        Random rnd = new Random();
        long deadline = System.currentTimeMillis() + budgetMs;
        long best = rnd.nextLong();
        int bestScore = -1;
        while (System.currentTimeMillis() < deadline) {
            long seed = rnd.nextLong();
            int s = score(seed);
            if (s > bestScore) {
                bestScore = s;
                best = seed;
            }
            if (s >= GOOD_SCORE) {
                return seed;
            }
        }
        return best;
    }

    public static int score(long seed) {
        OverworldBiomeProvider bp = new OverworldBiomeProvider(seed, false, false);
        if (!landSpawn(bp)) {
            return 0;
        }
        int score = 1;
        int village = nearest(bp, seed, Structure.VILLAGE);
        int portal = nearest(bp, seed, Structure.RUINED_PORTAL);
        if (village <= VILLAGE_MAX) {
            score += 2;
            if (village <= 200) {
                score += 1;
            }
        }
        if (portal <= PORTAL_MAX) {
            score += 2;
            if (portal <= 250) {
                score += 1;
            }
        }
        return score;
    }

    /** Spawn dan sekitarnya tidak boleh laut/sungai. */
    private static boolean landSpawn(OverworldBiomeProvider bp) {
        int[][] pts = { {0, 0}, {8, 0}, {-8, 0}, {0, 8}, {0, -8} };
        int bad = 0;
        for (int[] p : pts) {
            Biome b = bp.getNoiseBiome(p[0], 16, p[1]);
            Biome.Category c = b.getBiomeCategory();
            if (c == Biome.Category.OCEAN || c == Biome.Category.RIVER) {
                bad++;
            }
        }
        return bad == 0;
    }

    /** Jarak (blok) struktur valid terdekat dari 0,0; besar sekali bila tidak ada. */
    private static int nearest(OverworldBiomeProvider bp, long seed, Structure<?> st) {
        StructureSeparationSettings ss = DimensionStructuresSettings.DEFAULTS.get(st);
        if (ss == null) {
            return Integer.MAX_VALUE;
        }
        SharedSeedRandom rand = new SharedSeedRandom();
        int spacing = ss.spacing();
        int range = (int) Math.ceil(450.0 / 16.0 / spacing) + 1;
        double best = Double.MAX_VALUE;
        for (int rx = -range; rx <= range; rx++) {
            for (int rz = -range; rz <= range; rz++) {
                ChunkPos cp = st.getPotentialFeatureChunk(ss, seed, rand, rx, rz);
                Biome biome = bp.getNoiseBiome((cp.x << 2) + 2, 0, (cp.z << 2) + 2);
                if (!biome.isValidStart(st)) {
                    continue;
                }
                double bx = cp.x * 16 + 8;
                double bz = cp.z * 16 + 8;
                double d = Math.sqrt(bx * bx + bz * bz);
                if (d < best) {
                    best = d;
                }
            }
        }
        return best == Double.MAX_VALUE ? Integer.MAX_VALUE : (int) best;
    }
}
