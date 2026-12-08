package dev.quantferox.advancement;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/**
 * Выдача достижений Evolvia кодом (критерий "won" в JSON, триггер impossible).
 * Часть достижений срабатывает ванильными триггерами прямо из JSON
 * (first_trade, nether_portal, dragon_slayer, first_night, first_enchant,
 * beacon_active, kill_merchant) — сюда не входят.
 */
public final class EvolviaAdvancements {

  private EvolviaAdvancements() {
  }

  public static void award(ServerPlayer player, String name) {
    if (player.level().getServer() == null) {
      return;
    }
    Identifier id = Identifier.fromNamespaceAndPath("evolvia", "evolvia/" + name);
    AdvancementHolder holder = player.level().getServer().getAdvancements().get(id);
    if (holder != null) {
      player.getAdvancements().award(holder, "won");
    }
  }

  /** Вехи по числу ломаний магического блока. Вызывать после каждого ломания. */
  public static void checkBreakMilestones(ServerPlayer player,
      int totalBreaks, int stage) {
    if (totalBreaks >= 1) {
      award(player, "first_break");
    }
    if (totalBreaks >= 100) {
      award(player, "breaks_100");
    }
    if (totalBreaks >= 1_000) {
      award(player, "breaks_1000");
    }
    if (totalBreaks >= 10_000) {
      award(player, "breaks_10000");
    }
    if (totalBreaks >= 50_000) {
      award(player, "breaks_50000");
    }
    if (totalBreaks >= 100_000) {
      award(player, "breaks_100000");
    }
    if (stage >= 2) {
      award(player, "stone_age");
    }
    if (stage >= 7) {
      award(player, "iron_dawn");
    }
    if (stage >= 11) {
      award(player, "gold_rush");
    }
    if (stage >= 12) {
      award(player, "diamond_path");
    }
    if (stage >= 25) {
      award(player, "nether_visitor");
    }
    if (stage >= 31) {
      award(player, "end_traveler");
    }
    if (stage >= 32) {
      award(player, "deep_dark");
      award(player, "final_stage");
    }
    if (totalBreaks >= 50_000) {
      award(player, "endless");
    }
  }
}
