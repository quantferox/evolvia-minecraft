package dev.quantferox.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Lava-мир: бескрайнее лавовое море до уровня бедрока (Y=69). */
public class LavaChunkGenerator extends EvolviaBaseGenerator {

  public static final MapCodec<LavaChunkGenerator> CODEC =
      RecordCodecBuilder.mapCodec(instance -> instance
          .group(BiomeSource.CODEC.fieldOf("biome_source")
              .forGetter(generator -> generator.biomeSource()))
          .apply(instance, LavaChunkGenerator::new));

  private final BiomeSource biomeSource;

  public LavaChunkGenerator(BiomeSource biomeSource) {
    super(biomeSource);
    this.biomeSource = biomeSource;
  }

  BiomeSource biomeSource() {
    return biomeSource;
  }

  @Override
  protected MapCodec<? extends EvolviaBaseGenerator> codec() {
    return CODEC;
  }

  @Override
  protected Block fill() {
    return Blocks.LAVA;
  }

  @Override
  protected String debugName() {
    return "Lava";
  }
}
