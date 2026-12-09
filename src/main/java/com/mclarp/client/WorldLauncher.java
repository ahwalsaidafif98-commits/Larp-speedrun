package com.mclarp.client;

import com.mclarp.RaceManager;
import com.mclarp.Seeds;
import net.minecraft.client.Minecraft;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.util.registry.DynamicRegistries;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.settings.DimensionGeneratorSettings;
import net.minecraft.resources.DatapackCodec;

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

        DynamicRegistries.Impl registries = DynamicRegistries.builtin();
        WorldSettings settings = new WorldSettings(name, GameType.SURVIVAL, false,
                Difficulty.NORMAL, false, new GameRules(), DatapackCodec.DEFAULT);
        DimensionGeneratorSettings gen = DimensionGeneratorSettings.makeDefault(
                registries.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY),
                registries.registryOrThrow(Registry.BIOME_REGISTRY),
                registries.registryOrThrow(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY))
                .withSeed(false, OptionalLong.of(seed));

        mc.createLevel(name, settings, registries, gen);
    }
}
