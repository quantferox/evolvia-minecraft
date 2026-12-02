package dev.skynyx.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.skynyx.SkyNyxMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads and holds mod configuration from skynyx.config.json.
 * All tuneable values live here — no magic numbers in logic classes.
 */
public final class SkyNyxConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_FILE = "skynyx.config.json";

    // Singleton instance populated on load
    private static SkyNyxConfig instance = new SkyNyxConfig();

    // -------------------------------------------------------------------------
    // Config fields (defaults are the agreed design values)
    // -------------------------------------------------------------------------

    /** Chance (0–100) that a bonus chest appears every BONUS_CHEST_INTERVAL breaks. */
    public int bonusChestChancePercent = 32;

    /** How many magic block breaks between bonus chest roll attempts. */
    public int bonusChestInterval = 100;

    /** How many blocks the player must place before the first merchant spawns. */
    public int firstMerchantPlacedBlockTrigger = 32;

    /** Magic block breaks between subsequent merchant spawns. */
    public int merchantSpawnInterval = 100;

    /** Minimum number of trades that must differ between consecutive merchants. */
    public int merchantMinDifferentTrades = 4;

    /** Number of trades presented simultaneously by one merchant. */
    public int merchantTradeCount = 10;

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    private SkyNyxConfig() {}

    public static SkyNyxConfig get() {
        return instance;
    }

    public static void load() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE);

        if (Files.exists(configPath)) {
            try (Reader reader = Files.newBufferedReader(configPath)) {
                instance = GSON.fromJson(reader, SkyNyxConfig.class);
                SkyNyxMod.LOGGER.info("[SkyNyx] Config loaded from {}", configPath);
            } catch (IOException e) {
                SkyNyxMod.LOGGER.error("[SkyNyx] Failed to read config, using defaults.", e);
                instance = new SkyNyxConfig();
            }
        } else {
            instance = new SkyNyxConfig();
            save(configPath);
            SkyNyxMod.LOGGER.info("[SkyNyx] Config file not found — created defaults at {}", configPath);
        }
    }

    private static void save(Path configPath) {
        try (Writer writer = Files.newBufferedWriter(configPath)) {
            GSON.toJson(instance, writer);
        } catch (IOException e) {
            SkyNyxMod.LOGGER.error("[SkyNyx] Failed to write default config.", e);
        }
    }
}
