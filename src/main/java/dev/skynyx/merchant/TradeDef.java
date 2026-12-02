package dev.skynyx.merchant;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

import java.util.Optional;

/**
 * Immutable definition of a single trade entry in the catalog.
 * Uses MC 26.3 ItemCost API for MerchantOffer construction.
 */
public record TradeDef(
        ItemStack costA,
        ItemStack costB,     // may be EMPTY for single-cost trades
        ItemStack result,
        int maxUses,
        int xp,
        TradeRarity rarity,
        int minStage
) {
    public TradeDef {
        if (costA == null || costA.isEmpty())
            throw new IllegalArgumentException("costA must not be empty");
        if (result == null || result.isEmpty())
            throw new IllegalArgumentException("result must not be empty");
    }

    /** Convenience constructor for single-cost trades. */
    public TradeDef(ItemStack costA, ItemStack result, int maxUses, TradeRarity rarity, int minStage) {
        this(costA, ItemStack.EMPTY, result, maxUses, 1, rarity, minStage);
    }

    public MerchantOffer toOffer() {
        ItemCost costAItem = new ItemCost(costA.getItem(), costA.getCount());
        Optional<ItemCost> costBItem = costB.isEmpty()
                ? Optional.empty()
                : Optional.of(new ItemCost(costB.getItem(), costB.getCount()));
        return new MerchantOffer(costAItem, costBItem, result.copy(), maxUses, xp, 0.05f);
    }
}
