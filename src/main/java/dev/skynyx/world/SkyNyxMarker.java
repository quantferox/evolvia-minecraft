package dev.skynyx.world;

import com.mojang.serialization.Codec;
import dev.skynyx.SkyNyxMod;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * A marker saved in the world's data storage to flag it as a SkyNyx world.
 *
 * <p>When the marker is present, the world is treated as SkyNyx regardless
 * of which chunk generator or world preset was used. This is more robust than
 * inspecting the generator type at runtime.
 *
 * <p>The marker is written once when the platform is generated for the first time,
 * and checked on every subsequent server start.
 */
public final class SkyNyxMarker extends SavedData {

    public static final SavedDataType<SkyNyxMarker> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(SkyNyxMod.MOD_ID, "world_marker"),
            SkyNyxMarker::new,
            Codec.BOOL.xmap(b -> new SkyNyxMarker(), m -> true),
            DataFixTypes.SAVED_DATA_RANDOM_SEQUENCES
    );

    private SkyNyxMarker() {}

    /** Returns true if this level has been initialized as a SkyNyx world. */
    public static boolean isPresent(ServerLevel level) {
        return level.getDataStorage().get(TYPE) != null;
    }

    /** Marks this level as a SkyNyx world. Call once during first-time platform generation. */
    public static void mark(ServerLevel level) {
        SkyNyxMarker marker = new SkyNyxMarker();
        marker.setDirty();
        level.getDataStorage().set(TYPE, marker);
        SkyNyxMod.LOGGER.info("[SkyNyx] World marked as SkyNyx world.");
    }
}
