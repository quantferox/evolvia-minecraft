package dev.quantferox.client.hud;

import dev.quantferox.network.EvolviaHudPayload;

/** Текущее состояние HUD, обновляется пакетом с сервера. */
public final class ClientHudState {
  public static volatile boolean active = false;
  public static volatile int stage = 1;
  public static volatile int inStage = 0;
  public static volatile int need = 50;
  public static volatile boolean endless = false;
  public static volatile int total = 0;

  private ClientHudState() {
  }

  public static void update(EvolviaHudPayload p) {
    active = p.active();
    stage = p.stage();
    inStage = p.inStage();
    need = p.need();
    endless = p.endless();
    total = p.total();
  }
}
