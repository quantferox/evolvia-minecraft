package dev.skynyx.bonus;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates loot for bonus chests using MC 26.3 RandomSource.
 */
public final class BonusLootProvider {

    private static final int MIN_ITEMS = 3;
    private static final int MAX_ITEMS = 7;

    private BonusLootProvider() {}

    public static List<ItemStack> generateLoot(ServerLevel level, boolean isStageReward) {
        RandomSource random = level.getRandom();
        int count = MIN_ITEMS + random.nextInt(MAX_ITEMS - MIN_ITEMS + 1);

        List<ItemStack> result = new ArrayList<>();
        List<ItemStack> pool = isStageReward ? stageRewardPool() : randomPool();

        for (int i = 0; i < count; i++) {
            ItemStack template = pool.get(random.nextInt(pool.size()));
            result.add(template.copy());
        }
        return result;
    }

    private static List<ItemStack> randomPool() {
        return List.of(
                new ItemStack(Items.WHEAT_SEEDS, 8),
                new ItemStack(Items.PUMPKIN_SEEDS, 4),
                new ItemStack(Items.MELON_SEEDS, 4),
                new ItemStack(Items.BEETROOT_SEEDS, 4),
                new ItemStack(Items.POTATO, 3),
                new ItemStack(Items.CARROT, 3),
                new ItemStack(Items.APPLE, 5),
                new ItemStack(Items.WATER_BUCKET, 1),
                new ItemStack(Items.LAVA_BUCKET, 1),
                new ItemStack(Items.COW_SPAWN_EGG, 1),
                new ItemStack(Items.SHEEP_SPAWN_EGG, 1),
                new ItemStack(Items.CHICKEN_SPAWN_EGG, 1),
                new ItemStack(Items.PIG_SPAWN_EGG, 1),
                new ItemStack(Items.BONE, 8),
                new ItemStack(Items.STRING, 8),
                new ItemStack(Items.IRON_INGOT, 4),
                new ItemStack(Items.GOLD_INGOT, 2),
                new ItemStack(Items.EMERALD, 2)
        );
    }

    private static List<ItemStack> stageRewardPool() {
        List<ItemStack> pool = new ArrayList<>(randomPool());
        pool.addAll(List.of(
                new ItemStack(Items.DIAMOND, 2),
                new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1),
                new ItemStack(Items.EXPERIENCE_BOTTLE, 8),
                new ItemStack(Items.VILLAGER_SPAWN_EGG, 1),
                new ItemStack(Items.ENDER_PEARL, 4)
        ));
        return pool;
    }
}
