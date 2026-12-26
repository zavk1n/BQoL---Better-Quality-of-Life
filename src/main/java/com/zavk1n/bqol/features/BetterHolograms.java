package com.zavk1n.bqol.features;

import com.zavk1n.bqol.BQoL;
import com.zavk1n.bqol.config.MainConfig;
import com.zavk1n.bqol.utils.liteapi.LiteApiManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.Map;
import java.util.WeakHashMap;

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

    private static class RaycastCacheEntry {
        final Object world;
        final Vec3d eyePosition;
        final Vec3d standPosition;
        final boolean visible;
        final long tick;

        RaycastCacheEntry(Object world, Vec3d eyePosition, Vec3d standPosition, boolean visible, long tick) {
            this.world = world;
            this.eyePosition = eyePosition;
            this.standPosition = standPosition;
            this.visible = visible;
            this.tick = tick;
        }
    }

    private static final Map<ArmorStandEntity, RaycastCacheEntry> raycastCache = new WeakHashMap<>();

    private static final int CACHE_MAX_SIZE = 512;
    private static final long CACHE_DURATION = 2L;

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
        clearRaycastCache();
    }

    private boolean isVisibleArmorStandEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterHologramsVisibleArmorStand()
            && !blocked.visibleArmorStand;
    }

    private void setVisibleArmorStandEnabledInternal(boolean enabled) {
        config.setBetterHologramsVisibleArmorStand(enabled);
        clearRaycastCache();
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

        clearRaycastCache();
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

    public static void clearRaycastCache() {
        raycastCache.clear();
    }

    public static boolean canSeeHologram(ArmorStandEntity stand) {
        if (stand == null || !isRaycastingEnabled()) {
            return true;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return true;
        }

        Vec3d eyePosition = client.player.getEyePos();
        Vec3d standPosition = stand.getBoundingBox().getCenter();

        long currentTick = client.world.getTime();

        RaycastCacheEntry cached = raycastCache.get(stand);

        if (cached != null
            && cached.world == client.world
            && currentTick >= cached.tick
            && currentTick - cached.tick <= CACHE_DURATION
            && cached.eyePosition.squaredDistanceTo(eyePosition) < 0.01
            && cached.standPosition.squaredDistanceTo(standPosition) < 0.001) {
            return cached.visible;
        }

        boolean visible = checkMultiplePoints(client, stand, eyePosition);

        if (raycastCache.size() >= CACHE_MAX_SIZE) {
            raycastCache.clear();
        }

        raycastCache.put(stand, new RaycastCacheEntry(client.world, eyePosition, standPosition, visible, currentTick));

        return visible;
    }

    private static boolean checkMultiplePoints(MinecraftClient client, ArmorStandEntity stand, Vec3d eyePosition) {
        Box box = stand.getBoundingBox();

        double centerX = (box.minX + box.maxX) * 0.5;
        double centerY = (box.minY + box.maxY) * 0.5;
        double centerZ = (box.minZ + box.maxZ) * 0.5;

        double offsetX = Math.max(0.25, (box.maxX - box.minX) * 0.5);
        double offsetZ = Math.max(0.25, (box.maxZ - box.minZ) * 0.5);

        Vec3d[] targets = {
            new Vec3d(centerX, centerY, centerZ),

            new Vec3d(centerX, box.maxY + 0.25, centerZ),
            new Vec3d(centerX, box.maxY + 0.55, centerZ),
            new Vec3d(centerX, box.maxY + 0.85, centerZ),

            new Vec3d(centerX - offsetX, centerY, centerZ),
            new Vec3d(centerX + offsetX, centerY, centerZ),
            new Vec3d(centerX, centerY, centerZ - offsetZ),
            new Vec3d(centerX, centerY, centerZ + offsetZ),

            new Vec3d(centerX - offsetX, box.maxY + 0.45, centerZ),
            new Vec3d(centerX + offsetX, box.maxY + 0.45, centerZ),
            new Vec3d(centerX, box.maxY + 0.45, centerZ - offsetZ),
            new Vec3d(centerX, box.maxY + 0.45, centerZ + offsetZ)
        };

        for (Vec3d target : targets) {
            if (hasClearRaycast(client, eyePosition, target)) {
                return true;
            }
        }

        return false;
    }

    private static boolean hasClearRaycast(MinecraftClient client, Vec3d start, Vec3d end) {
        BlockHitResult hit = client.world.raycast(new RaycastContext(start, end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, client.player));

        return hit.getType() == HitResult.Type.MISS || hit.getPos().squaredDistanceTo(end) < 1.0E-4;
    }
}