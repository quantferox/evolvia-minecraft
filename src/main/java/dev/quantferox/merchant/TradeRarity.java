package dev.quantferox.merchant;

/** Редкость сделки торговца. */
public enum TradeRarity {
  COMMON(60),
  UNCOMMON(30),
  RARE(10);

  /** Вес в выборке (проценты из дока). */
  public final int weight;

  TradeRarity(int weight) {
    this.weight = weight;
  }
}
