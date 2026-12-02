package dev.skynyx.merchant;

import dev.skynyx.SkyNyxMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Handles spawning of the SkyNyx Merchant near the magic block position.
 */
public final class SkyNyxMerchantSpawner {

    private SkyNyxMerchantSpawner() {}

    public static void trySpawn(ServerLevel level, BlockPos nearPos) {
        boolean alreadyAlive = level.getEntitiesOfClass(
                WanderingTrader.class,
                AABB.ofSize(Vec3.atCenterOf(nearPos), 32, 16, 32),
                SkyNyxMerchant::isSkyNyxMerchant
        ).stream().findAny().isPresent();

        if (alreadyAlive) {
            SkyNyxMod.LOGGER.info("[SkyNyx] Merchant spawn skipped — one is already alive.");
            return;
        }

        spawnMerchant(level, nearPos);
    }

    private static void spawnMerchant(ServerLevel level, BlockPos nearPos) {
        WanderingTrader trader = EntityTypes.WANDERING_TRADER.create(level, EntitySpawnReason.MOB_SUMMONED);
        if (trader == null) return;

        BlockPos spawnPos = nearPos.offset(2, 1, 2);
        trader.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);

        SkyNyxMerchant.configure(trader, level);
        level.addFreshEntity(trader);

        SkyNyxMod.LOGGER.info("[SkyNyx] SkyNyx Merchant spawned at {}", spawnPos);
    }
}
