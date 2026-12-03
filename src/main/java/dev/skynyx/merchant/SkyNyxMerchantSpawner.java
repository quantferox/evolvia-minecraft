package dev.skynyx.merchant;

import dev.skynyx.SkyNyxMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Handles spawning of the SkyNyx Merchant.
 * Spawns near the first online player so it lands on built platform, not in void.
 */
public final class SkyNyxMerchantSpawner {

    private SkyNyxMerchantSpawner() {}

    public static void trySpawn(ServerLevel level, BlockPos magicBlockPos) {
        // Check if merchant is already alive nearby
        boolean alreadyAlive = level.getEntitiesOfClass(
                WanderingTrader.class,
                AABB.ofSize(Vec3.atCenterOf(magicBlockPos), 64, 32, 64),
                SkyNyxMerchant::isSkyNyxMerchant
        ).stream().findAny().isPresent();

        if (alreadyAlive) {
            SkyNyxMod.LOGGER.info("[SkyNyx] Merchant spawn skipped — one is already alive.");
            return;
        }

        // Spawn near the first online player so it lands on their platform
        ServerPlayer nearestPlayer = level.getServer().getPlayerList()
                .getPlayers().stream()
                .filter(p -> p.level() == level)
                .findFirst()
                .orElse(null);

        if (nearestPlayer == null) {
            SkyNyxMod.LOGGER.info("[SkyNyx] No player found, merchant spawn deferred.");
            return;
        }

        // Find a solid block to stand on near the player
        BlockPos playerPos = nearestPlayer.blockPosition();
        BlockPos spawnPos  = findSolidGround(level, playerPos);

        spawnMerchant(level, spawnPos);
    }

    private static BlockPos findSolidGround(ServerLevel level, BlockPos playerPos) {
        // Try positions around the player (not on the magic block itself)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx == 0 && dz == 0) continue; // skip magic block position
                BlockPos candidate = playerPos.offset(dx, 0, dz);
                // Check floor is solid and space above is free
                if (!level.getBlockState(candidate.below()).isAir()
                        && level.getBlockState(candidate).isAir()
                        && level.getBlockState(candidate.above()).isAir()) {
                    return candidate;
                }
            }
        }
        // Fallback: directly adjacent to player
        return playerPos.offset(2, 0, 0);
    }

    private static void spawnMerchant(ServerLevel level, BlockPos spawnPos) {
        WanderingTrader trader = EntityTypes.WANDERING_TRADER.create(level, EntitySpawnReason.MOB_SUMMONED);
        if (trader == null) return;

        trader.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
        trader.setPersistenceRequired();

        SkyNyxMerchant.configure(trader, level);
        level.addFreshEntity(trader);

        SkyNyxMod.LOGGER.info("[SkyNyx] SkyNyx Merchant spawned at {}", spawnPos);
    }
}
