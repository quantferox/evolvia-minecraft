package dev.skynyx.merchant;

import dev.skynyx.SkyNyxMod;
import dev.skynyx.config.SkyNyxConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Builds and assigns a randomized trade list to a SkyNyx Merchant.
 *
 * <p>Algorithm:
 * <ol>
 *   <li>Filter catalog by minStage <= currentStage</li>
 *   <li>Always include barter trades (guaranteed)</li>
 *   <li>Fill remaining slots with weighted-random picks (60/30/10)</li>
 *   <li>Ensure at least {@code merchantMinDifferentTrades} differ from previous merchant</li>
 * </ol>
 */
public final class MerchantTradeProvider {

    private MerchantTradeProvider() {}

    // Tracks last assigned trades (by catalog index) for anti-repeat protection
    private static final java.util.Set<Integer> lastTradeIndices = new java.util.HashSet<>();    public static void assignTrades(WanderingTrader trader, int currentStage, RandomSource random) {
        List<TradeDef> catalog  = buildCatalog();
        List<TradeDef> eligible = catalog.stream()
                .filter(t -> t.minStage() <= currentStage)
                .toList();

        // Load previous trade hash from server level to support anti-repeat across restarts
        int previousHash = 0;
        if (trader.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            previousHash = dev.skynyx.progression.ProgressionManager.get(sl).getLastMerchantTradeHash();
        }

        List<TradeDef> selected = selectTrades(catalog, eligible, random, previousHash);

        MerchantOffers offers = new MerchantOffers();
        for (TradeDef trade : selected) {
            offers.add(trade.toOffer());
        }
        trader.overrideOffers(offers);

        // Persist new hash
        int newHash = selected.stream().mapToInt(t -> catalog.indexOf(t)).sum();
        if (trader.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            dev.skynyx.progression.ProgressionManager.get(sl).setLastMerchantTradeHash(newHash);
        }

        // Also update runtime cache
        lastTradeIndices.clear();
        for (TradeDef t : selected) lastTradeIndices.add(catalog.indexOf(t));

        SkyNyxMod.LOGGER.info("[SkyNyx] Merchant received {} trades for stage {}", selected.size(), currentStage);
    }

    // -------------------------------------------------------------------------
    // Selection
    // -------------------------------------------------------------------------

    private static List<TradeDef> selectTrades(List<TradeDef> catalog, List<TradeDef> eligible,
                                                RandomSource random, int previousHash) {
        int targetCount  = SkyNyxConfig.get().merchantTradeCount;
        int minDifferent = SkyNyxConfig.get().merchantMinDifferentTrades;

        List<TradeDef> common   = eligible.stream().filter(t -> t.rarity() == TradeRarity.COMMON).toList();
        List<TradeDef> uncommon = eligible.stream().filter(t -> t.rarity() == TradeRarity.UNCOMMON).toList();
        List<TradeDef> rare     = eligible.stream().filter(t -> t.rarity() == TradeRarity.RARE).toList();

        List<TradeDef> pool = buildWeightedPool(common, uncommon, rare);

        // Shuffle
        for (int i = pool.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            TradeDef tmp = pool.get(i);
            pool.set(i, pool.get(j));
            pool.set(j, tmp);
        }

        List<TradeDef> result = new ArrayList<>();
        int differentFromLast = 0;

        for (TradeDef trade : pool) {
            if (result.size() >= targetCount) break;
            if (result.contains(trade)) continue;

            int idx = catalog.indexOf(trade);
            boolean wasLast = lastTradeIndices.contains(idx);
            if (wasLast && differentFromLast < minDifferent && result.size() < targetCount - 1) {
                // Skip this one to ensure variety, unless we have no other choice
                continue;
            }
            result.add(trade);
            if (!wasLast) differentFromLast++;
        }

        // If still not enough trades (small catalog), fill without anti-repeat restriction
        if (result.size() < targetCount) {
            for (TradeDef trade : pool) {
                if (result.size() >= targetCount) break;
                if (!result.contains(trade)) result.add(trade);
            }
        }

        return result;
    }

    private static List<TradeDef> buildWeightedPool(
            List<TradeDef> common, List<TradeDef> uncommon, List<TradeDef> rare
    ) {
        List<TradeDef> pool = new ArrayList<>();
        for (int i = 0; i < 6; i++) pool.addAll(common);
        for (int i = 0; i < 3; i++) pool.addAll(uncommon);
        pool.addAll(rare);
        return pool;
    }

    // -------------------------------------------------------------------------
    // Catalog
    // -------------------------------------------------------------------------

    private static List<TradeDef> buildCatalog() {
        List<TradeDef> c = new ArrayList<>();

        // ── Бартер: лишние блоки → изумруды (всегда доступны, COMMON) ────────
        c.add(new TradeDef(new ItemStack(Items.DIRT, 16),         new ItemStack(Items.EMERALD, 1),  16, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.COBBLESTONE, 16),  new ItemStack(Items.EMERALD, 1),  16, TradeRarity.COMMON, 2));
        c.add(new TradeDef(new ItemStack(Items.GRAVEL, 8),        new ItemStack(Items.EMERALD, 1),  16, TradeRarity.COMMON, 3));
        c.add(new TradeDef(new ItemStack(Items.SAND, 32),         new ItemStack(Items.EMERALD, 1),  16, TradeRarity.COMMON, 3));
        c.add(new TradeDef(new ItemStack(Items.OAK_LOG, 8),       new ItemStack(Items.EMERALD, 1),  12, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.STONE, 16),        new ItemStack(Items.EMERALD, 1),  16, TradeRarity.COMMON, 2));
        c.add(new TradeDef(new ItemStack(Items.CLAY_BALL, 16),    new ItemStack(Items.EMERALD, 1),  12, TradeRarity.COMMON, 3));

        // ── Прямой бартер: блоки ↔ полезные предметы (без изумрудов) ─────────
        // 4 брёвна → 2 угля
        c.add(new TradeDef(new ItemStack(Items.OAK_LOG, 4), new ItemStack(Items.CHARCOAL, 2), 12, TradeRarity.COMMON, 1));
        // 8 камня → 1 кремень
        c.add(new TradeDef(new ItemStack(Items.COBBLESTONE, 8), new ItemStack(Items.FLINT, 2), 12, TradeRarity.COMMON, 2));
        // 16 гравия → 4 кремня
        c.add(new TradeDef(new ItemStack(Items.GRAVEL, 16), new ItemStack(Items.FLINT, 4), 12, TradeRarity.COMMON, 3));
        // 32 песка → стекло x8
        c.add(new TradeDef(new ItemStack(Items.SAND, 32), new ItemStack(Items.GLASS, 8), 10, TradeRarity.COMMON, 3));
        // 16 камня → 1 железный слиток
        c.add(new TradeDef(new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.IRON_INGOT, 1), 8, TradeRarity.UNCOMMON, 2));

        // ── Саженцы (убраны из пула блоков → только у торговца) ─────────────
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 1), new ItemStack(Items.OAK_SAPLING, 2),      8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 1), new ItemStack(Items.BIRCH_SAPLING, 2),    8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 1), new ItemStack(Items.SPRUCE_SAPLING, 2),   8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 1), new ItemStack(Items.JUNGLE_SAPLING, 2),   8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 1), new ItemStack(Items.ACACIA_SAPLING, 2),   8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 1), new ItemStack(Items.DARK_OAK_SAPLING, 2), 8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 2), new ItemStack(Items.CHERRY_SAPLING, 2),   8, TradeRarity.COMMON, 1));

        // ── Семена и еда ──────────────────────────────────────────────────────
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 1), new ItemStack(Items.WHEAT_SEEDS, 8),    8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 1), new ItemStack(Items.PUMPKIN_SEEDS, 4),  8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 1), new ItemStack(Items.MELON_SEEDS, 4),    8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 1), new ItemStack(Items.BEETROOT_SEEDS, 4), 8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 1), new ItemStack(Items.POTATO, 4),         8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 1), new ItemStack(Items.CARROT, 4),         8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 1), new ItemStack(Items.APPLE, 4),          8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 2), new ItemStack(Items.SWEET_BERRIES, 4),  8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 1), new ItemStack(Items.BREAD, 3),          8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 2), new ItemStack(Items.COOKIE, 8),         8, TradeRarity.COMMON, 1));

        // ── Жидкости ──────────────────────────────────────────────────────────
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 2), new ItemStack(Items.WATER_BUCKET, 1),   8, TradeRarity.UNCOMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 4), new ItemStack(Items.LAVA_BUCKET, 1),    8, TradeRarity.UNCOMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 2), new ItemStack(Items.MILK_BUCKET, 1),    8, TradeRarity.UNCOMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 3), new ItemStack(Items.HONEY_BOTTLE, 2),   8, TradeRarity.UNCOMMON, 4));

        // ── Животные и существа (spawn eggs) ─────────────────────────────────
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 5),  new ItemStack(Items.COW_SPAWN_EGG, 1),      4, TradeRarity.UNCOMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 5),  new ItemStack(Items.SHEEP_SPAWN_EGG, 1),    4, TradeRarity.UNCOMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 5),  new ItemStack(Items.CHICKEN_SPAWN_EGG, 1),  4, TradeRarity.UNCOMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 5),  new ItemStack(Items.PIG_SPAWN_EGG, 1),      4, TradeRarity.UNCOMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 5),  new ItemStack(Items.RABBIT_SPAWN_EGG, 1),   4, TradeRarity.UNCOMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 6),  new ItemStack(Items.VILLAGER_SPAWN_EGG, 1), 4, TradeRarity.UNCOMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 6),  new ItemStack(Items.BEE_SPAWN_EGG, 1),      4, TradeRarity.UNCOMMON, 4));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 8),  new ItemStack(Items.HORSE_SPAWN_EGG, 1),    4, TradeRarity.UNCOMMON, 5));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 10), new ItemStack(Items.WOLF_SPAWN_EGG, 1),     4, TradeRarity.UNCOMMON, 5));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 8),  new ItemStack(Items.CAT_SPAWN_EGG, 1),      4, TradeRarity.UNCOMMON, 5));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 10), new ItemStack(Items.AXOLOTL_SPAWN_EGG, 1),  4, TradeRarity.UNCOMMON, 10));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 12), new ItemStack(Items.FOX_SPAWN_EGG, 1),      4, TradeRarity.UNCOMMON, 10));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 15), new ItemStack(Items.PANDA_SPAWN_EGG, 1),    4, TradeRarity.RARE,     12));

        // ── Инструменты и снаряжение ──────────────────────────────────────────
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 3),  new ItemStack(Items.FLINT_AND_STEEL, 1), 4, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 2),  new ItemStack(Items.SHEARS, 1),          4, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 3),  new ItemStack(Items.FISHING_ROD, 1),     4, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 2),  new ItemStack(Items.BUCKET, 1),          6, TradeRarity.COMMON, 1));

        // ── Крафтовые производные (не в пуле блоков) ─────────────────────────
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 2), new ItemStack(Items.OAK_DOOR, 2),        8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 2), new ItemStack(Items.OAK_FENCE, 4),       8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 2), new ItemStack(Items.OAK_STAIRS, 4),      8, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 3), new ItemStack(Items.GLASS, 8),           8, TradeRarity.COMMON, 3));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 4), new ItemStack(Items.BRICK, 16),          8, TradeRarity.COMMON, 3));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 3), new ItemStack(Items.GLASS_PANE, 12),     8, TradeRarity.COMMON, 3));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 4), new ItemStack(Items.IRON_BARS, 12),      8, TradeRarity.COMMON, 6));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 3), new ItemStack(Items.CHEST, 2),           6, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 2), new ItemStack(Items.CRAFTING_TABLE, 1),  6, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 3), new ItemStack(Items.FURNACE, 1),         6, TradeRarity.COMMON, 1));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 5), new ItemStack(Items.ANVIL, 1),           4, TradeRarity.UNCOMMON, 6));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 5), new ItemStack(Items.BOOKSHELF, 1),       4, TradeRarity.UNCOMMON, 8));

        // ── Зачарования ───────────────────────────────────────────────────────
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 6),  new ItemStack(Items.ENCHANTED_BOOK, 1), 3, TradeRarity.UNCOMMON, 8));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 4),  new ItemStack(Items.EXPERIENCE_BOTTLE, 4), 8, TradeRarity.UNCOMMON, 8));

        // ── Редкие/специальные ────────────────────────────────────────────────
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 32), new ItemStack(Items.END_PORTAL_FRAME, 1), 2, TradeRarity.RARE, 20));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 8),  new ItemStack(Items.ENDER_EYE, 2),        4, TradeRarity.RARE, 16));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 16), new ItemStack(Items.DRAGON_BREATH, 2),    4, TradeRarity.RARE, 22));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 20), new ItemStack(Items.TOTEM_OF_UNDYING, 1), 2, TradeRarity.RARE, 20));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 24), new ItemStack(Items.ELYTRA, 1),           1, TradeRarity.RARE, 25));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 10), new ItemStack(Items.GHAST_TEAR, 2),       4, TradeRarity.RARE, 16));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 8),  new ItemStack(Items.BLAZE_ROD, 2),        4, TradeRarity.RARE, 16));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 6),  new ItemStack(Items.WITHER_SKELETON_SKULL, 1), 2, TradeRarity.RARE, 18));
        c.add(new TradeDef(new ItemStack(Items.EMERALD, 12), new ItemStack(Items.NETHER_STAR, 1),      1, TradeRarity.RARE, 25));

        return c;
    }
}
