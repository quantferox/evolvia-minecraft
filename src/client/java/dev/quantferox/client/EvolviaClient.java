package dev.quantferox.client;

import dev.quantferox.client.hud.ClientHudState;
import dev.quantferox.client.hud.ProgressHudRenderer;
import dev.quantferox.network.EvolviaHudPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class EvolviaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Приём HUD-пакета
		ClientPlayNetworking.registerGlobalReceiver(EvolviaHudPayload.TYPE,
				(payload, context) -> {
					ClientHudState.update(payload);
				});

		// Рендер HUD
		ProgressHudRenderer.register();
	}
}
