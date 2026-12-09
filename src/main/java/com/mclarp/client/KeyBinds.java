package com.mclarp.client;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.glfw.GLFW;

public final class KeyBinds {
    public static final String CATEGORY = "key.categories.mclarp";

    public static final KeyBinding NIGHT_VISION =
            new KeyBinding("key.mclarp.night_vision", GLFW.GLFW_KEY_N, CATEGORY);
    public static final KeyBinding ESP =
            new KeyBinding("key.mclarp.esp", GLFW.GLFW_KEY_X, CATEGORY);
    public static final KeyBinding ESP_MODE =
            new KeyBinding("key.mclarp.esp_mode", GLFW.GLFW_KEY_Z, CATEGORY);

    private KeyBinds() {
    }

    public static void register() {
        ClientRegistry.registerKeyBinding(NIGHT_VISION);
        ClientRegistry.registerKeyBinding(ESP);
        ClientRegistry.registerKeyBinding(ESP_MODE);
    }
}
