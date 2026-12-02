package com.zavk1n.bqol.features.chat.modes;

import com.zavk1n.bqol.config.MainConfig;
import com.zavk1n.bqol.features.chat.BetterChat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.player.PlayerEntity;

public class KillMessage {
    private KillMessage () {}

    private static final MainConfig config = MainConfig.getInstance();

    private static final long KILL_WINDOW_NANOS = 8_000_000_000L;
    private static final long KILL_REMOVE_WINDOW_NANOS = 2_000_000_000L;

    private static final float KILL_REMOVE_MAX_HEALTH = 10.0F;
    private static final float KILL_REMOVE_MAX_DISTANCE = 12.0F;

    private static float killTargetLastHealth = 20.0F;
    private static float killTargetLastDistance = 0.0F;

    private static PlayerEntity killTarget = null;

    private static long killTargetTime = 0L;

    private static KillMessage instance;

    public static void initialize() {
        if (instance == null) {
            instance = new KillMessage();
        }
    }

    public static KillMessage getInstance() {
        if (instance == null) {
            initialize();
        }

        return instance;
    }

    public static void onAttack(PlayerEntity victim) {
        if (!BetterChat.isBetterChatKillMessageEnabled()
            || victim == null
            || victim.isDead()) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        killTarget = victim;
        killTargetTime = System.nanoTime();
        killTargetLastHealth = victim.getHealth() + victim.getAbsorptionAmount();
        killTargetLastDistance = client.player != null ? client.player.distanceTo(victim) : 0.0F;
    }

    public static void onDeath(PlayerEntity victim) {
        if (killTarget == null
            || victim == null
            || !BetterChat.isBetterChatKillMessageEnabled()
            || !killTarget.getUuid().equals(victim.getUuid())) {
            return;
        }

        if (System.nanoTime() - killTargetTime > KILL_WINDOW_NANOS) {
            resetKillTarget();
            return;
        }

        resetKillTarget();
        sendKillMessage(MinecraftClient.getInstance(), victim);
    }

    public void tick(MinecraftClient client) {
        if (killTarget == null) {
            return;
        }

        long now = System.nanoTime();

        if (client.player == null
            || client.world == null
            || !BetterChat.isBetterChatKillMessageEnabled()
            || now - killTargetTime > KILL_WINDOW_NANOS) {
            resetKillTarget();
            return;
        }

        if (killTarget.isDead() || killTarget.getHealth() <= 0.0F) {
            PlayerEntity victim = killTarget;
            resetKillTarget();
            sendKillMessage(client, victim);
            return;
        }

        boolean gone = killTarget.isRemoved() || client.world.getEntityById(killTarget.getId()) != killTarget;

        if (gone) {
            PlayerEntity victim = killTarget;

            boolean recentHit = now - killTargetTime <= KILL_REMOVE_WINDOW_NANOS;
            boolean wasLow = killTargetLastHealth <= KILL_REMOVE_MAX_HEALTH;
            boolean wasClose = killTargetLastDistance <= KILL_REMOVE_MAX_DISTANCE;

            resetKillTarget();

            if (recentHit && wasLow && wasClose) {
                sendKillMessage(client, victim);
            }

            return;
        }

        killTargetLastHealth = killTarget.getHealth() + killTarget.getAbsorptionAmount();
        killTargetLastDistance = client.player.distanceTo(killTarget);
    }

    private static void sendKillMessage(MinecraftClient client, PlayerEntity victim) {
        if (client == null || client.player == null || victim == null) {
            return;
        }

        ClientPlayNetworkHandler handler = client.getNetworkHandler();

        if (handler == null) {
            return;
        }

        String text = config.getBetterChatKillMessageText();

        if (text == null || text.trim().isEmpty()) {
            return;
        }

        text = text.trim();

        if (text.startsWith("/")) {
            handler.sendChatCommand(text.substring(1));
        } else {
            handler.sendChatMessage(text);
        }
    }

    public static void resetKillTarget() {
        killTarget = null;
        killTargetTime = 0L;
        killTargetLastHealth = 20.0F;
        killTargetLastDistance = 0.0F;
    }
}
