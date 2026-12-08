package dev.quantferox.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Water-мир: бескрайний океан до уровня бедрока (Y=69). */
public class WaterChunkGenerator extends EvolviaBaseGenerator {

  public static final MapCodec<WaterChunkGenerator> CODEC =
      RecordCodecBuilder.mapCodec(instance -> instance
          .group(BiomeSource.CODEC.fieldOf("biome_source")
              .forGetter(generator -> generator.biomeSource()))
          .apply(instance, WaterChunkGenerator::new));

  private final BiomeSource biomeSource;

  public WaterChunkGenerator(BiomeSource biomeSource) {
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
    return Blocks.WATER;
  }

  @Override
  protected String debugName() {
    return "Water";
  }
}
