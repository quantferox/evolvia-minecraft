package dev.quantferox.world;

import java.util.function.BiConsumer;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

public class VoidChunkGenerator extends EvolviaChunkGenerator {
  public static final MapCodec<VoidChunkGenerator> CODEC = BiomeSource.CODEC.fieldOf("biome_source")
      .xmap(VoidChunkGenerator::new, g -> g.biomeSource);

  public VoidChunkGenerator(BiomeSource biomeSource) {
    super(biomeSource);
  }

  @Override
  protected MapCodec<? extends ChunkGenerator> codec() {
    return CODEC;
  }

  @Override
  protected @Nullable Block fill() {
    return null;
  }

  @Override
  public void addDebugScreenInfo(
      BiConsumer<String, String> addFact,
      RandomState randomState,
      BlockPos feetPos,
      SamplerContext samplerContext) {
    addFact.accept("Evolvia", "Void");
  }
}
