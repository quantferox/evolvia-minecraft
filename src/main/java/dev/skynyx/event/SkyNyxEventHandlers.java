package dev.skynyx.event;

import dev.skynyx.SkyNyxMod;
import dev.skynyx.block.SkyNyxBlocks;
import dev.skynyx.bonus.BonusChestHandler;
import dev.skynyx.config.SkyNyxConfig;
import dev.skynyx.merchant.SkyNyxMerchantSpawner;
import dev.skynyx.network.SkyNyxPackets;
import dev.skynyx.progression.BlockPool;
import dev.skynyx.progression.ProgressionManager;
import dev.skynyx.world.SkyNyxChunkGenerator;
import dev.skynyx.world.SkyNyxMarker;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.WritableLevelData;

import java.util.List;

/**
 * All server-side event registrations for SkyNyx.
 *
 * <p>Events:
 * <ul>
 *   <li>SERVER_STARTED — world detection, platform generation, spawn point</li>
 *   <li>ServerPlayConnectionEvents.JOIN — welcome sequence</li>
 *   <li>PlayerBlockBreakEvents.AFTER — magic block logic + chest restoration</li>
 *   <li>UseBlockCallback — track placed blocks → first merchant trigger</li>
 * </ul>
 */
public final class SkyNyxEventHandlers {

    private SkyNyxEventHandlers() {}

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(SkyNyxEventHandlers::onServerStarted);
        ServerPlayConnectionEvents.JOIN.register(SkyNyxEventHandlers::onPlayerJoin);
        PlayerBlockBreakEvents.AFTER.register(SkyNyxEventHandlers::onBlockBreak);

        // Track block placements for the "32 blocks placed → first merchant" trigger
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            if (level.isClientSide()) return InteractionResult.PASS;
            if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.PASS;
            if (!isSkyNyxWorld(serverLevel)) return InteractionResult.PASS;

            ItemStack heldItem = player.getItemInHand(hand);
            if (heldItem.getItem() instanceof net.minecraft.world.item.BlockItem) {
                ProgressionManager pm = ProgressionManager.get(serverLevel);
                pm.onBlockPlaced();

                // First merchant trigger: 32 placed blocks
                int placed = pm.getPlacedBlockCount();
                int trigger = SkyNyxConfig.get().firstMerchantPlacedBlockTrigger;
                if (!pm.isMerchantUnlocked() && placed >= trigger) {
                    pm.setMerchantUnlocked(true);
                    SkyNyxMerchantSpawner.trySpawn(serverLevel, new BlockPos(0, 70, 0));
                }
            }
            return InteractionResult.PASS;
        });

        SkyNyxMod.LOGGER.info("[SkyNyx] Event handlers registered.");
    }

    // -------------------------------------------------------------------------
    // World initialisation
    // -------------------------------------------------------------------------

    private static void onServerStarted(MinecraftServer server) {
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld == null) return;

        if (SkyNyxMarker.isPresent(overworld)) {
            SkyNyxMod.LOGGER.info("[SkyNyx] SkyNyx world detected (marker present).");
            return;
        }

        if (!isVoidFlatWorld(overworld)) return;

        SkyNyxMod.LOGGER.info("[SkyNyx] New SkyNyx world — generating start platform.");
        SkyNyxChunkGenerator.generateStartPlatform(overworld);
        SkyNyxMarker.mark(overworld);

        // Set world spawn point to 0,71,0
        if (overworld.getLevelData() instanceof WritableLevelData wd) {
            wd.setSpawn(LevelData.RespawnData.of(Level.OVERWORLD, new BlockPos(0, 71, 0), 0f, 0f));
            SkyNyxMod.LOGGER.info("[SkyNyx] Spawn point set to 0,71,0.");
        }
    }

    private static boolean isVoidFlatWorld(ServerLevel level) {
        var generator = level.getChunkSource().getGenerator();
        if (!(generator instanceof FlatLevelSource flat)) return false;
        return flat.settings().getLayers().isEmpty();
    }

    // -------------------------------------------------------------------------
    // Welcome sequence
    // -------------------------------------------------------------------------

    private static void onPlayerJoin(ServerGamePacketListenerImpl handler,
                                     PacketSender sender, MinecraftServer server) {
        ServerPlayer player = handler.getPlayer();
        if (!(player.level() instanceof ServerLevel serverLevel)) return;
        if (!isSkyNyxWorld(serverLevel)) return;

        // Title
        player.connection.send(new ClientboundSetTitlesAnimationPacket(20, 60, 20));
        player.connection.send(new ClientboundSetTitleTextPacket(
                Component.literal("§6§l✦ SkyNyx Skyblock 3.0 ✦")));
        player.connection.send(new ClientboundSetSubtitleTextPacket(
                Component.literal("§7Добро пожаловать в пустоту. Начни с одного блока.")));

        // Chat
        player.sendSystemMessage(Component.literal(
                "§6§l[SkyNyx]§r §eДобро пожаловать! Сломай магический блок чтобы начать."));
        player.sendSystemMessage(Component.literal(
                "§6§l[SkyNyx]§r §7Совет: §fПострой платформу, затем торгуй с §6✦ SkyNyx Merchant ✦§f."));
        player.sendSystemMessage(Component.literal(
                "§6§l[SkyNyx]§r §7Тебя ждут §b32 этапа§7 прогрессии. Пройди их все."));

        // HUD initial sync
        SkyNyxPackets.sendHudSync(player, serverLevel);

        // Fireworks
        spawnWelcomeFireworks(serverLevel, player.blockPosition());
    }

    private static void spawnWelcomeFireworks(ServerLevel level, BlockPos pos) {
        int[] colors = { 0xFFD700, 0x9400D3, 0x00FFFF };
        for (int i = 0; i < 3; i++) {
            var rocket = new net.minecraft.world.entity.projectile.FireworkRocketEntity(
                    level,
                    pos.getX() + (i - 1) * 2.5 + 0.5,
                    pos.getY() + 1.0,
                    pos.getZ() + 0.5,
                    buildFireworkStack(colors[i])
            );
            level.addFreshEntity(rocket);
        }
    }

    private static ItemStack buildFireworkStack(int color) {
        ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET);
        it.unimi.dsi.fastutil.ints.IntList colors =
                new it.unimi.dsi.fastutil.ints.IntArrayList(new int[]{ color });
        it.unimi.dsi.fastutil.ints.IntList fade =
                new it.unimi.dsi.fastutil.ints.IntArrayList(new int[]{});
        stack.set(DataComponents.FIREWORKS, new Fireworks(2,
                List.of(new FireworkExplosion(FireworkExplosion.Shape.BURST, colors, fade, true, false))));
        return stack;
    }

    // -------------------------------------------------------------------------
    // Magic block break
    // -------------------------------------------------------------------------

    private static void onBlockBreak(Level level,
                                     net.minecraft.world.entity.player.Player playerEntity,
                                     BlockPos pos, BlockState state,
                                     net.minecraft.world.level.block.entity.BlockEntity be) {
        if (level.isClientSide()) return;

        // Chest restoration: when player breaks the stage-bonus chest, restore magic block
        if (state.getBlock() == Blocks.CHEST && level instanceof ServerLevel sl
                && SkyNyxMarker.isPresent(sl)) {
            // Only restore at the magic block spawn position
            if (pos.equals(new BlockPos(0, 70, 0))) {
                sl.setBlockAndUpdate(pos, SkyNyxBlocks.MAGIC_BLOCK.defaultBlockState());
                return;
            }
        }

        if (!(state.getBlock() instanceof dev.skynyx.block.MagicBlock)) return;
        if (!(playerEntity instanceof ServerPlayer player)) return;

        ServerLevel serverLevel = (ServerLevel) level;
        ProgressionManager progression = ProgressionManager.get(serverLevel);

        long breaksBefore = progression.onMagicBlockBroken();
        long totalBreaks  = progression.getTotalMagicBreaks();
        int  currentStage = progression.getCurrentStageNumber();

        // Drop from pool
        Block toDrop = BlockPool.randomBlock(currentStage, serverLevel.getRandom());
        Block.dropResources(toDrop.defaultBlockState(), serverLevel, pos);

        // Respawn magic block immediately
        serverLevel.setBlockAndUpdate(pos, SkyNyxBlocks.MAGIC_BLOCK.defaultBlockState());

        // Stage advancement
        if (progression.justUnlockedStage(breaksBefore)) {
            handleStageUnlock(serverLevel, player, progression.getCurrentStageNumber(), pos);
        }

        // Random bonus chest every 100 breaks (32% chance) — also in Endless mode
        int interval = SkyNyxConfig.get().bonusChestInterval;      // 100
        int chance   = SkyNyxConfig.get().bonusChestChancePercent; // 32
        if (totalBreaks % interval == 0
                && serverLevel.getRandom().nextInt(100) < chance) {
            BonusChestHandler.spawnRandom(serverLevel, pos, player);
        }

        // Merchant spawn every 100 breaks
        if (progression.isMerchantSpawnMilestone()) {
            SkyNyxMerchantSpawner.trySpawn(serverLevel, pos);
        }

        // Sync HUD
        SkyNyxPackets.sendHudSync(player, serverLevel);
    }

    private static void handleStageUnlock(ServerLevel level, ServerPlayer player,
                                          int newStage, BlockPos pos) {
        SkyNyxMod.LOGGER.info("[SkyNyx] Stage {} unlocked!", newStage);

        // Guaranteed chest on stage unlock
        BonusChestHandler.spawnGuaranteed(level, pos, player);

        // Stage-up title
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 20));
        player.connection.send(new ClientboundSetTitleTextPacket(
                Component.literal("§6§l✦ Этап " + newStage + " открыт! ✦")));
        player.connection.send(new ClientboundSetSubtitleTextPacket(
                Component.literal("§7Новые блоки добавлены в пул.")));
        player.sendSystemMessage(Component.literal(
                "§6§l[SkyNyx]§r §aЭтап §6" + newStage + " §aоткрыт! Новые блоки теперь доступны."));

        // Endless mode announcement
        if (newStage == 32) {
            SkyNyxMod.LOGGER.info("[SkyNyx] Player reached Endless mode!");
            player.connection.send(new ClientboundSetTitlesAnimationPacket(20, 100, 40));
            player.connection.send(new ClientboundSetTitleTextPacket(
                    Component.literal("§5§l✦ SkyNyx ∞ ✦")));
            player.connection.send(new ClientboundSetSubtitleTextPacket(
                    Component.literal("§dВсе блоки открыты. Пустота твоя.")));
        }
    }

    // -------------------------------------------------------------------------

    static boolean isSkyNyxWorld(ServerLevel level) {
        return SkyNyxMarker.isPresent(level);
    }
}
