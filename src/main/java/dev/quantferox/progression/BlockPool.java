package dev.quantferox.progression;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import dev.quantferox.world.EvolviaBaseGenerator;

/**
 * Накопительный пул блоков: все открытые этапы остаются доступными.
 * Выбор блока — равномерный рандом.
 */
public final class BlockPool {

  /** Позиция магического блока. */
  public static final BlockPos MAGIC_POS = new BlockPos(0, EvolviaBaseGenerator.MAGIC_Y, 0);
  /** Позиция бедрока-фундамента. */
  public static final BlockPos BEDROCK_POS = new BlockPos(0, EvolviaBaseGenerator.SEA_LEVEL, 0);

  /**
   * Блоки, которые в ванили требуют Silk Touch. Магический блок выдаёт их
   * самим блоком (эффект Silk Touch), а не дропом.
   */
  public static final List<String> SILK_TOUCH_BLOCKS = List.of(
      "minecraft:diamond_ore",
      "minecraft:sculk", "minecraft:sculk_sensor",
      "minecraft:sculk_catalyst", "minecraft:sculk_shrieker",
      "minecraft:amethyst_block", "minecraft:glowstone",
      "minecraft:sea_lantern", "minecraft:ice"
  );

  private BlockPool() {
  }

  /** id блока -> Block (null, если не найден). */
  public static Block block(String id) {
    return BuiltInRegistries.BLOCK.getValue(Identifier.parse(id));
  }

  /** id блока -> BlockState. */
  public static BlockState state(String id) {
    Block b = block(id);
    return b == null ? Blocks.AIR.defaultBlockState() : b.defaultBlockState();
  }

  /** Случайный блок из пула, доступного при таком числе ломаний. */
  public static String randomBlockId(int totalBreaks, RandomSource random) {
    List<String> pool = cumulativePool(totalBreaks);
    return pool.get(random.nextInt(pool.size()));
  }

  /** Все блоки всех открытых этапов (накопительно). */
  public static List<String> cumulativePool(int totalBreaks) {
    List<String> pool = new ArrayList<>();
    for (Stage s : StageRegistry.all()) {
      if (totalBreaks >= s.threshold()) {
        pool.addAll(s.blockIds());
      }
    }
    return pool;
  }

  /** Выдаёт ли этот блок сам себя (Silk Touch правило). */
  public static boolean isSilkTouchLike(String blockId) {
    return SILK_TOUCH_BLOCKS.contains(blockId);
  }
}
