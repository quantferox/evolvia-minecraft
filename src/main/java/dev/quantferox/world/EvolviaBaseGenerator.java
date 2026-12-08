package dev.quantferox.world;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

/**
 * База всех генераторов Evolvia: пустой мир + стартовая платформа
 * (bedrock на 0,69,0, первый блок на 0,70,0, игрок на 0,71,0).
 *
 * Наследники определяют только жидкость заливки (или её отсутствие)
 * через {@link #fill()} и метку для F3 через {@link #debugName()}.
 */
public abstract class EvolviaBaseGenerator extends ChunkGenerator {

  /** Уровень бедрока/поверхности жидкости. */
  public static final int SEA_LEVEL = 69;
  /** Уровень магического блока. */
  public static final int MAGIC_Y = 70;
  /** Ноги игрока. */
  public static final int SPAWN_Y = 71;

  /** Реестр блоков из id ("minecraft:dirt"). */
  public static Block block(String id) {
    return BuiltInRegistries.BLOCK.getValue(Identifier.parse(id));
  }

  protected EvolviaBaseGenerator(BiomeSource biomeSource) {
    super(biomeSource);
  }

  /** Жидкость, которой заливается мир от дна до Y=69. null = пустота. */
  protected Block fill() {
    return null;
  }

  /** Подпись на экране F3. */
  protected abstract String debugName();

  // ------------------------------------------------------------------ codec

  protected abstract MapCodec<? extends EvolviaBaseGenerator> codec();

  // ------------------------------------------------------------------ мир

  @Override
  public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender,
      RandomState randomState, StructureManager structureManager, BiomeManager biomeManager,
      @Nullable WorldGenRegion region, Set<Holder<Biome>> biomes) {

    Block liquid = fill();
    if (liquid != null) {
      BlockState state = liquid.defaultBlockState();
      int baseX = chunk.getPos().getMinBlockX();
      int baseZ = chunk.getPos().getMinBlockZ();
      for (int x = 0; x < 16; x++) {
        for (int z = 0; z < 16; z++) {
          for (int y = getMinY(); y <= SEA_LEVEL; y++) {
            chunk.setBlockState(new BlockPos(baseX + x, y, baseZ + z), state, 0);
          }
        }
      }
    }

    // Стартовая платформа — только в чанке 0,0
    if (chunk.getPos().x() == 0 && chunk.getPos().z() == 0) {
      chunk.setBlockState(new BlockPos(0, SEA_LEVEL, 0), Blocks.BEDROCK.defaultBlockState(), 0);
      chunk.setBlockState(new BlockPos(0, MAGIC_Y, 0), Blocks.DIRT.defaultBlockState(), 0);
    }
    return CompletableFuture.completedFuture(chunk);
  }

  // ------------------------------------------------------------- заглушки

  @Override
  public void addDebugScreenInfo(List<String> result, RandomState randomState, BlockPos feetPos,
      SamplerContext samplerContext) {
    result.add("Evolvia:" + debugName());
  }

  @Override
  public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor heightAccessor,
      RandomState randomState) {
    return new NoiseColumn(getMinY(), new BlockState[0]);
  }

  @Override
  public int getBaseHeight(int x, int z, Types type, LevelHeightAccessor heightAccessor,
      RandomState randomState) {
    return MAGIC_Y;
  }

  @Override
  public int getGenDepth() {
    return 384;
  }

  @Override
  public int getMinY() {
    return -64;
  }

  @Override
  public int getSeaLevel() {
    return fill() == null ? -63 : SEA_LEVEL + 1;
  }

  @Override
  public void spawnOriginalMobs(WorldGenRegion worldGenRegion) {
    // пустой мир — мобов при генерации нет
  }

  /** Никаких биомных фич (водоросли, базальтовые наросты и пр.). */
  @Override
  public void applyBiomeDecoration(net.minecraft.world.level.WorldGenLevel level,
      ChunkAccess chunk, StructureManager structureManager) {
    // no-op
  }

  /** Никаких структур (руинные порталы, шахты, монументы). */
  @Override
  public void createStructures(net.minecraft.core.RegistryAccess registryAccess,
      net.minecraft.world.level.chunk.ChunkGeneratorStructureState structureState,
      StructureManager structureManager, ChunkAccess chunk,
      net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager templateManager,
      ResourceKey<Level> dimension) {
    // no-op
  }
}
