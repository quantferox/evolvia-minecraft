package dev.skynyx.world;

import dev.skynyx.SkyNyxMod;

/**
 * SkyNyx world preset registration.
 *
 * <p>The preset is defined purely via data files:
 * <ul>
 *   <li>{@code data/skynyx/worldgen/world_preset/skynyx_skyblock.json} —
 *       flat generator with zero layers (void overworld, vanilla Nether and End)</li>
 *   <li>{@code data/skynyx/tags/worldgen/world_preset/normal.json} —
 *       adds the preset to the "normal" tab so it appears in the world creation screen</li>
 * </ul>
 *
 * <p>No code registration is required. This class is a documentation anchor only.
 */
public final class SkyNyxWorldPreset {

    private SkyNyxWorldPreset() {}

    public static void register() {
        // Nothing to do — preset is fully data-driven in MC 26.3.
        SkyNyxMod.LOGGER.info("[SkyNyx] World preset ready (data-driven).");
    }
}
