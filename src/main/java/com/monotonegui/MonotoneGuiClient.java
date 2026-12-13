package com.monotonegui;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.ObjectAllocator;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/**
 * While the player is in the configured dimension, runs a grayscale post effect over the
 * main framebuffer AFTER the HUD and any open screen (inventory, etc.) have been drawn.
 * That makes inventory/hotbar items, hearts, menus... monotone too.
 *
 * The dimension ID is read from  config/monotone_gui.txt  (first line), e.g.  mynamespace:my_dimension
 */
public class MonotoneGuiClient implements ClientModInitializer {
    public static final String MOD_ID = "monotone_gui";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final Identifier EFFECT_ID = Identifier.of(MOD_ID, "monotone_gui");
    private static final String DEFAULT_DIMENSION = "*";

    private static Identifier targetDimension = Identifier.of("mynamespace", "my_dimension");
    private static boolean effectBroken = false;
    private static boolean allDimensions = false; // config value "*"

    @Override
    public void onInitializeClient() {
        loadConfig();

        // In-game HUD (hotbar, held-item slots, hearts...)
        HudRenderCallback.EVENT.register((context, tickCounter) -> applyEffect(context));

        // Any screen (inventory, chests, menus...) - run after the screen has finished drawing
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) ->
                ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, tickDelta) ->
                        applyEffect(context)));
    }

    private static void applyEffect(DrawContext context) {
        if (effectBroken) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;
        if (!allDimensions && !client.world.getRegistryKey().getValue().equals(targetDimension)) return;

        try {
            // Make sure everything queued in the GUI so far is actually drawn before we post-process it
            context.draw();

            PostEffectProcessor processor = client.getShaderLoader()
                    .loadPostEffect(EFFECT_ID, Set.of(PostEffectProcessor.MAIN));
            if (processor != null) {
                processor.render(client.getFramebuffer(), ObjectAllocator.TRIVIAL);
            }
        } catch (Exception e) {
            effectBroken = true; // don't spam the log every frame
            LOGGER.error("Monotone GUI effect failed, disabling it until the game restarts", e);
        }
    }

    private static void loadConfig() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("monotone_gui.txt");
        try {
            if (!Files.exists(file)) {
                Files.writeString(file, DEFAULT_DIMENSION + System.lineSeparator(), StandardCharsets.UTF_8);
            }
            String line = Files.readAllLines(file, StandardCharsets.UTF_8).stream()
                    .map(String::trim).filter(l -> !l.isEmpty()).findFirst().orElse(DEFAULT_DIMENSION);
            if (line.equals("*")) {
                allDimensions = true;
                LOGGER.info("Monotone GUI will be active in ALL dimensions (test mode)");
                return;
            }
            Identifier id = Identifier.tryParse(line);
            if (id != null) {
                targetDimension = id;
            } else {
                LOGGER.warn("Invalid dimension id '{}' in {}", line, file);
            }
        } catch (IOException e) {
            LOGGER.warn("Could not read/write {}", file, e);
        }
        LOGGER.info("Monotone GUI will be active in dimension: {}", targetDimension);
    }
}
