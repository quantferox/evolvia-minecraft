package dev.skynyx.client;

import dev.skynyx.client.hud.ProgressHudRenderer;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client-side mod entry point.
 * Responsibilities: register HUD renderers, client-side events.
 * No server/world logic here.
 */
public class SkyNyxClientMod implements ClientModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger("skynyx-client");

    @Override
    public void onInitializeClient() {
        LOGGER.info("[SkyNyx] Initializing client...");

        dev.skynyx.client.network.ClientPackets.register();
        ProgressHudRenderer.register();

        LOGGER.info("[SkyNyx] Client initialization complete.");
    }
}
