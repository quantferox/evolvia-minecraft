package dev.skynyx;

import dev.skynyx.block.SkyNyxBlocks;
import dev.skynyx.config.SkyNyxConfig;
import dev.skynyx.event.SkyNyxEventHandlers;
import dev.skynyx.progression.StageRegistry;
import dev.skynyx.world.SkyNyxWorldPreset;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Server-side mod entry point.
 * Responsibilities: register blocks, events, world preset, load config.
 * No client-side logic here.
 */
public class SkyNyxMod implements ModInitializer {

    public static final String MOD_ID = "skynyx";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("[SkyNyx] Initializing SkyNyx Skyblock 3.0...");

        SkyNyxConfig.load();
        StageRegistry.initialize();
        SkyNyxBlocks.register();
        SkyNyxWorldPreset.register();
        dev.skynyx.network.SkyNyxPackets.registerServer();
        SkyNyxEventHandlers.register();
        LOGGER.info("[SkyNyx] Initialization complete.");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
