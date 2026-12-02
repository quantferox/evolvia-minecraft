package dev.skynyx.progression;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stateless utility that builds and samples the cumulative block pool for a given stage.
 * Uses MC 26.3 RandomSource (not java.util.Random).
 */
public final class BlockPool {

    private BlockPool() {}

    public static List<Block> poolForStage(int stageNumber) {
        List<Block> pool = new ArrayList<>();
        for (Stage stage : StageRegistry.all()) {
            if (stage.number() <= stageNumber) {
                pool.addAll(stage.newBlocks());
            }
        }
        return Collections.unmodifiableList(pool);
    }

    /**
     * Picks one random block from the cumulative pool of the given stage.
     *
     * @param stageNumber current stage number (1–32)
     * @param random      MC RandomSource (from level.getRandom())
     */
    public static Block randomBlock(int stageNumber, RandomSource random) {
        List<Block> pool = poolForStage(stageNumber);
        if (pool.isEmpty()) {
            throw new IllegalStateException("Block pool is empty for stage " + stageNumber);
        }
        return pool.get(random.nextInt(pool.size()));
    }
}
