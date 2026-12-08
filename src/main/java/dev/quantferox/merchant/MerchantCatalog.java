package dev.quantferox.merchant;

import static net.minecraft.world.item.Items.*;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.trading.MerchantOffers;

/**
 * Каталог сделок торговца Evolvia (~60 сделок, PROPOSED — правь цены свободно).
 * Правило экономики: блоки из пула Magic Block не продаются — только принимаются.
 */
public final class MerchantCatalog {

  private static final List<TradeDef> ALL = List.of(
      // --- Саженцы и природа (Common) ---
      def(DIRT, 16, OAK_SAPLING, 2, 1, TradeRarity.COMMON),
      def(DIRT, 32, BIRCH_SAPLING, 2, 1, TradeRarity.COMMON),
      def(DIRT, 32, SPRUCE_SAPLING, 2, 1, TradeRarity.COMMON),
      def(OAK_LOG, 8, ACACIA_SAPLING, 2, 1, TradeRarity.COMMON),
      def(OAK_LOG, 8, DARK_OAK_SAPLING, 1, 1, TradeRarity.COMMON),
      def(GRAVEL, 8, CHERRY_SAPLING, 2, 2, TradeRarity.COMMON),
      def(GRAVEL, 16, MANGROVE_PROPAGULE, 2, 2, TradeRarity.COMMON),

      // --- Семена и еда (Common) ---
      def(DIRT, 8, WHEAT_SEEDS, 8, 1, TradeRarity.COMMON),
      def(DIRT, 16, PUMPKIN_SEEDS, 4, 1, TradeRarity.COMMON),
      def(DIRT, 16, MELON_SEEDS, 4, 1, TradeRarity.COMMON),
      def(DIRT, 16, BEETROOT_SEEDS, 4, 1, TradeRarity.COMMON),
      def(STONE, 8, POTATO, 4, 2, TradeRarity.COMMON),
      def(STONE, 8, CARROT, 4, 2, TradeRarity.COMMON),
      def(OAK_LOG, 4, APPLE, 4, 1, TradeRarity.COMMON),
      def(OAK_LOG, 4, BREAD, 4, 1, TradeRarity.COMMON),
      def(GRAVEL, 4, SWEET_BERRIES, 8, 2, TradeRarity.COMMON),

      // --- Жидкости (Common / Uncommon) ---
      def(STONE, 16, WATER_BUCKET, 1, 2, TradeRarity.COMMON),
      def(STONE, 32, MILK_BUCKET, 1, 2, TradeRarity.COMMON),
      def(IRON_ORE, 2, LAVA_BUCKET, 1, 7, TradeRarity.UNCOMMON),

      // --- Цветы и растения (Common) ---
      def(DIRT, 8, DANDELION, 4, 1, TradeRarity.COMMON),
      def(DIRT, 8, POPPY, 4, 1, TradeRarity.COMMON),
      def(DIRT, 8, CORNFLOWER, 4, 1, TradeRarity.COMMON),
      def(DIRT, 8, LILY_OF_THE_VALLEY, 4, 1, TradeRarity.COMMON),
      def(DIRT, 8, PEONY, 2, 1, TradeRarity.COMMON),
      def(DIRT, 8, BLUE_ORCHID, 4, 1, TradeRarity.COMMON),
      def(DIRT, 8, ORANGE_TULIP, 4, 1, TradeRarity.COMMON),
      def(DIRT, 8, OXEYE_DAISY, 4, 1, TradeRarity.COMMON),
      def(DIRT, 8, ALLIUM, 4, 1, TradeRarity.COMMON),
      def(STONE, 8, SUNFLOWER, 2, 2, TradeRarity.COMMON),
      def(STONE, 8, LILAC, 2, 2, TradeRarity.COMMON),
      def(STONE, 8, ROSE_BUSH, 2, 2, TradeRarity.COMMON),
      def(OAK_LOG, 4, BROWN_MUSHROOM, 4, 1, TradeRarity.COMMON),
      def(OAK_LOG, 4, RED_MUSHROOM, 4, 1, TradeRarity.COMMON),
      def(STONE, 16, CACTUS, 4, 2, TradeRarity.COMMON),
      def(STONE, 16, SUGAR_CANE, 8, 2, TradeRarity.COMMON),
      def(GRAVEL, 8, FERN, 4, 2, TradeRarity.COMMON),

      // --- Инструменты и утварь ---
      def(OAK_LOG, 4, FLINT_AND_STEEL, 1, 1, TradeRarity.COMMON),
      def(OAK_LOG, 6, SHEARS, 1, 1, TradeRarity.COMMON),
      def(OAK_LOG, 4, FISHING_ROD, 1, 1, TradeRarity.COMMON),
      def(IRON_ORE, 2, BUCKET, 3, 7, TradeRarity.COMMON),
      def(IRON_ORE, 3, COMPASS, 1, 7, TradeRarity.UNCOMMON),
      def(REDSTONE_ORE, 2, CLOCK, 1, 9, TradeRarity.UNCOMMON),
      TradeDef.book(GOLD_ORE, 6, 11, TradeRarity.UNCOMMON),
      TradeDef.book(DIAMOND_ORE, 5, 12, TradeRarity.RARE),

      // --- Строительные предметы (Common) ---
      def(OAK_LOG, 4, OAK_DOOR, 2, 1, TradeRarity.COMMON),
      def(OAK_LOG, 4, OAK_FENCE, 4, 1, TradeRarity.COMMON),
      def(OAK_LOG, 4, OAK_STAIRS, 4, 1, TradeRarity.COMMON),
      def(STONE, 8, STONE_SLAB, 6, 2, TradeRarity.COMMON),
      def(SAND, 8, GLASS, 8, 2, TradeRarity.COMMON),
      def(SAND, 16, GLASS_PANE, 16, 2, TradeRarity.COMMON),
      def(CLAY, 4, BRICK, 16, 5, TradeRarity.COMMON),
      def(CLAY, 8, TERRACOTTA, 8, 5, TradeRarity.COMMON),

      // --- Spawn Eggs (Uncommon) ---
      def(DIRT, 32, COW_SPAWN_EGG, 1, 1, TradeRarity.UNCOMMON),
      def(DIRT, 32, SHEEP_SPAWN_EGG, 1, 1, TradeRarity.UNCOMMON),
      def(OAK_LOG, 16, CHICKEN_SPAWN_EGG, 1, 1, TradeRarity.UNCOMMON),
      def(OAK_LOG, 16, PIG_SPAWN_EGG, 1, 1, TradeRarity.UNCOMMON),
      def(STONE, 32, RABBIT_SPAWN_EGG, 1, 2, TradeRarity.UNCOMMON),
      def(STONE, 32, VILLAGER_SPAWN_EGG, 1, 2, TradeRarity.UNCOMMON),
      def(IRON_ORE, 4, HORSE_SPAWN_EGG, 1, 7, TradeRarity.UNCOMMON),
      def(IRON_ORE, 4, WOLF_SPAWN_EGG, 1, 7, TradeRarity.UNCOMMON),
      def(GOLD_ORE, 3, CAT_SPAWN_EGG, 1, 11, TradeRarity.UNCOMMON),
      def(DIAMOND_ORE, 2, AXOLOTL_SPAWN_EGG, 1, 12, TradeRarity.UNCOMMON),
      def(AMETHYST_BLOCK, 2, FOX_SPAWN_EGG, 1, 20, TradeRarity.UNCOMMON),
      def(AMETHYST_BLOCK, 3, PANDA_SPAWN_EGG, 1, 20, TradeRarity.UNCOMMON),

      // --- Ресурсы Незера (Uncommon) ---
      def(NETHERRACK, 16, NETHER_BRICK, 8, 25, TradeRarity.UNCOMMON),
      def(GLOWSTONE, 4, GLOWSTONE_DUST, 4, 13, TradeRarity.UNCOMMON),
      def(NETHER_QUARTZ_ORE, 2, QUARTZ, 8, 28, TradeRarity.UNCOMMON),
      def(GILDED_BLACKSTONE, 2, GOLD_NUGGET, 8, 29, TradeRarity.UNCOMMON),

      // --- Ресурсы Энда (Rare) ---
      def(END_STONE, 12, END_PORTAL_FRAME, 1, 31, TradeRarity.RARE),
      def(SCULK, 8, CHORUS_FRUIT, 4, 32, TradeRarity.RARE),

      // --- Редкие (Rare) ---
      def(OBSIDIAN, 32, ELYTRA, 1, 23, TradeRarity.RARE),
      def(DIAMOND_ORE, 10, TOTEM_OF_UNDYING, 1, 12, TradeRarity.RARE),
      def(ANCIENT_DEBRIS, 2, NETHERITE_INGOT, 1, 30, TradeRarity.RARE),
      def(CRYING_OBSIDIAN, 6, RESPAWN_ANCHOR, 1, 24, TradeRarity.RARE)
  );

  private MerchantCatalog() {
  }

  private static TradeDef def(net.minecraft.world.level.ItemLike cost, int costN,
      net.minecraft.world.level.ItemLike result, int resultN,
      int stage, TradeRarity rarity) {
    return TradeDef.def(cost, costN, result, resultN, stage, rarity);
  }

  /** Все сделки, доступные на этапе stage. */
  public static List<TradeDef> availableFor(int stage) {
    List<TradeDef> out = new ArrayList<>();
    for (TradeDef t : ALL) {
      if (t.stage() <= stage) {
        out.add(t);
      }
    }
    return out;
  }

  /**
   * 10 случайных сделок: ~60% Common, ~30% Uncommon, ~10% Rare.
   * Выборка без повторов, где позволяет пул.
   */
  public static MerchantOffers selectOffers(int stage, RandomSource random,
      net.minecraft.core.HolderLookup.Provider registries) {
    List<TradeDef> pool = new ArrayList<>(availableFor(stage));
    MerchantOffers offers = new MerchantOffers();
    int count = Math.min(10, pool.size());
    for (int i = 0; i < count && !pool.isEmpty(); i++) {
      int roll = random.nextInt(100);
      TradeRarity wanted = roll < 60 ? TradeRarity.COMMON
          : roll < 90 ? TradeRarity.UNCOMMON
          : TradeRarity.RARE;
      List<TradeDef> byRarity = pool.stream()
          .filter(t -> t.rarity() == wanted).toList();
      if (byRarity.isEmpty()) {
        byRarity = pool; // на ранних этапах редких нет — берём что есть
      }
      TradeDef pick = byRarity.get(random.nextInt(byRarity.size()));
      offers.add(pick.toOffer(registries, random));
      pool.remove(pick);
    }
    return offers;
  }

  /** Сколько всего сделок в каталоге (для отладки). */
  public static int size() {
    return ALL.size();
  }
}
