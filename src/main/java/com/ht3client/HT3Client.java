package com.ht3client;

import com.ht3client.features.CheatDetector;
import com.ht3client.features.CustomNametag;
import com.ht3client.gui.ModMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HT3Client implements ClientModInitializer {

    public static final String MOD_ID = "ht3client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ModConfig CONFIG = new ModConfig();

    private static KeyBinding menuKey;

    private static CheatDetector cheatDetector;
    private static CustomNametag customNametag;

    @Override
    public void onInitializeClient() {
        LOGGER.info("HT3 Client başlatılıyor...");

        cheatDetector = new CheatDetector();
        customNametag = new CustomNametag();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ht3client.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.ht3client"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.player != null) {
                    client.setScreen(new ModMenuScreen(null));
                }
            }
            if (client.player != null && client.world != null) {
                cheatDetector.tick(client);
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickDeltaManager) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null && client.world != null) {
                if (CONFIG.cheatDetectorEnabled) {
                    cheatDetector.renderHud(drawContext, client);
                }
            }
        });

        LOGGER.info("HT3 Client hazır!");
    }

    public static CheatDetector getCheatDetector() {
        return cheatDetector;
    }

    public static CustomNametag getCustomNametag() {
        return customNametag;
    }
}
