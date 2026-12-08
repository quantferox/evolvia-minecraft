package dev.quantferox.event;

import java.util.Random;

import dev.quantferox.advancement.EvolviaAdvancements;
import dev.quantferox.bonus.BonusChestHandler;
import dev.quantferox.merchant.EvolviaMerchantSpawner;
import dev.quantferox.network.EvolviaHudPayload;
import dev.quantferox.progression.BlockPool;
import dev.quantferox.progression.StageRegistry;
import dev.quantferox.world.EvolviaBaseGenerator;
import dev.quantferox.world.EvolviaWorldData;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.PrimaryLevelData;

/**
 * Ядро механики Evolvia: магический блок на 0,70,0.
 *
 * BEFORE — блоки «как с Silk Touch»: отменяем ваниль, дропаем сам блок.
 * AFTER  — обычные блоки (ванильный дроп уже есть): сундук/следующий блок.
 *
 * Смена этапа: сундук вместо следующего блока, прогрессия заморожена,
 * пока сундук не сломан. Тик: самолечение блока, скан инвентаря.
 */
public final class EvolviaEventHandlers {

  /** Первое появление торговца (по доке — 32 блока, см. TODO: нет события постановки). */
  private static final int MERCHANT_UNLOCK_BREAKS = 32;
  /** Интервал спавнов торговца. */
  private static final int MERCHANT_INTERVAL = 100;
  /** Период редких проверок (2 секунды). */
  private static final int SLOW_TICK = 40;

  private static int tickCounter;

  private EvolviaEventHandlers() {
  }

  // ------------------------------------------------------------ регистрация

  public static void register() {
    PlayerBlockBreakEvents.BEFORE.register(EvolviaEventHandlers::beforeBreak);
    PlayerBlockBreakEvents.AFTER.register(EvolviaEventHandlers::afterBreak);
    ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
        onPlayerJoin(server, handler.getPlayer()));
    ServerLifecycleEvents.SERVER_STARTED.register(EvolviaEventHandlers::onServerStarted);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> EvolviaWorldData.invalidate());
    ServerTickEvents.END_SERVER_TICK.register(EvolviaEventHandlers::onEndTick);
    ServerPlayerEvents.AFTER_RESPAWN.register((oldP, newP, alive) -> onRespawn(newP));
    ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register(
        (player, oldLevel, newLevel) -> onDimensionChange(player, newLevel));
    ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
      if (entity instanceof ServerPlayer sp
          && entity.getY() < -30
          && entity.level().dimension() == Level.OVERWORLD) {
        EvolviaAdvancements.award(sp, "dont_fall");
      }
    });
  }

  // ------------------------------------------------------------ проверки

  /** Генератор — один из миров Evolvia? */
  private static boolean isEvolvia(ChunkGenerator generator) {
    return generator instanceof EvolviaBaseGenerator;
  }

  /** Уровень — наш Верхний мир? */
  private static boolean isEvolviaOverworld(Level level) {
    return level instanceof ServerLevel sl
        && sl.dimension() == Level.OVERWORLD
        && isEvolvia(sl.getChunkSource().getGenerator());
  }

  // ------------------------------------------------------------ события мира

  /** Спавн мира = платформа (0,71,0), ванильную -60 сносим. */
  private static void onServerStarted(MinecraftServer server) {
    ServerLevel overworld = server.overworld();
    if (!isEvolvia(overworld.getChunkSource().getGenerator())) {
      return;
    }
    forceWorldSpawn(overworld);
    removeVanillaVoidPlatform(overworld);
  }

  /** Смена измерения: HUD виден только в Верхнем мире Evolvia. */
  private static void onDimensionChange(ServerPlayer player, ServerLevel newLevel) {
    if (isEvolviaOverworld(newLevel)) {
      syncHud(player, EvolviaWorldData.get(player.level().getServer()));
    } else {
      ServerPlayNetworking.send(player, EvolviaHudPayload.inactive());
    }
  }

  /** Возрождение ниже -30 (ванильная платформа) — перенос на нашу. */
  private static void onRespawn(ServerPlayer player) {
    if (player.level() instanceof ServerLevel sl
        && isEvolvia(sl.getChunkSource().getGenerator())
        && player.getY() < -30) {
      teleportToPlatform(sl, player);
    }
  }

  /** Медленный тик: самолечение магического блока + скан инвентарей. */
  private static void onEndTick(MinecraftServer server) {
    if (++tickCounter % SLOW_TICK != 0) {
      return;
    }
    ServerLevel overworld = server.overworld();
    if (!isEvolvia(overworld.getChunkSource().getGenerator())) {
      return;
    }

    healMagicBlock(overworld, EvolviaWorldData.get(server));

    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      if (player.isAlive() && player.getInventory().hasAnyMatching(
          stack -> stack.is(Items.END_PORTAL_FRAME))) {
        EvolviaAdvancements.award(player, "portal_frame");
      }
    }
  }

  /** Магический блок обязан существовать (и быть сундуком во время заморозки). */
  private static void healMagicBlock(ServerLevel overworld, EvolviaWorldData data) {
    try {
      BlockState at = overworld.getBlockState(BlockPool.MAGIC_POS);
      if (data.chestPending) {
        if (!at.is(Blocks.CHEST)) {
          BonusChestHandler.placeChest(overworld, BlockPool.MAGIC_POS,
              new Random(overworld.getRandom().nextLong()));
        }
      } else if (at.isAir()) {
        placeNextBlock(overworld, data);
        data.save(overworld.getServer());
      }
    } catch (Exception e) {
      // чанк 0,0 не загружен — пропускаем до следующего цикла
    }
  }

  /** Вход игрока: спавн, HUD, приветствие (один раз за мир). */
  private static void onPlayerJoin(MinecraftServer server, ServerPlayer player) {
    ServerLevel overworld = server.overworld();
    if (!isEvolvia(overworld.getChunkSource().getGenerator())) {
      ServerPlayNetworking.send(player, EvolviaHudPayload.inactive()); // чужой мир: HUD гасим
      return;
    }
    EvolviaWorldData data = EvolviaWorldData.get(server);

    forceWorldSpawn(overworld);
    removeVanillaVoidPlatform(overworld);
    syncHud(player, data);

    if (!data.welcomeShown) {
      data.welcomeShown = true;
      data.save(server);
      teleportToPlatform(overworld, player);
      sendWelcome(overworld, player);
    }
    EvolviaAdvancements.award(player, "root");
  }

  // ------------------------------------------------------------ ломание

  private static boolean beforeBreak(Level level, Player player,
      BlockPos pos, BlockState state, BlockEntity be) {
    if (!isEvolviaOverworld(level) || !pos.equals(BlockPool.MAGIC_POS)) {
      return true;
    }
    ServerLevel sl = (ServerLevel) level;
    EvolviaWorldData data = EvolviaWorldData.get(sl.getServer());

    // Сундук-заморозку ломаем по-ванильному, AFTER разморозит
    if (state.is(Blocks.CHEST) && data.chestPending) {
      return true;
    }

    // Блоки «как с Silk Touch»: дроп = сам блок
    if (BlockPool.isSilkTouchLike(idOfBlock(state))) {
      sl.addFreshEntity(new ItemEntity(sl,
          pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
          new ItemStack(state.getBlock())));
      sl.removeBlock(pos, false);
      advance(sl, player, data);
      return false;
    }
    return true;
  }

  private static void afterBreak(Level level, Player player,
      BlockPos pos, BlockState state, BlockEntity be) {
    if (!isEvolviaOverworld(level) || !pos.equals(BlockPool.MAGIC_POS)) {
      return;
    }
    ServerLevel sl = (ServerLevel) level;
    EvolviaWorldData data = EvolviaWorldData.get(sl.getServer());

    if (state.is(Blocks.CHEST) && data.chestPending) {
      data.chestPending = false;
      placeNextBlock(sl, data);
      data.save(sl.getServer());
      return;
    }
    advance(sl, player, data);
  }

  // ------------------------------------------------------------ прогрессия

  /** Сломали магический блок: счёт, следующий блок, сундук, торговец, HUD. */
  private static void advance(ServerLevel level, Player player, EvolviaWorldData data) {
    int oldStage = StageRegistry.stageFor(data.totalMagicBreaks);
    data.totalMagicBreaks++;
    int newStage = StageRegistry.stageFor(data.totalMagicBreaks);

    if (data.nextBlockId == null) {
      data.nextBlockId = StageRegistry.FIRST_BLOCK;
    }
    String toPlaceNow = data.nextBlockId;
    data.nextBlockId = BlockPool.randomBlockId(data.totalMagicBreaks, level.getRandom());

    boolean stageChanged = newStage > oldStage && oldStage < StageRegistry.STAGE_COUNT;

    if (stageChanged) {
      data.currentStage = newStage;
      if (BonusChestHandler.placeChest(level, BlockPool.MAGIC_POS,
          new Random(level.getRandom().nextLong()))) {
        data.chestPending = true; // прогрессия заморожена до ломания сундука
      } else {
        placeNextBlockId(level, toPlaceNow);
      }
    } else if (!data.chestPending) {
      placeNextBlockId(level, toPlaceNow);
    }

    data.save(level.getServer());

    if (!(player instanceof ServerPlayer sp)) {
      return;
    }

    if (stageChanged) {
      sp.sendSystemMessage(Component.literal(
          "✦ Этап " + newStage + " / " + StageRegistry.STAGE_COUNT + " достигнут!"));
    }

    EvolviaAdvancements.checkBreakMilestones(sp, data.totalMagicBreaks, newStage);
    trySpawnMerchant(level, sp, data, newStage);
    syncHud(sp, data);
  }

  /** Первое появление торговца и далее каждые N ломаний. */
  private static void trySpawnMerchant(ServerLevel level, ServerPlayer sp,
      EvolviaWorldData data, int stage) {
    if (!data.merchantUnlocked) {
      if (data.totalMagicBreaks < MERCHANT_UNLOCK_BREAKS) {
        return;
      }
      data.merchantUnlocked = true;
      data.save(level.getServer());
      EvolviaMerchantSpawner.spawn(level, sp, stage);
      sp.sendSystemMessage(Component.literal(
          "✦ Evolvia Merchant прибыл! Поторгуй, пока он рядом."));
      EvolviaAdvancements.award(sp, "builder_start");
    } else if (data.totalMagicBreaks % MERCHANT_INTERVAL == 0
        && !EvolviaMerchantSpawner.merchantNearby(level, sp)) {
      EvolviaMerchantSpawner.spawn(level, sp, stage);
      sp.sendSystemMessage(Component.literal("✦ Evolvia Merchant снова здесь."));
    }
  }

  /** Ставит блок с указанным id на место магического. */
  private static void placeNextBlockId(ServerLevel level, String blockId) {
    level.setBlock(BlockPool.MAGIC_POS, BlockPool.state(blockId), 3);
  }

  /** Ставит отложенный следующий блок и выбирает новый. */
  private static void placeNextBlock(ServerLevel level, EvolviaWorldData data) {
    placeNextBlockId(level, data.nextBlockId);
    data.nextBlockId = BlockPool.randomBlockId(data.totalMagicBreaks, level.getRandom());
  }

  private static String idOfBlock(BlockState state) {
    return state.getBlock().builtInRegistryHolder().unwrapKey()
        .map(k -> k.identifier().toString()).orElse(null);
  }

  // ------------------------------------------------------------ спавн/утилиты

  /** Точка спавна мира — наша платформа (0,71,0). */
  private static void forceWorldSpawn(ServerLevel overworld) {
    var respawn = LevelData.RespawnData.of(
        Level.OVERWORLD, BlockPool.MAGIC_POS.above(), 0.0F, 0.0F);
    overworld.setRespawnData(respawn);
    if (overworld.getLevelData() instanceof PrimaryLevelData pld) {
      pld.setSpawn(respawn);
    }
  }

  /** Сносит ванильную каменную платформу около 0,-60,0. */
  private static void removeVanillaVoidPlatform(ServerLevel overworld) {
    try {
      for (int x = -6; x <= 6; x++) {
        for (int z = -6; z <= 6; z++) {
          for (int y = overworld.getMinY(); y <= -50; y++) {
            BlockPos pos = new BlockPos(x, y, z);
            if (overworld.getBlockState(pos).is(Blocks.STONE)) {
              overworld.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            }
          }
        }
      }
    } catch (Exception e) {
      // чанк не готов — попробуем при следующем join
    }
  }

  /** Телепорт игрока на платформу. */
  private static void teleportToPlatform(ServerLevel level, ServerPlayer player) {
    player.teleportTo(level,
        0.5, BlockPool.MAGIC_POS.above().getY(), 0.5,
        java.util.Set.of(), 0.0F, 0.0F, true);
  }

  private static void syncHud(ServerPlayer player, EvolviaWorldData data) {
    StageRegistry.Progress p = StageRegistry.progressFor(data.totalMagicBreaks);
    ServerPlayNetworking.send(player, new EvolviaHudPayload(
        true, p.stage(), p.inStage(), p.need(), p.endless(), p.total()));
  }

  // ------------------------------------------------------------ приветствие

  private static void sendWelcome(ServerLevel level, ServerPlayer player) {
    player.connection.send(new ClientboundSetTitleTextPacket(
        Component.literal("✦ Evolvia Skyblock 3.0 ✦")
            .withStyle(ChatFormatting.GOLD)));
    player.connection.send(new ClientboundSetSubtitleTextPacket(
        Component.literal("Добро пожаловать в пустоту. Начни с одного блока.")));
    player.sendSystemMessage(Component.literal(
        "✦ Добро пожаловать в Evolvia! Ломай магический блок — мир вырастет из одного блока."));
    player.sendSystemMessage(Component.literal(
        "✦ Поставь 32 блока — придёт Торговец. Обменяй блоки на семена, яйца и не только."));
    player.sendSystemMessage(Component.literal(
        "✦ Впереди 32 этапа прогрессии. Финал — 50 000 ломаний и режим Endless."));

    for (int i = 0; i < 3; i++) {
      level.addFreshEntity(new FireworkRocketEntity(level,
          player.getX() + (i - 1) * 2.5, player.getY() + 1,
          player.getZ() + 2.0, new ItemStack(Items.FIREWORK_ROCKET)));
    }
  }
}
