package dev.skynyx.client.network;

import dev.skynyx.client.hud.ProgressHudRenderer;
import dev.skynyx.network.HudSyncPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Client-side packet registration.
 * Receives HUD sync packets from the server.
 */
public final class ClientPackets {

    private ClientPackets() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(HudSyncPacket.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    ProgressHudRenderer.updateState(
                            payload.totalBreaks(),
                            payload.currentStage(),
                            payload.nextThreshold(),
                            payload.endless()
                    );
                }));
    }
}
