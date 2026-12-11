package dev.quantferox;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.quantferox.world.LavaChunkGenerator;
import dev.quantferox.world.VoidChunkGenerator;
import dev.quantferox.world.WaterChunkGenerator;

public class Evolvia implements ModInitializer {
  public static final String MOD_ID = "evolvia";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  @Override
  public void onInitialize() {
    Registry.register(BuiltInRegistries.CHUNK_GENERATOR, id("void"), VoidChunkGenerator.CODEC);
    Registry.register(BuiltInRegistries.CHUNK_GENERATOR, id("water"), WaterChunkGenerator.CODEC);
    Registry.register(BuiltInRegistries.CHUNK_GENERATOR, id("lava"), LavaChunkGenerator.CODEC);

    LOGGER.info("Evolvia: dev.quantferox.Evolvia.onInitialize()");
  }

  public static Identifier id(String path) {
    return Identifier.fromNamespaceAndPath(MOD_ID, path);
  }
}
