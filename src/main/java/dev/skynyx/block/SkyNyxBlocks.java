package dev.skynyx.block;

import dev.skynyx.SkyNyxMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Central registry for all custom SkyNyx blocks.
 *
 * <p>MC 26.3 requires the block's ResourceKey to be passed into
 * {@code BlockBehaviour.Properties.setId()} at construction time.
 * BlockItem also needs a matching Item ResourceKey.
 */
public final class SkyNyxBlocks {

    private static final ResourceKey<Block> MAGIC_BLOCK_KEY =
            ResourceKey.create(Registries.BLOCK, SkyNyxMod.id("magic_block"));

    private static final ResourceKey<Item> MAGIC_BLOCK_ITEM_KEY =
            ResourceKey.create(Registries.ITEM, SkyNyxMod.id("magic_block"));

    public static final MagicBlock MAGIC_BLOCK = new MagicBlock(
            BlockBehaviour.Properties.of()
                    .setId(MAGIC_BLOCK_KEY)
                    .strength(1.5f, 6.0f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()
    );

    private SkyNyxBlocks() {}

    public static void register() {
        // Register block
        Registry.register(BuiltInRegistries.BLOCK, MAGIC_BLOCK_KEY, MAGIC_BLOCK);

        // Register corresponding BlockItem so it can appear in inventory
        Registry.register(
                BuiltInRegistries.ITEM,
                MAGIC_BLOCK_ITEM_KEY,
                new BlockItem(MAGIC_BLOCK, new Item.Properties().setId(MAGIC_BLOCK_ITEM_KEY))
        );

        SkyNyxMod.LOGGER.info("[SkyNyx] Blocks registered.");
    }
}
