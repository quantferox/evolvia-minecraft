package dev.quantferox.world;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

/**
 * Данные мира Evolvia: счётчики, прогресс, флаги.
 *
 * Вместо SavedData (API которой в 26.3 сильно поменяли) храним простой
 * properties-файл в корне мира: evolvia.properties.
 * При желании потом можно мигрировать на SavedData.
 */
public final class EvolviaWorldData {

  // ---- состояние ----
  public int totalMagicBreaks;
  public int placedBlockCount;
  public boolean merchantUnlocked;
  public boolean welcomeShown;
  public String nextBlockId = null;   // блок, который встанет на 0,70,0 после ломания
  public boolean chestPending;        // стоит бонусный сундук, прогрессия заморожена
  public int currentStage = 1;

  private final Path file;

  private EvolviaWorldData(Path file) {
    this.file = file;
    load();
  }

  // ---- доступ ----

  private static EvolviaWorldData cached;

  public static EvolviaWorldData get(MinecraftServer server) {
    if (cached == null || !cached.file.equals(dataFile(server))) {
      cached = new EvolviaWorldData(dataFile(server));
    }
    return cached;
  }

  public static void invalidate() {
    cached = null;
  }

  private static Path dataFile(MinecraftServer server) {
    return server.getWorldPath(LevelResource.ROOT).resolve("evolvia.properties");
  }

  // ---- (де)сериализация ----

  private void load() {
    if (!Files.exists(file)) {
      return; // новый мир — дефолты
    }
    Properties p = new Properties();
    try (Reader r = Files.newBufferedReader(file)) {
      p.load(r);
    } catch (IOException e) {
      return;
    }
    totalMagicBreaks = intOf(p, "breaks", 0);
    placedBlockCount = intOf(p, "placed", 0);
    merchantUnlocked = "true".equals(p.getProperty("merchantUnlocked"));
    welcomeShown = "true".equals(p.getProperty("welcomeShown"));
    chestPending = "true".equals(p.getProperty("chestPending"));
    currentStage = intOf(p, "stage", 1);
    String next = p.getProperty("nextBlock");
    nextBlockId = (next == null || next.isBlank()) ? null : next;
  }

  public void save(MinecraftServer server) {
    Properties p = new Properties();
    p.setProperty("breaks", String.valueOf(totalMagicBreaks));
    p.setProperty("placed", String.valueOf(placedBlockCount));
    p.setProperty("merchantUnlocked", String.valueOf(merchantUnlocked));
    p.setProperty("welcomeShown", String.valueOf(welcomeShown));
    p.setProperty("chestPending", String.valueOf(chestPending));
    p.setProperty("stage", String.valueOf(currentStage));
    if (nextBlockId != null) {
      p.setProperty("nextBlock", nextBlockId);
    }
    try {
      Files.createDirectories(file.getParent());
      try (Writer w = Files.newBufferedWriter(file)) {
        p.store(w, "Evolvia world data");
      }
    } catch (IOException e) {
      // тихо: данные не критичны настолько, чтобы крашить мир
    }
  }

  private static int intOf(Properties p, String key, int def) {
    try {
      return Integer.parseInt(p.getProperty(key, String.valueOf(def)));
    } catch (NumberFormatException e) {
      return def;
    }
  }

  /** Вспомогалка: валидный ли id блока. */
  public static boolean validBlockId(String id) {
    try {
      Identifier.parse(id);
      return true;
    } catch (Exception e) {
      return false;
    }
  }
}
