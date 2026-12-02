package com.zavk1n.bqol.features;

import com.zavk1n.bqol.BQoL;
import com.zavk1n.bqol.config.MainConfig;
import com.zavk1n.bqol.utils.liteapi.LiteApiManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public class BetterHolograms {
    private BetterHolograms() {}

    private static BetterHolograms instance;
    private final MainConfig config = MainConfig.getInstance();

    private final BlockedFeatures blocked = new BlockedFeatures();
    private static class BlockedFeatures {
        boolean main;
        boolean visibleArmorStand;
        boolean antiHolograms;
        boolean raycasting;
    }

    private static boolean currentHologram;

    public static void initialize() {
        if (instance == null) {
            instance = new BetterHolograms();
            instance.refreshBlockedStatusInternal();
            BQoL.LOGGER.info("Better Holograms initialized");
        }
    }

    public static BetterHolograms getInstance() {
        if (instance == null) {
            initialize();
        }

        return instance;
    }

    public static void refreshBlockedStatus() {
        if (instance != null) instance.refreshBlockedStatusInternal();
    }

    public static boolean isEnabled() {
        return instance != null && instance.isEnabledInternal();
    }

    public static void setEnabled(boolean enabled) {
        if (instance != null) instance.setEnabledInternal(enabled);
    }

    public static boolean isVisibleArmorStandEnabled() {
        return instance != null && instance.isVisibleArmorStandEnabledInternal();
    }

    public static void setVisibleArmorStandEnabled(boolean enabled) {
        if (instance != null) instance.setVisibleArmorStandEnabledInternal(enabled);
    }

    public static boolean isAntiHologramsEnabled() {
        return instance != null && instance.isAntiHologramsEnabledInternal();
    }

    public static void setAntiHologramsEnabled(boolean enabled) {
        if (instance != null) instance.setAntiHologramsEnabledInternal(enabled);
    }

    public static boolean isRaycastingEnabled() {
        return instance != null && instance.isRaycastingEnabledInternal();
    }

    public static void setRaycastingEnabled(boolean enabled) {
        if (instance != null) instance.setRaycastingEnabledInternal(enabled);
    }

    private void refreshBlockedStatusInternal() {
        blocked.main = LiteApiManager.isFeatureBlocked("better_holograms");
        blocked.visibleArmorStand = LiteApiManager.isFeatureBlocked("better_holograms_visible_armor_stand");
        blocked.antiHolograms = LiteApiManager.isFeatureBlocked("better_holograms_anti_holograms");
        blocked.raycasting = LiteApiManager.isFeatureBlocked("better_holograms_raycasting");
    }

    private boolean isEnabledInternal() {
        return config.isBetterHologramsEnabled() && !blocked.main;
    }

    private void setEnabledInternal(boolean enabled) {
        config.setBetterHologramsEnabled(enabled);

        refreshBlockedStatusInternal();
    }

    private boolean isVisibleArmorStandEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterHologramsVisibleArmorStand()
            && !blocked.visibleArmorStand;
    }

    private void setVisibleArmorStandEnabledInternal(boolean enabled) {
        config.setBetterHologramsVisibleArmorStand(enabled);
    }

    private boolean isAntiHologramsEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterHologramsAntiHolograms()
            && !blocked.antiHolograms;
    }

    private void setAntiHologramsEnabledInternal(boolean enabled) {
        config.setBetterHologramsAntiHolograms(enabled);
    }

    private boolean isRaycastingEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterHologramsRaycasting()
            && !blocked.raycasting;
    }

    private void setRaycastingEnabledInternal(boolean enabled) {
        config.setBetterHologramsRaycasting(enabled);
    }

    public static boolean isHologram(ArmorStandEntity stand) {
        return stand != null && stand.hasCustomName();
    }

    public static void begin() {
        currentHologram = true;
    }

    public static void end() {
        currentHologram = false;
    }

    public static boolean isCurrentHologram() {
        return currentHologram;
    }

    public static boolean canSeeHologram(ArmorStandEntity stand) {
        if (stand == null || !isRaycastingEnabled()) {
            return true;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return true;
        }

        Vec3d start = client.player.getEyePos();
        Vec3d end = stand.getBoundingBox().getCenter();

        BlockHitResult hit = client.world.raycast(new RaycastContext(start, end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, client.player));

        return hit.getPos().squaredDistanceTo(end) < 1.0E-4;
    }
}