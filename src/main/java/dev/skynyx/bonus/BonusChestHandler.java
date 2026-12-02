package dev.skynyx.bonus;

import dev.skynyx.SkyNyxMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

import java.util.List;

/**
 * Handles both bonus chest triggers:
 * <ol>
 *   <li>Guaranteed on stage unlock — {@link #spawnGuaranteed}</li>
 *   <li>Random (32%) every 100 magic block breaks — {@link #spawnRandom}</li>
 * </ol>
 *
 * <p>After the chest is broken by the player, the magic block is restored
 * via {@link dev.skynyx.event.SkyNyxEventHandlers} (checks pos 0,70,0 on chest break).
 */
public final class BonusChestHandler {

    private BonusChestHandler() {}

    /** Guaranteed chest — called on every stage unlock. */
    public static void spawnGuaranteed(ServerLevel level, BlockPos pos, ServerPlayer player) {
        spawnChest(level, pos, player, true);
    }

    /** Random chest — called every 100 breaks with 32% chance (already rolled by caller). */
    public static void spawnRandom(ServerLevel level, BlockPos pos, ServerPlayer player) {
        spawnChest(level, pos, player, false);
    }

    // -------------------------------------------------------------------------

    private static void spawnChest(ServerLevel level, BlockPos pos, ServerPlayer player, boolean isStageReward) {
        level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());

        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            List<ItemStack> loot = BonusLootProvider.generateLoot(level, isStageReward);
            int slot = 0;
            for (ItemStack stack : loot) {
                if (slot >= chest.getContainerSize()) break;
                chest.setItem(slot++, stack);
            }
        }

        level.playSound(null, pos,
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                SoundSource.BLOCKS, 1.0f, 1.0f);

        // Title notification
        String title = isStageReward ? "§6§l✦ Сундук этапа! ✦" : "§b§l✦ Бонусный сундук! ✦";
        player.connection.send(new ClientboundSetTitlesAnimationPacket(5, 35, 15));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.literal(title)));

        SkyNyxMod.LOGGER.info("[SkyNyx] Bonus chest spawned at {} (stage reward: {})", pos, isStageReward);
    }
}
