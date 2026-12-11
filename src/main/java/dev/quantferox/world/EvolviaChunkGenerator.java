package dev.quantferox.world;

import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter.Provider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public abstract class EvolviaChunkGenerator extends ChunkGenerator {
  public static final int MIN_Y = -64;
  public static final int GEN_DEPTH = 384;
  public static final int SEA_LEVEL = 63;
  public static final int CHUNK_SIZE = 16;
  public static final int SAFE_PLATFORM_Y = 69;
  public static final int SAFE_PLATFORM_SIZE = 1;
  public static final Block SAFE_PLATFORM_BLOCK = Blocks.BEDROCK;
  public static final int SPAWN_X = 0;
  public static final int SPAWN_Y = 71;
  public static final int SPAWN_Z = 0;

  protected final BiomeSource biomeSource;

  public EvolviaChunkGenerator(BiomeSource biomeSource) {
    super(biomeSource);
    this.biomeSource = biomeSource;
  }

  @Override
  protected abstract MapCodec<? extends ChunkGenerator> codec();

  protected abstract @Nullable Block fill();

  @Override
  public abstract void addDebugScreenInfo(
      final BiConsumer<String, String> addFact,
      final RandomState randomState,
      final BlockPos feetPos,
      final SamplerContext samplerContext);

  @Override
  public CompletableFuture<ChunkAccess> buildTerrain(
      ChunkAccess chunk,
      Blender blender,
      RandomState randomState,
      StructureManager structureManager,
      @Nullable WorldGenRegion region,
      Set<Holder<Biome>> biomes) {
    ChunkPos chunkPos = chunk.getPos();
    Block liquid = this.fill();
    if (liquid != null) {
      for (int x = 0; x < CHUNK_SIZE; x++) {
        for (int z = 0; z < CHUNK_SIZE; z++) {
          for (int y = MIN_Y; y <= SAFE_PLATFORM_Y; y++) {
            chunk.setBlockState(
                new BlockPos(chunkPos.getMinBlockX() + x, y, chunkPos.getMinBlockZ() + z),
                liquid.defaultBlockState(), 0);
          }
        }
      }
    }
    int startX = SPAWN_X - (SAFE_PLATFORM_SIZE / 2);
    int startZ = SPAWN_Z - (SAFE_PLATFORM_SIZE / 2);
    int endX = startX + SAFE_PLATFORM_SIZE;
    int endZ = startZ + SAFE_PLATFORM_SIZE;
    for (int x = 0; x < CHUNK_SIZE; x++) {
      for (int z = 0; z < CHUNK_SIZE; z++) {
        int worldX = chunkPos.getMinBlockX() + x;
        int worldZ = chunkPos.getMinBlockZ() + z;
        if ((worldX >= startX) && (worldX < endX) && (worldZ >= startZ) && (worldZ < endZ)) {
          chunk.setBlockState(
              new BlockPos(worldX, SAFE_PLATFORM_Y, worldZ),
              SAFE_PLATFORM_BLOCK.defaultBlockState(), 0);
        }
      }
    }
    return CompletableFuture.completedFuture(chunk);
  }

  @Override
  public void createReferences(
      WorldGenLevel level,
      StructureManager structureManager,
      ChunkAccess centerChunk) {
    // ! NO-OP
  }

  @Override
  public CompletableFuture<ChunkAccess> createStructures(
      Provider registryAccess,
      ChunkGeneratorStructureState state,
      StructureManager structureManager,
      ChunkAccess centerChunk,
      StructureTemplateManager structureTemplateManager,
      ResourceKey<Level> level) {
    return CompletableFuture.completedFuture(centerChunk);
  }

  @Override
  public void spawnOriginalMobs(WorldGenRegion worldGenRegion) {
    // ! NO-OP
  }

  @Override
  public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
    // ! NO-OP
  }

  @Override
  public NoiseColumn getBaseColumn(
      int x,
      int z,
      LevelHeightAccessor heightAccessor,
      RandomState randomState) {
    return new NoiseColumn(this.getMinY(), this.getGenDepth());
  }

  @Override
  public int getGenDepth() {
    return GEN_DEPTH;
  }

  @Override
  public int getMinY() {
    return MIN_Y;
  }

  @Override
  public int getSeaLevel() {
    return SEA_LEVEL;
  }

  @Override
  public int getSpawnHeight(LevelHeightAccessor heightAccessor) {
    return SPAWN_Y;
  }
}
