package dev.skynyx.client.hud;

import dev.skynyx.SkyNyxMod;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * SkyNyx HUD — прогресс-бар в верхней части экрана.
 *
 * Режим прогрессии (этапы 1–32):
 * ┌────────────────────────────────────────────────────────────────┐
 * │  ✦ Этап 5 / 32                                                 │
 * │  [████████████████░░░░░░░░░░░░░░░░░░]  1 234 / 6 000          │
 * └────────────────────────────────────────────────────────────────┘
 *
 * Endless режим:
 * ┌────────────────────────────────────────────────────────────────┐
 * │  ✦ SkyNyx ∞  ·  Рекорд: 87 432                                │
 * └────────────────────────────────────────────────────────────────┘
 */
public final class ProgressHudRenderer implements HudElement {

    private static final Identifier HUD_ID = SkyNyxMod.id("progress_hud");

    // -------------------------------------------------------------------------
    // State (synced from server via ClientPackets)
    // -------------------------------------------------------------------------
    private static long    totalBreaks   = 0;
    private static int     currentStage  = 1;
    private static long    nextThreshold = 50;
    private static boolean endless       = false;
    private static boolean inSkyNyxWorld = false;

    // -------------------------------------------------------------------------
    // Colors
    // -------------------------------------------------------------------------
    private static final int COL_GOLD        = 0xFFFFD700;
    private static final int COL_GOLD_DIM    = 0xFFB8860B;
    private static final int COL_PURPLE      = 0xFFAA55FF;
    private static final int COL_WHITE       = 0xFFFFFFFF;
    private static final int COL_GRAY        = 0xFF888888;
    private static final int COL_BG          = 0xDD0A0A14;   // near-black, slight blue tint
    private static final int COL_BAR_FILL    = 0xFF8A2BE2;   // blue-violet fill
    private static final int COL_BAR_FILL2   = 0xFFFF8C00;   // orange accent (last 10%)
    private static final int COL_BAR_EMPTY   = 0xFF2A2A3A;
    private static final int COL_BORDER      = 0xFF5A3080;   // subtle purple border

    private static final int BAR_W  = 200;
    private static final int BAR_H  = 4;
    private static final int PAD    = 6;

    private ProgressHudRenderer() {}

    // -------------------------------------------------------------------------
    // Registration + state update
    // -------------------------------------------------------------------------

    public static void register() {
        HudElementRegistry.addFirst(HUD_ID, new ProgressHudRenderer());
        SkyNyxMod.LOGGER.info("[SkyNyx] HUD renderer registered.");
    }

    public static void updateState(long breaks, int stage, long next, boolean isEndless) {
        totalBreaks   = breaks;
        currentStage  = stage;
        nextThreshold = next;
        endless       = isEndless;
        inSkyNyxWorld = true;
    }

    public static void setNotInSkyNyxWorld() {
        inSkyNyxWorld = false;
    }

    // -------------------------------------------------------------------------
    // Render
    // -------------------------------------------------------------------------

    @Override
    public void extractRenderState(GuiGraphicsExtractor ctx, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !inSkyNyxWorld) return;

        Font font = mc.font;
        int sw = ctx.guiWidth();

        if (endless) {
            renderEndless(ctx, font, sw);
        } else {
            renderProgress(ctx, font, sw);
        }
    }

    // -------------------------------------------------------------------------

    private static void renderProgress(GuiGraphicsExtractor ctx, Font font, int sw) {
        // ── text lines ──────────────────────────────────────────────────────
        String line1 = "✦ Этап " + currentStage + " / 32";
        long   prev  = stageStart();
        long   span  = nextThreshold - prev;
        long   done  = totalBreaks - prev;
        String line2 = formatNumber(totalBreaks) + " / " + formatNumber(nextThreshold)
                + "  (" + formatNumber(nextThreshold - totalBreaks) + " осталось)";

        int w1 = font.width(line1);
        int w2 = font.width(line2);
        int contentW = Math.max(Math.max(w1, w2), BAR_W) + PAD * 2;
        int x0 = (sw - contentW) / 2;

        // layout
        int textH   = font.lineHeight;
        int totalH  = PAD + textH + 3 + BAR_H + 2 + textH + PAD;
        int y0      = 2;

        // ── background ───────────────────────────────────────────────────────
        ctx.fill(x0, y0, x0 + contentW, y0 + totalH, COL_BG);
        // border
        ctx.horizontalLine(x0, x0 + contentW - 1, y0,              COL_BORDER);
        ctx.horizontalLine(x0, x0 + contentW - 1, y0 + totalH - 1, COL_BORDER);
        ctx.verticalLine  (x0,              y0, y0 + totalH, COL_BORDER);
        ctx.verticalLine  (x0 + contentW - 1, y0, y0 + totalH, COL_BORDER);

        // ── stage title ───────────────────────────────────────────────────────
        int yLine1 = y0 + PAD;
        ctx.text(font, line1, x0 + PAD, yLine1, COL_GOLD);

        // ── progress bar ─────────────────────────────────────────────────────
        int barY  = yLine1 + textH + 3;
        int barX  = x0 + (contentW - BAR_W) / 2;
        float pct = (span > 0) ? (float) done / span : 1f;
        pct = Math.max(0f, Math.min(1f, pct));
        int filled = (int)(BAR_W * pct);

        // empty
        ctx.fill(barX, barY, barX + BAR_W, barY + BAR_H, COL_BAR_EMPTY);
        // fill — orange tint in last 10%
        if (filled > 0) {
            int midX = barX + (int)(BAR_W * 0.9f);
            if (filled <= BAR_W * 0.9f) {
                ctx.fill(barX, barY, barX + filled, barY + BAR_H, COL_BAR_FILL);
            } else {
                ctx.fill(barX,  barY, midX,         barY + BAR_H, COL_BAR_FILL);
                ctx.fill(midX,  barY, barX + filled, barY + BAR_H, COL_BAR_FILL2);
            }
        }
        // bar border
        ctx.horizontalLine(barX, barX + BAR_W - 1, barY,          COL_GOLD_DIM);
        ctx.horizontalLine(barX, barX + BAR_W - 1, barY + BAR_H,  COL_GOLD_DIM);
        ctx.verticalLine  (barX,          barY, barY + BAR_H + 1, COL_GOLD_DIM);
        ctx.verticalLine  (barX + BAR_W,  barY, barY + BAR_H + 1, COL_GOLD_DIM);

        // ── count text ────────────────────────────────────────────────────────
        int yLine2 = barY + BAR_H + 2;
        int x2 = x0 + (contentW - font.width(line2)) / 2;
        ctx.text(font, line2, x2, yLine2, COL_GRAY);
    }

    // -------------------------------------------------------------------------

    private static void renderEndless(GuiGraphicsExtractor ctx, Font font, int sw) {
        String text = "✦ SkyNyx ∞  ·  Рекорд: " + formatNumber(totalBreaks);
        int tw = font.width(text);
        int contentW = tw + PAD * 2;
        int x0 = (sw - contentW) / 2;
        int totalH = PAD + font.lineHeight + PAD;
        int y0 = 2;

        ctx.fill(x0, y0, x0 + contentW, y0 + totalH, COL_BG);
        ctx.horizontalLine(x0, x0 + contentW - 1, y0,              COL_BORDER);
        ctx.horizontalLine(x0, x0 + contentW - 1, y0 + totalH - 1, COL_BORDER);
        ctx.verticalLine  (x0,              y0, y0 + totalH, COL_BORDER);
        ctx.verticalLine  (x0 + contentW - 1, y0, y0 + totalH, COL_BORDER);

        ctx.text(font, text, x0 + PAD, y0 + PAD, COL_PURPLE);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /** Break count at the start of the current stage (approximated by threshold of prev stage). */
    private static long stageStart() {
        // Stage thresholds: 0, 50, 100, 200, 350, 500, 750, 1000, 1500, 2000...
        // We only have currentStage number here — compute from known table
        return switch (currentStage) {
            case 1  -> 0L;
            case 2  -> 50L;
            case 3  -> 100L;
            case 4  -> 200L;
            case 5  -> 350L;
            case 6  -> 500L;
            case 7  -> 750L;
            case 8  -> 1_000L;
            case 9  -> 1_500L;
            case 10 -> 2_000L;
            case 11 -> 2_750L;
            case 12 -> 3_500L;
            case 13 -> 4_500L;
            case 14 -> 6_000L;
            case 15 -> 8_000L;
            case 16 -> 12_000L;
            case 17 -> 16_000L;
            case 18 -> 18_000L;
            case 19 -> 20_000L;
            case 20 -> 22_000L;
            case 21 -> 24_000L;
            case 22 -> 26_000L;
            case 23 -> 28_000L;
            case 24 -> 30_000L;
            case 25 -> 32_000L;
            case 26 -> 34_000L;
            case 27 -> 36_000L;
            case 28 -> 38_000L;
            case 29 -> 41_000L;
            case 30 -> 44_000L;
            case 31 -> 47_000L;
            default -> 50_000L;
        };
    }

    private static String formatNumber(long n) {
        if (n == Long.MAX_VALUE) return "∞";
        if (n >= 1_000_000) return String.format("%.1fM", n / 1_000_000.0);
        if (n >= 1_000)     return String.format("%,d", n).replace(',', ' ');
        return String.valueOf(n);
    }
}
