package dev.skynyx.progression;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.skynyx.SkyNyxMod;
import dev.skynyx.config.SkyNyxConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * Persistent singleton that tracks all progression state for one SkyNyx world.
 * Stored via Minecraft's SavedData / SavedDataType mechanism — survives world reloads.
 *
 * <p>Key design: stores {@code nextBlock} — the block that will be dropped AND displayed
 * on the next magic block break. This drives both the drop mechanic and the visual appearance.
 */
public final class ProgressionManager extends SavedData {

    // -------------------------------------------------------------------------
    // SavedDataType registration (MC 26.3 API)
    // -------------------------------------------------------------------------

    private static final Codec<ProgressionManager> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.LONG.optionalFieldOf("totalMagicBreaks", 0L).forGetter(m -> m.totalMagicBreaks),
                    Codec.INT.optionalFieldOf("placedBlockCount", 0).forGetter(m -> m.placedBlockCount),
                    Codec.BOOL.optionalFieldOf("merchantUnlocked", false).forGetter(m -> m.merchantUnlocked),
                    Codec.BOOL.optionalFieldOf("welcomeShown", false).forGetter(m -> m.welcomeShown),
                    Codec.INT.optionalFieldOf("lastMerchantTradeHash", 0).forGetter(m -> m.lastMerchantTradeHash),
                    Codec.STRING.optionalFieldOf("nextBlock", "minecraft:dirt").forGetter(m -> m.nextBlockId)
            ).apply(instance, ProgressionManager::fromCodec)
    );

    public static final SavedDataType<ProgressionManager> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(SkyNyxMod.MOD_ID, "progression"),
            ProgressionManager::new,
            CODEC,
            DataFixTypes.SAVED_DATA_RANDOM_SEQUENCES
    );

    // -------------------------------------------------------------------------
    // State
    // -------------------------------------------------------------------------

    private long    totalMagicBreaks;
    private int     placedBlockCount;
    private boolean merchantUnlocked;
    private boolean welcomeShown;
    private int     lastMerchantTradeHash;
    /** ResourceLocation string of the block that will drop AND be displayed next. */
    private String  nextBlockId;

    private ProgressionManager() {
        this(0L, 0, false, false, 0, "minecraft:dirt");
    }

    private ProgressionManager(long totalMagicBreaks, int placedBlockCount,
                                boolean merchantUnlocked, boolean welcomeShown,
                                int lastMerchantTradeHash, String nextBlockId) {
        this.totalMagicBreaks      = totalMagicBreaks;
        this.placedBlockCount      = placedBlockCount;
        this.merchantUnlocked      = merchantUnlocked;
        this.welcomeShown          = welcomeShown;
        this.lastMerchantTradeHash = lastMerchantTradeHash;
        this.nextBlockId           = nextBlockId;
    }

    private static ProgressionManager fromCodec(long breaks, int placed,
                                                 boolean merchant, boolean welcome,
                                                 int tradeHash, String nextBlock) {
        return new ProgressionManager(breaks, placed, merchant, welcome, tradeHash, nextBlock);
    }

    public static ProgressionManager get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    // -------------------------------------------------------------------------
    // Core progression logic
    // -------------------------------------------------------------------------

    /** Called when the player breaks the magic block. Returns break count BEFORE this break. */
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
    // Next block management
    // -------------------------------------------------------------------------

    /**
     * Returns the block that will drop (and is currently displayed) on the magic block.
     * Falls back to DIRT if the stored id is invalid.
     */
    public Block getNextBlock() {
        Identifier id = Identifier.tryParse(nextBlockId);
        if (id == null) return Blocks.DIRT;
        return BuiltInRegistries.BLOCK.getValue(id);
    }

    /**
     * Rolls and stores the next block from the current stage pool.
     * Call after a break to pre-determine what appears next.
     */
    public Block rollNextBlock(RandomSource random) {
        int stage = getCurrentStageNumber();
        Block next = BlockPool.randomBlock(stage, random);
        nextBlockId = BuiltInRegistries.BLOCK.getKey(next).toString();
        setDirty();
        return next;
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

    public boolean isWelcomeShown() {
        return welcomeShown;
    }

    public void setWelcomeShown() {
        welcomeShown = true;
        setDirty();
    }

    public int getLastMerchantTradeHash() {
        return lastMerchantTradeHash;
    }

    public void setLastMerchantTradeHash(int hash) {
        lastMerchantTradeHash = hash;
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
