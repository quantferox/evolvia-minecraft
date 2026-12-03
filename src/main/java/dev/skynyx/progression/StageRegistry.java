package dev.skynyx.progression;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Registry of all 32 progression stages.
 * Pure data — registers the full stage list once on startup.
 * No game logic lives here.
 */
public final class StageRegistry {

    private static final List<Stage> STAGES = new ArrayList<>();

    private StageRegistry() {}

    public static void initialize() {
        STAGES.clear();
        buildStages();
    }

    /** Returns an unmodifiable ordered list of all stages. */
    public static List<Stage> all() {
        return Collections.unmodifiableList(STAGES);
    }

    /** Returns the stage with the given 1-based number, or throws if not found. */
    public static Stage get(int number) {
        return STAGES.stream()
                .filter(s -> s.number() == number)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No stage with number: " + number));
    }

    // -------------------------------------------------------------------------
    // Stage definitions — matches SKYNYX_DESIGN_DOC.md exactly
    // Block lists will be completed when MC 26.3 registry is verified during coding.
    // -------------------------------------------------------------------------

    private static void buildStages() {
        // Stage 1 — threshold 0
        // Saplings removed — they are items, not blocks; available via merchant
        add(1, 0, List.of(
                Blocks.DIRT,
                Blocks.GRASS_BLOCK,
                Blocks.OAK_LOG,
                Blocks.BIRCH_LOG,
                Blocks.SPRUCE_LOG,
                Blocks.JUNGLE_LOG,
                Blocks.ACACIA_LOG,
                Blocks.DARK_OAK_LOG,
                Blocks.MANGROVE_LOG,
                Blocks.CHERRY_LOG
        ));

        // Stage 2 — threshold 50
        add(2, 50, List.of(
                Blocks.COBBLESTONE,
                Blocks.STONE
        ));

        // Stage 3 — threshold 100
        add(3, 100, List.of(
                Blocks.GRAVEL,
                Blocks.SAND,
                Blocks.RED_SAND,
                Blocks.CLAY,
                Blocks.SANDSTONE,
                Blocks.RED_SANDSTONE
        ));

        // Stage 4 — threshold 200
        add(4, 200, List.of(
                Blocks.DANDELION,
                Blocks.POPPY,
                Blocks.BLUE_ORCHID,
                Blocks.ALLIUM,
                Blocks.AZURE_BLUET,
                Blocks.RED_TULIP,
                Blocks.ORANGE_TULIP,
                Blocks.WHITE_TULIP,
                Blocks.PINK_TULIP,
                Blocks.OXEYE_DAISY,
                Blocks.CORNFLOWER,
                Blocks.LILY_OF_THE_VALLEY,
                Blocks.SUNFLOWER,
                Blocks.LILAC,
                Blocks.ROSE_BUSH,
                Blocks.PEONY,
                Blocks.FERN,
                Blocks.DEAD_BUSH,
                Blocks.BROWN_MUSHROOM,
                Blocks.RED_MUSHROOM,
                Blocks.CACTUS,
                Blocks.SUGAR_CANE
        ));

        // Stage 5 — threshold 350
        add(5, 350, List.of(
                Blocks.COAL_ORE,
                Blocks.DEEPSLATE_COAL_ORE,
                Blocks.COAL_BLOCK
        ));

        // Stage 6 — threshold 500
        add(6, 500, List.of(
                Blocks.IRON_ORE,
                Blocks.DEEPSLATE_IRON_ORE,
                Blocks.COPPER_ORE,
                Blocks.DEEPSLATE_COPPER_ORE
        ));

        // Stage 7 — threshold 750
        add(7, 750, List.of(
                Blocks.GOLD_ORE,
                Blocks.DEEPSLATE_GOLD_ORE
        ));

        // Stage 8 — threshold 1000
        add(8, 1_000, List.of(
                Blocks.LAPIS_ORE,
                Blocks.DEEPSLATE_LAPIS_ORE,
                Blocks.REDSTONE_ORE,
                Blocks.DEEPSLATE_REDSTONE_ORE
        ));

        // Stage 9 — threshold 1500
        // Only raw/cobbled deepslate — polished/bricks/tiles/chiseled are crafted derivatives
        add(9, 1_500, List.of(
                Blocks.DEEPSLATE,
                Blocks.COBBLED_DEEPSLATE
        ));

        // Stage 10 — threshold 2000
        add(10, 2_000, List.of(
                Blocks.TUFF,
                Blocks.CALCITE,
                Blocks.DRIPSTONE_BLOCK,
                Blocks.POINTED_DRIPSTONE
        ));

        // Stage 11 — threshold 2750
        add(11, 2_750, List.of(
                Blocks.MOSS_BLOCK,
                Blocks.AZALEA,
                Blocks.FLOWERING_AZALEA,
                Blocks.ROOTED_DIRT
        ));

        // Stage 12 — threshold 3500
        // COPPER_BLOCK is WeatheringCopperCollection<Block> in MC 26.3
        // Access individual oxidation stages via .weathering().unaffected() etc.
        add(12, 3_500, List.of(
                Blocks.AMETHYST_BLOCK,
                Blocks.COPPER_BLOCK.weathering().unaffected(),   // unoxidised copper
                Blocks.COPPER_BLOCK.weathering().exposed(),      // exposed copper
                Blocks.COPPER_BLOCK.weathering().weathered(),    // weathered copper
                Blocks.COPPER_BLOCK.weathering().oxidized(),     // oxidised copper
                Blocks.IRON_BLOCK,
                Blocks.GOLD_BLOCK,
                Blocks.LAPIS_BLOCK,
                Blocks.REDSTONE_BLOCK
        ));

        // Stage 13 — threshold 4500
        add(13, 4_500, List.of(
                Blocks.DIAMOND_ORE,
                Blocks.DEEPSLATE_DIAMOND_ORE,
                Blocks.EMERALD_ORE,
                Blocks.DEEPSLATE_EMERALD_ORE
        ));

        // Stage 14 — threshold 6000
        // Unlocks AFTER diamond ore (player can now craft diamond pickaxe)
        add(14, 6_000, List.of(
                Blocks.OBSIDIAN,
                Blocks.CRYING_OBSIDIAN
        ));

        // Stage 15 — threshold 8000
        add(15, 8_000, List.of(
                Blocks.MAGMA_BLOCK,
                Blocks.BASALT,
                Blocks.SMOOTH_BASALT,
                Blocks.MUDDY_MANGROVE_ROOTS
        ));

        // Stage 16 — threshold 12000 — first Nether blocks
        add(16, 12_000, List.of(
                Blocks.NETHERRACK,
                Blocks.SOUL_SAND,
                Blocks.SOUL_SOIL,
                Blocks.NETHER_QUARTZ_ORE
        ));

        // Stage 17 — threshold 16000
        add(17, 16_000, List.of(
                Blocks.BLACKSTONE,
                Blocks.GILDED_BLACKSTONE,
                Blocks.NETHER_GOLD_ORE,
                Blocks.NETHER_BRICKS,
                Blocks.RED_NETHER_BRICKS
        ));

        // Stage 18 — threshold 18000
        // Ancient Debris unlocks AFTER gold ore (needs diamond pickaxe)
        add(18, 18_000, List.of(
                Blocks.ANCIENT_DEBRIS,
                Blocks.CRIMSON_STEM,
                Blocks.WARPED_STEM,
                Blocks.CRIMSON_NYLIUM,
                Blocks.WARPED_NYLIUM,
                Blocks.GLOWSTONE
        ));

        // Stage 19 — threshold 20000
        add(19, 20_000, List.of(
                Blocks.RED_MUSHROOM_BLOCK,
                Blocks.BROWN_MUSHROOM_BLOCK,
                Blocks.MUSHROOM_STEM,
                Blocks.SHROOMLIGHT,
                Blocks.NETHER_WART_BLOCK,
                Blocks.WARPED_WART_BLOCK
        ));

        // Stage 20 — threshold 22000
        // END_STONE_BRICKS excluded — crafted derivative
        add(20, 22_000, List.of(
                Blocks.END_STONE
        ));

        // Stage 21 — threshold 24000
        add(21, 24_000, List.of(
                Blocks.CHORUS_PLANT,
                Blocks.CHORUS_FLOWER
        ));

        // Stage 22 — threshold 26000
        add(22, 26_000, List.of(
                Blocks.PURPUR_BLOCK,
                Blocks.PURPUR_PILLAR
        ));

        // Stage 23 — threshold 28000
        // PRISMARINE_BRICKS and DARK_PRISMARINE excluded — crafted derivatives
        add(23, 28_000, List.of(
                Blocks.PRISMARINE,
                Blocks.SEA_LANTERN,
                Blocks.TUBE_CORAL_BLOCK,
                Blocks.BRAIN_CORAL_BLOCK,
                Blocks.BUBBLE_CORAL_BLOCK,
                Blocks.FIRE_CORAL_BLOCK,
                Blocks.HORN_CORAL_BLOCK,
                Blocks.SPONGE,
                Blocks.WET_SPONGE
        ));

        // Stage 24 — threshold 30000
        add(24, 30_000, List.of(
                Blocks.ICE,
                Blocks.PACKED_ICE,
                Blocks.BLUE_ICE,
                Blocks.SNOW_BLOCK,
                Blocks.POWDER_SNOW
        ));

        // Stage 25 — threshold 32000
        add(25, 32_000, List.of(
                Blocks.PODZOL,
                Blocks.MYCELIUM,
                Blocks.MUD,
                Blocks.MANGROVE_ROOTS
        ));

        // Stage 26 — threshold 34000
        add(26, 34_000, List.of(
                Blocks.SCULK,
                Blocks.SCULK_SENSOR,
                Blocks.SCULK_CATALYST,
                Blocks.SCULK_SHRIEKER
        ));

        // Stage 27 — threshold 36000
        // TUFF_BRICKS and CHISELED_TUFF excluded — crafted derivatives
        // CUT_COPPER/CHISELED_COPPER are only unoxidized base variants
        add(27, 36_000, List.of(
                Blocks.COPPER_BLOCK.weathering().unaffected(),
                Blocks.CUT_COPPER.weathering().unaffected(),
                Blocks.TUFF
        ));

        // Stage 28 — threshold 38000
        // TODO: verify new rare biome blocks added in MC 26.x
        add(28, 38_000, List.of(
                Blocks.MOSS_CARPET,
                Blocks.BIG_DRIPLEAF,
                Blocks.SMALL_DRIPLEAF,
                Blocks.SPORE_BLOSSOM
        ));

        // Stage 29 — threshold 41000
        add(29, 41_000, List.of(
                Blocks.BONE_BLOCK,
                Blocks.WITHER_ROSE,
                Blocks.NETHER_SPROUTS
        ));

        // Stage 30 — threshold 44000
        // END_PORTAL_FRAME intentionally excluded from pool — only available via merchant
        add(30, 44_000, List.of(
                Blocks.DRAGON_EGG
        ));

        // Stage 31 — threshold 47000
        add(31, 47_000, List.of(
                Blocks.BEEHIVE,
                Blocks.BEE_NEST,
                Blocks.FROGSPAWN,
                Blocks.HANGING_ROOTS,
                Blocks.GLOW_LICHEN
        ));

        // Stage 32 — threshold 50000 — FULL POOL UNLOCKED
        add(32, 50_000, List.of(
                // All remaining survival-obtainable base blocks not covered above.
                // TODO: final pass against MC 26.3 block registry before release.
                Blocks.NETHERITE_BLOCK,
                Blocks.DIAMOND_BLOCK,
                Blocks.EMERALD_BLOCK
        ));
    }

    private static void add(int number, int threshold, List<Block> blocks) {
        STAGES.add(new Stage(number, threshold, blocks));
    }
}
