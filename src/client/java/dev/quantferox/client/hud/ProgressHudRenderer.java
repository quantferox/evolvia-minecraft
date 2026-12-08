package dev.quantferox.client.hud;

import dev.quantferox.Evolvia;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;
import net.minecraft.world.level.Level;

/**
 * HUD прогрессии Evolvia: аккуратный топ-бар.
 * Виден ТОЛЬКО в Верхнем мире Evolvia (active-флаг от сервера):
 * в Незере, Энде и ванильных мирах — скрыт.
 */
public final class ProgressHudRenderer implements HudElement {

  /** Ширина панели HUD. */
  private static final int WIDTH = 240;
  private static final int HEIGHT = 26;

  public static void register() {
    HudElementRegistry.addLast(Evolvia.id("progress_hud"), new ProgressHudRenderer());
  }

  @Override
  public void extractRenderState(GuiGraphicsExtractor ctx, DeltaTracker deltaTracker) {
    if (!ClientHudState.active) {
      return;
    }
    Minecraft mc = Minecraft.getInstance();
    if (mc.level == null || mc.player == null) {
      return;
    }
    // Только Верхний мир (Незер/Энд — скрываем)
    if (mc.level.dimension() != Level.OVERWORLD) {
      return;
    }

    Font font = mc.font;
    int x = (ctx.guiWidth() - WIDTH) / 2;
    int y = 4;

    // --- панель: тёмный фон + тонкая золотая рамка
    ctx.fill(x, y, x + WIDTH, y + HEIGHT, 0xB40B0812);
    ctx.horizontalLine(x, x + WIDTH, y - 1, 0xFFC8A2FF);
    ctx.horizontalLine(x, x + WIDTH, y + HEIGHT, 0xFFC8A2FF);
    ctx.verticalLine(x, y - 1, y + HEIGHT, 0xFFC8A2FF);
    ctx.verticalLine(x + WIDTH, y - 1, y + HEIGHT, 0xFFC8A2FF);

    // --- текст: этап и счёт
    String line;
    if (ClientHudState.endless) {
      line = "✦ EVOLVIA ∞" + "   " + fmt(ClientHudState.total);
    } else {
      int done = ClientHudState.inStage;
      int goal = ClientHudState.inStage + ClientHudState.need;
      line = "Этап " + ClientHudState.stage + " / 32"
          + "   " + fmt(done) + " / " + fmt(goal);
    }
    ctx.centeredText(font, line, x + WIDTH / 2, y + 5, 0xFFF2E6C9);

    // --- прогресс-бар
    if (!ClientHudState.endless) {
      int barY = y + HEIGHT - 9;
      int barX = x + 10;
      int barW = WIDTH - 20;
      int barH = 4;

      double ratio = ClientHudState.need <= 0 ? 1.0
          : (double) ClientHudState.inStage / ClientHudState.need;
      ratio = Math.min(1.0, Math.max(0.0, ratio));

      ctx.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFFC8A2FF); // рамка бара
      ctx.fill(barX, barY, barX + barW, barY + barH, 0xFF1B1626); // трек
      int filled = (int) (barW * ratio);
      // фиолетовый -> оранжевый на последних 10%
      int color = ratio > 0.9 ? 0xFFFF8C00 : 0xFF9B59B6;
      ctx.fill(barX, barY, barX + filled, barY + barH, color);
    }
  }

  private static String fmt(int n) {
    return String.format("%,d", n).replace(',', ' ');
  }
}
