package dev.quantferox.merchant;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Спавнит SkyNyx/Evolvia-торговца рядом с игроком.
 * Модель — ванильный Wandering Trader, без лам, кастомное имя,
 * 10 случайных сделок из каталога.
 */
public final class EvolviaMerchantSpawner {

  public static final String MERCHANT_NAME = "✦ Evolvia Merchant ✦";

  private EvolviaMerchantSpawner() {
  }

  /** Есть ли уже живой торговец рядом с игроком (не спавнить пачками). */
  public static boolean merchantNearby(ServerLevel level, ServerPlayer player) {
    var found = level.getEntities(EntityTypes.WANDERING_TRADER, wt -> {
      if (!wt.isAlive()) {
        return false;
      }
      if (wt.distanceToSqr(player) > 48 * 48) {
        return false;
      }
      Component name = wt.getCustomName();
      return name != null && MERCHANT_NAME.equals(name.getString());
    });
    return !found.isEmpty();
  }

  /** Спавн торговца для игрока с учётом текущего этапа. */
  public static void spawn(ServerLevel level, ServerPlayer player, int stage) {
    WanderingTrader trader = new WanderingTrader(EntityTypes.WANDERING_TRADER, level);
    BlockPos spot = findSpot(level, player);
    trader.setPos(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
    trader.setCustomName(Component.literal(MERCHANT_NAME));
    trader.setCustomNameVisible(true);
    // подолгу не держим: временный, как в доке (полчаса)
    trader.setDespawnDelay(30 * 60 * 20);
    trader.overrideOffers(MerchantCatalog.selectOffers(stage, level.getRandom(),
        level.registryAccess()));
    if (level.addFreshEntity(trader)) {
      level.playSeededSound(null, spot.getX(), spot.getY(), spot.getZ(),
          SoundEvents.WANDERING_TRADER_TRADE, SoundSource.NEUTRAL, 1.0F, 1.0F,
          level.getRandom().nextLong());
    }
  }

  /**
   * Ищем свободное место в радиусе 8 блоков на уровне глаз игрока:
   * твёрдый блок под ногами + воздух на 2 уровня вверх. Нет места — вплотную.
   */
  private static BlockPos findSpot(ServerLevel level, ServerPlayer player) {
    BlockPos base = player.blockPosition();
    for (int r = 1; r <= 8; r++) {
      for (int dx = -r; dx <= r; dx++) {
        for (int dz = -r; dz <= r; dz++) {
          if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
            continue; // только кольцо радиуса r
          }
          BlockPos feet = base.offset(dx, 0, dz);
          BlockPos head = feet.above();
          BlockPos below = feet.below();
          BlockState belowState = level.getBlockState(below);
          if (!belowState.isAir() && belowState.isSolid()
              && level.getBlockState(feet).isAir()
              && level.getBlockState(head).isAir()) {
            return feet;
          }
        }
      }
    }
    return base; // вплотную к игроку
  }
}
