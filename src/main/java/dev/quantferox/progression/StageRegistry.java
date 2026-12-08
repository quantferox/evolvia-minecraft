package dev.quantferox.progression;

import java.util.List;

/**
 * Все 32 этапа прогрессии + вспомогательные расчёты.
 * Чистые данные, без Minecraft-объектов — блоки по строковым id.
 */
public final class StageRegistry {

  public static final int FINAL_BREAKS = 50_000;
  public static final int STAGE_COUNT = 32;
  public static final String FIRST_BLOCK = "minecraft:dirt";

  private static final List<Stage> STAGES = List.of(
      new Stage(1, 0, List.of("minecraft:dirt", "minecraft:grass_block", "minecraft:oak_log")),
      new Stage(2, 50, List.of("minecraft:stone", "minecraft:cobblestone", "minecraft:gravel", "minecraft:sand")),
      new Stage(3, 150, List.of("minecraft:granite", "minecraft:diorite", "minecraft:andesite")),
      new Stage(4, 300, List.of("minecraft:deepslate", "minecraft:cobbled_deepslate", "minecraft:tuff", "minecraft:calcite")),
      new Stage(5, 500, List.of("minecraft:clay")),
      new Stage(6, 750, List.of("minecraft:coal_ore")),
      new Stage(7, 1_000, List.of("minecraft:iron_ore")),
      new Stage(8, 1_500, List.of("minecraft:copper_ore")),
      new Stage(9, 2_000, List.of("minecraft:redstone_ore")),
      new Stage(10, 2_750, List.of("minecraft:lapis_ore")),
      new Stage(11, 3_500, List.of("minecraft:gold_ore")),
      new Stage(12, 4_500, List.of("minecraft:diamond_ore")),
      new Stage(13, 6_000, List.of("minecraft:glowstone")),
      new Stage(14, 8_000, List.of("minecraft:magma_block")),
      new Stage(15, 10_000, List.of("minecraft:purpur_block", "minecraft:purpur_pillar")),
      new Stage(16, 12_000, List.of("minecraft:prismarine")),
      new Stage(17, 15_000, List.of("minecraft:sea_lantern")),
      new Stage(18, 18_000, List.of("minecraft:mycelium")),
      new Stage(19, 21_000, List.of("minecraft:podzol")),
      new Stage(20, 24_000, List.of("minecraft:amethyst_block")),
      new Stage(21, 27_000, List.of("minecraft:sponge", "minecraft:wet_sponge")),
      new Stage(22, 30_000, List.of("minecraft:dripstone_block", "minecraft:pointed_dripstone")),
      new Stage(23, 33_000, List.of("minecraft:obsidian")),
      new Stage(24, 36_000, List.of("minecraft:crying_obsidian")),
      new Stage(25, 39_000, List.of("minecraft:netherrack")),
      new Stage(26, 42_000, List.of("minecraft:soul_sand", "minecraft:soul_soil")),
      new Stage(27, 44_000, List.of("minecraft:basalt", "minecraft:blackstone")),
      new Stage(28, 46_000, List.of("minecraft:nether_quartz_ore")),
      new Stage(29, 47_000, List.of("minecraft:gilded_blackstone")),
      new Stage(30, 48_000, List.of("minecraft:ancient_debris")),
      new Stage(31, 49_000, List.of("minecraft:end_stone")),
      new Stage(32, 50_000, List.of("minecraft:sculk", "minecraft:sculk_sensor",
          "minecraft:sculk_catalyst", "minecraft:sculk_shrieker"))
  );

  private StageRegistry() {
  }

  /** Номер этапа, на котором игрок с таким количеством ломаний находится. */
  public static int stageFor(int totalBreaks) {
    int stage = 1;
    for (Stage s : STAGES) {
      if (totalBreaks >= s.threshold()) {
        stage = s.number();
      }
    }
    return Math.min(stage, STAGE_COUNT);
  }

  /** Этап по номеру (1..32). */
  public static Stage stage(int number) {
    return STAGES.get(Math.clamp(number, 1, STAGE_COUNT) - 1);
  }

  /** Все этапы. */
  public static List<Stage> all() {
    return STAGES;
  }

  /**
   * Прогресс внутри текущего этапа: сколько сломано от порога текущего этапа
   * и сколько нужно до порога следующего.
   */
  public static Progress progressFor(int totalBreaks) {
    int stage = stageFor(totalBreaks);
    int from = stage(stage).threshold();
    int to = stage < STAGE_COUNT ? stage(stage + 1).threshold() : FINAL_BREAKS;
    boolean endless = totalBreaks >= FINAL_BREAKS;
    return new Progress(stage, totalBreaks - from, to - from, endless, totalBreaks);
  }

  /** Данные для HUD. */
  public record Progress(int stage, int inStage, int need, boolean endless, int total) {
  }
}
