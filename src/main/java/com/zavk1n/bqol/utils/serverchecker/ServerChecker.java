package com.zavk1n.bqol.utils.serverchecker;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

import java.util.Locale;
import java.util.Objects;

public class ServerChecker {
    private static MinecraftClient mc() {
        if (client == null) {
            client = MinecraftClient.getInstance();
        }

        return client;
    }

    private static MinecraftClient client;
    public enum ServerType {
        OTHER,
        HOLYWORLD,
        FUNTIME,
        REALLYWORLD,
        FILLCUBE,
        FAKETIME,
        NOOBPVP,
        AORMIO,
        PROSTOTRAINER
    }

    private static String cachedServerAddress;
    public static ServerType cachedServerType = ServerType.OTHER;

    private ServerChecker () {}

    public static void updateServerType() {
        MinecraftClient client = mc();
        ServerInfo server = client.getCurrentServerEntry();

        String address = server != null ? server.address : null;

        if (Objects.equals(cachedServerAddress, address)) {
            return;
        }

        cachedServerAddress = address;

        if (address == null || address.isEmpty()) {
            cachedServerType = ServerType.OTHER;
            return;
        }

        String normalized = address.toLowerCase(Locale.ROOT);

        if (normalized.contains("holyworld")) {
            cachedServerType = ServerType.HOLYWORLD;
        } else if (normalized.contains("funtime")) {
            cachedServerType = ServerType.FUNTIME;
        } else if (normalized.contains("reallyworld")) {
            cachedServerType = ServerType.REALLYWORLD;
        } else if (normalized.contains("fillcube")) {
            cachedServerType = ServerType.FILLCUBE;
        } else if (normalized.contains("faketime")) {
            cachedServerType = ServerType.FAKETIME;
        } else if (normalized.contains("noob-pvp")) {
            cachedServerType = ServerType.NOOBPVP;
        } else if (normalized.contains("aormio")) {
            cachedServerType = ServerType.AORMIO;
        } else if (normalized.contains("prostotrainer")) {
            cachedServerType = ServerType.PROSTOTRAINER;
        }
        else {
            cachedServerType = ServerType.OTHER;
        }
    }

    public static boolean isHolyWorld() {
        return cachedServerType == ServerType.HOLYWORLD;
    }

    public static boolean isFunTime() {
        return cachedServerType == ServerType.FUNTIME;
    }

    public static boolean isReallyWorld() {
        return cachedServerType == ServerType.REALLYWORLD;
    }

    public static boolean isFillCube() {
        return cachedServerType == ServerType.FILLCUBE;
    }

    public static boolean isFakeTime() {
        return cachedServerType == ServerType.FAKETIME;
    }

    public static boolean isNoobPvP() {
        return cachedServerType == ServerType.NOOBPVP;
    }

    public static boolean isAormio() {
        return cachedServerType == ServerType.AORMIO;
    }

    public static boolean isProstoTrainer() {
        return cachedServerType == ServerType.PROSTOTRAINER;
    }
}
