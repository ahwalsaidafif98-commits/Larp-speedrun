package com.mclarp.client;

import com.mclarp.RaceManager;
import com.mclarp.Seeds;
import net.minecraft.client.Minecraft;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.server.IDynamicRegistries;
import net.minecraft.world.gen.settings.DimensionGeneratorSettings;
import net.minecraft.util.datafix.codec.DatapackCodec;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.OptionalLong;

/**
 * Membuat dunia singleplayer baru dengan seed speedrun, lalu memulai balapan.
 * Dipisah di satu kelas supaya mudah disesuaikan bila ada nama API yang berbeda.
 */
public final class WorldLauncher {

    private WorldLauncher() {
    }

    public static void start() {
        Minecraft mc = Minecraft.getInstance();
        long seed = Seeds.pick();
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
