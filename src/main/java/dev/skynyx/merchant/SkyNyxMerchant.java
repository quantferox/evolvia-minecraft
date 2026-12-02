package dev.skynyx.merchant;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;

/**
 * Configures a WanderingTrader as the SkyNyx Merchant.
 * Identified by its unique custom name (no resource pack required).
 */
public final class SkyNyxMerchant {

    public static final String MERCHANT_NAME = "✦ SkyNyx Merchant ✦";

    private SkyNyxMerchant() {}

    public static void configure(WanderingTrader trader, ServerLevel level) {
        trader.setCustomName(Component.literal(MERCHANT_NAME));
        trader.setCustomNameVisible(true);
        trader.setPersistenceRequired();

        int stage = dev.skynyx.progression.ProgressionManager.get(level).getCurrentStageNumber();
        MerchantTradeProvider.assignTrades(trader, stage, level.getRandom());
    }

    /** Identifies our merchant by its unique custom name. */
    public static boolean isSkyNyxMerchant(WanderingTrader trader) {
        return trader.hasCustomName()
                && MERCHANT_NAME.equals(trader.getCustomName().getString());
    }
}
