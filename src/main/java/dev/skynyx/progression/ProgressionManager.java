package dev.skynyx.progression;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.skynyx.SkyNyxMod;
import dev.skynyx.config.SkyNyxConfig;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Persistent singleton that tracks all progression state for one SkyNyx world.
 * Stored via Minecraft's SavedData / SavedDataType mechanism — survives world reloads.
 */
public final class ProgressionManager extends SavedData {

    // -------------------------------------------------------------------------
    // SavedDataType registration (MC 26.3 API)
    // -------------------------------------------------------------------------

    private static final Codec<ProgressionManager> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.LONG.optionalFieldOf("totalMagicBreaks", 0L).forGetter(m -> m.totalMagicBreaks),
                    Codec.INT.optionalFieldOf("placedBlockCount", 0).forGetter(m -> m.placedBlockCount),
                    Codec.BOOL.optionalFieldOf("merchantUnlocked", false).forGetter(m -> m.merchantUnlocked)
            ).apply(instance, ProgressionManager::fromCodec)
    );

    public static final SavedDataType<ProgressionManager> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(SkyNyxMod.MOD_ID, "progression"),
            ProgressionManager::new,
            CODEC,
            DataFixTypes.SAVED_DATA_RANDOM_SEQUENCES // closest general type
    );

    // -------------------------------------------------------------------------
    // State
    // -------------------------------------------------------------------------

    private long totalMagicBreaks;
    private int placedBlockCount;
    private boolean merchantUnlocked;

    private ProgressionManager() {
        this(0L, 0, false);
    }

    private ProgressionManager(long totalMagicBreaks, int placedBlockCount, boolean merchantUnlocked) {
        this.totalMagicBreaks = totalMagicBreaks;
        this.placedBlockCount = placedBlockCount;
        this.merchantUnlocked = merchantUnlocked;
    }

    private static ProgressionManager fromCodec(long breaks, int placed, boolean merchant) {
        return new ProgressionManager(breaks, placed, merchant);
    }

    /**
     * Retrieves or creates the ProgressionManager for the given server level.
     * Always use this factory method.
     */
    public static ProgressionManager get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    // -------------------------------------------------------------------------
    // Core progression logic
    // -------------------------------------------------------------------------

    /**
     * Called when the player breaks the magic block.
     * @return break count BEFORE this break (used for interval checks)
     */
    public long onMagicBlockBroken() {
        long previous = totalMagicBreaks;
        totalMagicBreaks++;
        setDirty();
        return previous;
    }

    public void onBlockPlaced() {
        placedBlockCount++;
        setDirty();
    }

    // -------------------------------------------------------------------------
    // Queries
    // -------------------------------------------------------------------------

    public long getTotalMagicBreaks() {
        return totalMagicBreaks;
    }

    public int getPlacedBlockCount() {
        return placedBlockCount;
    }

    public boolean isEndless() {
        return totalMagicBreaks >= getMaxStageThreshold();
    }

    public int getCurrentStageNumber() {
        int stageNumber = 1;
        for (Stage stage : StageRegistry.all()) {
            if (totalMagicBreaks >= stage.breakThreshold()) {
                stageNumber = stage.number();
            }
        }
        return stageNumber;
    }

    public long getNextStageThreshold() {
        int current = getCurrentStageNumber();
        return StageRegistry.all().stream()
                .filter(s -> s.number() == current + 1)
                .mapToLong(Stage::breakThreshold)
                .findFirst()
                .orElse(Long.MAX_VALUE);
    }

    public boolean justUnlockedStage(long breaksBeforeThisOne) {
        int stageBefore = stageAtBreakCount(breaksBeforeThisOne);
        int stageNow    = getCurrentStageNumber();
        return stageNow > stageBefore;
    }

    public boolean isMerchantSpawnMilestone() {
        int interval = SkyNyxConfig.get().merchantSpawnInterval;
        return totalMagicBreaks > 0 && totalMagicBreaks % interval == 0;
    }

    public boolean isMerchantUnlocked() {
        return merchantUnlocked;
    }

    public void setMerchantUnlocked(boolean value) {
        merchantUnlocked = value;
        setDirty();
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    private static int stageAtBreakCount(long breaks) {
        int result = 1;
        for (Stage stage : StageRegistry.all()) {
            if (breaks >= stage.breakThreshold()) {
                result = stage.number();
            }
        }
        return result;
    }

    private static long getMaxStageThreshold() {
        return StageRegistry.all().stream()
                .mapToLong(Stage::breakThreshold)
                .max()
                .orElse(50_000);
    }
}
