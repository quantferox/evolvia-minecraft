package dev.skynyx.progression;

import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * Immutable data record describing one progression stage.
 * Contains only data — no logic, no side effects.
 *
 * @param number         1-based stage number (1–32)
 * @param breakThreshold Total magic block breaks required to unlock this stage
 * @param newBlocks      Blocks added to the pool when this stage unlocks
 */
public record Stage(
        int number,
        int breakThreshold,
        List<Block> newBlocks
) {
    public Stage {
        if (number < 1) throw new IllegalArgumentException("Stage number must be >= 1");
        if (breakThreshold < 0) throw new IllegalArgumentException("Break threshold must be >= 0");
        newBlocks = List.copyOf(newBlocks); // defensive immutable copy
    }
}
