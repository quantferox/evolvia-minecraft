package dev.skynyx.network;

import dev.skynyx.SkyNyxMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Server → Client packet: syncs progression state to the HUD renderer.
 */
public record HudSyncPacket(
        long    totalBreaks,
        int     currentStage,
        long    nextThreshold,
        boolean endless
) implements CustomPacketPayload {

    public static final Identifier ID = SkyNyxMod.id("hud_sync");
    public static final CustomPacketPayload.Type<HudSyncPacket> TYPE =
            new CustomPacketPayload.Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, HudSyncPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_LONG.cast(),  HudSyncPacket::totalBreaks,
                    ByteBufCodecs.VAR_INT.cast(),   HudSyncPacket::currentStage,
                    ByteBufCodecs.VAR_LONG.cast(),  HudSyncPacket::nextThreshold,
                    ByteBufCodecs.BOOL.cast(),      HudSyncPacket::endless,
                    HudSyncPacket::new
            );

    @Override
    public CustomPacketPayload.Type<HudSyncPacket> type() {
        return TYPE;
    }
}
