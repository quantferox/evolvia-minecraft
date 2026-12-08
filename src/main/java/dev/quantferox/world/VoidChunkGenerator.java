package dev.quantferox.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.biome.BiomeSource;

/** Пустой void-мир: ничего, кроме стартовой платформы. */
public class VoidChunkGenerator extends EvolviaBaseGenerator {

  public static final MapCodec<VoidChunkGenerator> CODEC =
      RecordCodecBuilder.mapCodec(instance -> instance
          .group(BiomeSource.CODEC.fieldOf("biome_source")
              .forGetter(generator -> generator.biomeSource()))
          .apply(instance, VoidChunkGenerator::new));

  private final BiomeSource biomeSource;

  public VoidChunkGenerator(BiomeSource biomeSource) {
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
  protected String debugName() {
    return "Void";
  }
}
