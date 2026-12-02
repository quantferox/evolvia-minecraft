package dev.skynyx.merchant;

/**
 * Rarity tier for a merchant trade.
 * Determines the probability of appearing in a merchant's random selection.
 *
 * <p>Weights (matches design doc):
 * <ul>
 *   <li>COMMON — 60%</li>
 *   <li>UNCOMMON — 30%</li>
 *   <li>RARE — 10%</li>
 * </ul>
 */
public enum TradeRarity {
    COMMON(60),
    UNCOMMON(30),
    RARE(10);

    public final int weight;

    TradeRarity(int weight) {
        this.weight = weight;
    }
}
