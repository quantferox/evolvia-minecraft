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

  // This logger is used to write text to the console and the log file.
  // It is considered best practice to use your mod id as the logger's name.
  // That way, it's clear which mod wrote info, warnings, and errors.
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  @Override
  public void onInitialize() {
    // This code runs as soon as Minecraft is in a mod-load-ready state.
    // However, some things (like resources) may still be uninitialized.
    // Proceed with mild caution.

    Registry.register(BuiltInRegistries.CHUNK_GENERATOR, id("void"), VoidChunkGenerator.CODEC);
    Registry.register(BuiltInRegistries.CHUNK_GENERATOR, id("water"), WaterChunkGenerator.CODEC);
    Registry.register(BuiltInRegistries.CHUNK_GENERATOR, id("lava"), LavaChunkGenerator.CODEC);

    LOGGER.info("Hello Fabric world!");
  }

  public static Identifier id(String path) {
    return Identifier.fromNamespaceAndPath(MOD_ID, path);
  }
}
