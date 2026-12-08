package dev.quantferox.bonus;

import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

/**
 * Бонусный сундук при смене этапа: 3-7 стеков случайных ранних товаров
 * торговца. Прогрессия заморожена, пока сундук не сломан.
 */
public final class BonusChestHandler {

  /** [предмет, мин., макс.] — ассортимент сундука. */
  private static final List<int[]> LOOT = List.of(
      new int[] { id(Items.WHEAT_SEEDS), 4, 8 },
      new int[] { id(Items.PUMPKIN_SEEDS), 2, 4 },
      new int[] { id(Items.MELON_SEEDS), 2, 4 },
      new int[] { id(Items.OAK_SAPLING), 1, 2 },
      new int[] { id(Items.BIRCH_SAPLING), 1, 2 },
      new int[] { id(Items.APPLE), 2, 4 },
      new int[] { id(Items.BREAD), 2, 4 },
      new int[] { id(Items.BUCKET), 1, 1 },
      new int[] { id(Items.WATER_BUCKET), 1, 1 },
      new int[] { id(Items.SWEET_BERRIES), 4, 8 },
      new int[] { id(Items.SUGAR_CANE), 3, 6 },
      new int[] { id(Items.CACTUS), 1, 2 },
      new int[] { id(Items.FLINT_AND_STEEL), 1, 1 },
      new int[] { id(Items.SHEARS), 1, 1 },
      new int[] { id(Items.FISHING_ROD), 1, 1 },
      new int[] { id(Items.COW_SPAWN_EGG), 1, 1 },
      new int[] { id(Items.SHEEP_SPAWN_EGG), 1, 1 },
      new int[] { id(Items.CHICKEN_SPAWN_EGG), 1, 1 },
      new int[] { id(Items.PIG_SPAWN_EGG), 1, 1 },
      new int[] { id(Items.BROWN_MUSHROOM), 2, 4 },
      new int[] { id(Items.RED_MUSHROOM), 2, 4 },
      new int[] { id(Items.DANDELION), 2, 4 },
      new int[] { id(Items.POPPY), 2, 4 });

  private BonusChestHandler() {
  }

  /** Ставит сундук на место магического блока и набивает лутом. */
  public static boolean placeChest(ServerLevel level, BlockPos pos, Random random) {
    if (!level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 3)) {
      return false;
    }
    if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
      int stacks = 3 + random.nextInt(5); // 3-7
      int size = chest.getContainerSize();
      for (int i = 0; i < stacks; i++) {
        int[] e = LOOT.get(random.nextInt(LOOT.size()));
        Item item = Item.byId(e[0]);
        int count = e[1] + random.nextInt(e[2] - e[1] + 1);
        chest.setItem(random.nextInt(size), new ItemStack(item, count));
      }
      chest.setChanged();
    }
    return true;
  }

  private static int id(Item item) {
    return Item.getId(item);
  }
}
