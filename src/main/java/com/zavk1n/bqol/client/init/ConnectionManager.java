package com.zavk1n.bqol.client.init;

import com.zavk1n.bqol.BQoL;
import com.zavk1n.bqol.features.BetterHealth;
import com.zavk1n.bqol.utils.liteapi.LiteApiManager;

import com.zavk1n.bqol.utils.serverchecker.ServerChecker;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;

import java.util.HashSet;

@Environment(EnvType.CLIENT)
public final class ConnectionManager {
    private ConnectionManager() {}

    private static long connectionId;

    public static void register() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> onJoin(client));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> onDisconnect(client));
    }

    private static void onJoin(MinecraftClient client) {
        BetterHealth.resetDisplay();

        long currentConnection = ++connectionId;

        ServerChecker.updateServerType();

        /// Blocking No Blindness & Bridge Guard on HolyWorld
        LiteApiManager.manualUnblock("better_fog_no_blindness");
        LiteApiManager.manualUnblock("better_movement_bridge_guard");

        if (ServerChecker.isHolyWorld()) {
            LiteApiManager.manualBlock("better_fog_no_blindness");
            LiteApiManager.manualBlock("better_movement_bridge_guard");
        }

        LiteApiManager.sendRequest()
            .thenAcceptAsync(response -> {
                if (currentConnection != connectionId) {
                    return;
                }

                if (response == null) {
                    BQoL.LOGGER.warn("LiteApi returned a null response");
                    return;
                }

                if (response.isOk()) {
                    LiteApiManager.updateBlocklist(new HashSet<>(response.blocklist()));
                    refreshAllModulesBlockedStatus();
                } else {
                    BQoL.LOGGER.warn("LiteApi error response: {} ({})", response.error(), response.message());
                }
            }, client)
            .exceptionally(throwable -> {
                BQoL.LOGGER.error("Failed to check LiteApi features", throwable);
                return null;
            });
    }

    private static void onDisconnect(MinecraftClient client) {
        connectionId++;

        BetterHealth.resetDisplay();

        /// Unblocking No Blindness & Bridge Guard on HolyWorld
        LiteApiManager.manualUnblock("better_fog_no_blindness");
        LiteApiManager.manualUnblock("better_movement_bridge_guard");

        LiteApiManager.reset();

        refreshAllModulesBlockedStatus();
    }

    private static void refreshAllModulesBlockedStatus() {
        for (FeatureRegistry feature : FeatureRegistry.values()) {
            feature.refreshBlockedStatus();
        }
    }
}