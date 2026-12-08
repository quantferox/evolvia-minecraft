package dev.quantferox.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import io.netty.buffer.ByteBuf;

/**
 * Пакет S->C: данные для HUD прогрессии.
 *
 * @param active   игрок сейчас в Верхнем мире Evolvia (HUD виден)
 * @param stage    текущий этап (1..32)
 * @param inStage  сломано внутри этапа
 * @param need     сколько нужно до следующего этапа
 * @param endless  бесконечный режим (>= 50000)
 * @param total    всего сломано за всё время
 */
public record EvolviaHudPayload(
    boolean active,
    int stage, int inStage, int need, boolean endless, int total)
    implements CustomPacketPayload {

  public static final CustomPacketPayload.Type<EvolviaHudPayload> TYPE =
      new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("evolvia", "hud"));

  public static final StreamCodec<ByteBuf, EvolviaHudPayload> CODEC =
      StreamCodec.composite(
          ByteBufCodecs.BOOL, EvolviaHudPayload::active,
          ByteBufCodecs.VAR_INT, EvolviaHudPayload::stage,
          ByteBufCodecs.VAR_INT, EvolviaHudPayload::inStage,
          ByteBufCodecs.VAR_INT, EvolviaHudPayload::need,
          ByteBufCodecs.BOOL, EvolviaHudPayload::endless,
          ByteBufCodecs.VAR_INT, EvolviaHudPayload::total,
          EvolviaHudPayload::new);

  /** Пакет "HUD выключен" — для ванильных миров и чужих измерений. */
  public static EvolviaHudPayload inactive() {
    return new EvolviaHudPayload(false, 1, 0, 50, false, 0);
  }

  public static void register() {
    PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
