package dev.skynyx.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.List;

/**
 * The core SkyNyx mechanic block.
 *
 * <p>Break logic is handled via Fabric's {@code PlayerBlockBreakEvents.AFTER}
 * registered in {@link dev.skynyx.event.SkyNyxEventHandlers} — not via
 * overriding playerDestroy — because that gives us reliable access to the
 * post-break state without fighting MC's internal call chain.
 *
 * <p>Visual: uses stone texture as a stable placeholder. Dynamic "looks like
 * the next block" rendering is a future feature requiring a custom BEWR.
 */
public final class MagicBlock extends Block {

    public MagicBlock(Properties properties) {
        super(properties);
    }

    /**
     * Suppress default loot table drops — the event handler in
     * {@link dev.skynyx.event.SkyNyxEventHandlers} manually drops the
     * correct block from the progression pool.
     */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of();
    }
}
