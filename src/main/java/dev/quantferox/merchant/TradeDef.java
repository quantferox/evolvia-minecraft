package dev.quantferox.merchant;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.level.ItemLike;

/**
 * Описание одной сделки: [N блоков из Magic Block] -> [M товара].
 * Книга чар — особый случай: выдаётся со случайным зачарованием.
 */
public record TradeDef(
    ItemLike cost, int costN,
    ItemLike result, int resultN,
    int stage, TradeRarity rarity,
    boolean enchantedBook) {

  /* ---- фабрики ---- */

  public static TradeDef def(ItemLike cost, int costN, ItemLike result, int resultN,
      int stage, TradeRarity rarity) {
    return new TradeDef(cost, costN, result, resultN, stage, rarity, false);
  }

  /** Сделка с зачарованной книгой (случайное зачарование, макс. уровень). */
  public static TradeDef book(ItemLike cost, int costN, int stage, TradeRarity rarity) {
    return new TradeDef(cost, costN, Items.ENCHANTED_BOOK, 1, stage, rarity, true);
  }

  /* ---- сборка ---- */

  /** Готовый MerchantOffer (одноразовый, как у бродячего торговца). */
  public net.minecraft.world.item.trading.MerchantOffer toOffer(
      HolderLookup.Provider registries, RandomSource random) {
    ItemStack offered = enchantedBook
        ? randomEnchantedBook(registries, random)
        : new ItemStack(result, resultN);
    ItemCost a = new ItemCost(cost, costN);
    return new net.minecraft.world.item.trading.MerchantOffer(
        a, java.util.Optional.empty(), offered, 0, 1, 0, 0.0F);
  }

  /** Книга со случайным зачарованием из реестра. */
  private static ItemStack randomEnchantedBook(
      HolderLookup.Provider registries, RandomSource random) {
    var lookup = registries.lookupOrThrow(Registries.ENCHANTMENT);
    var holders = lookup.listElements().toList();
    if (holders.isEmpty()) {
      return new ItemStack(Items.BOOK); // реестр пуст — обычная книга
    }
    var holder = holders.get(random.nextInt(holders.size()));
    int level = holder.value().getMaxLevel();
    ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
    ItemEnchantments.Mutable enchants =
        new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
    enchants.set(holder, level);
    book.set(DataComponents.STORED_ENCHANTMENTS, enchants.toImmutable());
    return book;
  }
}
