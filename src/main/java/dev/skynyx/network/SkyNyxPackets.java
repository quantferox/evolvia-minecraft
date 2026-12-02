package dev.skynyx.network;

import dev.skynyx.SkyNyxMod;
import dev.skynyx.progression.ProgressionManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * Registers and handles all SkyNyx network packets.
 */
public final class SkyNyxPackets {

    private SkyNyxPackets() {}

    public static void registerServer() {
        PayloadTypeRegistry.clientboundPlay().register(HudSyncPacket.TYPE, HudSyncPacket.STREAM_CODEC);
        SkyNyxMod.LOGGER.info("[SkyNyx] Packets registered.");
    }

    /**
     * Sends a HUD state update to the given player.
     * Call this whenever progression state changes.
     */
    public static void sendHudSync(ServerPlayer player, ServerLevel level) {
        ProgressionManager pm = ProgressionManager.get(level);
        HudSyncPacket packet = new HudSyncPacket(
                pm.getTotalMagicBreaks(),
                pm.getCurrentStageNumber(),
                pm.getNextStageThreshold(),
                pm.isEndless()
        );
        ServerPlayNetworking.send(player, packet);
    }
}
