package com.mclarp.client;

import com.mclarp.RaceManager;
import com.mclarp.SeedFinder;
import net.minecraft.client.Minecraft;
import net.minecraft.server.IDynamicRegistries;
import net.minecraft.util.datafix.codec.DatapackCodec;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.gen.settings.DimensionGeneratorSettings;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.OptionalLong;

/**
 * Mencari seed acak yang bagus (di thread terpisah), lalu membuat dunia singleplayer baru
 * dan memulai balapan. Seed berbeda setiap kali.
 */
public final class WorldLauncher {
    private static final long SEARCH_BUDGET_MS = 4000L;
    private static volatile boolean searching = false;

    private WorldLauncher() {
    }

    public static boolean isSearching() {
        return searching;
    }

    public static void start() {
        if (searching) {
            return;
        }
        searching = true;
        final Minecraft mc = Minecraft.getInstance();
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                final long seed = SeedFinder.find(SEARCH_BUDGET_MS);
                mc.execute(new Runnable() {
                    @Override
                    public void run() {
                        searching = false;
                        create(mc, seed);
                    }
                });
            }
        }, "mclarp-seedfinder");
        t.setDaemon(true);
        t.start();
    }

    private static void create(Minecraft mc, long seed) {
        String name = "mclarp-" + new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());

        RaceManager.arm(seed);

        IDynamicRegistries.Impl registries = IDynamicRegistries.builtin();
        WorldSettings settings = new WorldSettings(name, GameType.SURVIVAL, false,
                Difficulty.NORMAL, false, new GameRules(), DatapackCodec.DEFAULT);
        DimensionGeneratorSettings gen = DimensionGeneratorSettings.makeDefault()
                .withSeed(false, OptionalLong.of(seed));

        mc.createLevel(name, settings, registries, gen);
    }
}
