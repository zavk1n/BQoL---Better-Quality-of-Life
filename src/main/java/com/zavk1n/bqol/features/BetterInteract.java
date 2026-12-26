package com.zavk1n.bqol.features;

import com.zavk1n.bqol.BQoL;
import com.zavk1n.bqol.config.MainConfig;
import com.zavk1n.bqol.utils.liteapi.LiteApiManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.vehicle.AbstractBoatEntity;

public class BetterInteract {
    private BetterInteract() {}

    private static BetterInteract instance;
    private final MainConfig config = MainConfig.getInstance();

    private final BlockedFeatures blocked = new BlockedFeatures();
    private static class BlockedFeatures {
        boolean main;
        boolean clickThrough;
        boolean autoSigns;
        boolean antiSigns;
        boolean safeHarvest;
        boolean boatItemView;
    }

    public static void initialize() {
        if (instance == null) {
            instance = new BetterInteract();
            instance.refreshBlockedStatusInternal();
            BQoL.LOGGER.info("Better Interact initialized");
        }
    }

    public static BetterInteract getInstance() {
        if (instance == null)
            initialize();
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

    public static boolean isClickThroughEnabled() {
        return instance != null && instance.isClickThroughEnabledInternal();
    }

    public static void setClickThroughEnabled(boolean enabled) {
        if (instance != null) instance.setClickThroughEnabledInternal(enabled);
    }

    public static boolean isAntiSignsEnabled() {
        return instance != null && instance.isAntiSignsEnabledInternal();
    }

    public static void setAntiSignsEnabled(boolean enabled) {
        if (instance != null) instance.setAntiSignsEnabledInternal(enabled);
    }

    public static boolean isAutoSignsEnabled() {
        return instance != null && instance.isAutoSignsEnabledInternal();
    }

    public static void setAutoSignsEnabled(boolean enabled) {
        if (instance != null) instance.setAutoSignsEnabledInternal(enabled);
    }

    public static boolean isSafeHarvestEnabled() {
        return instance != null && instance.isSafeHarvestEnabledInternal();
    }

    public static void setSafeHarvestEnabled(boolean enabled) {
        if (instance != null) instance.setSafeHarvestEnabledInternal(enabled);
    }

    public static boolean isBoatItemViewEnabled() {
        return instance != null && instance.isBoatItemViewEnabledInternal();
    }

    public static void setBoatItemViewEnabled(boolean enabled) {
        if (instance != null) instance.setBoatItemViewEnabledInternal(enabled);
    }

    private void refreshBlockedStatusInternal() {
        blocked.main = LiteApiManager.isFeatureBlocked("better_interact");
        blocked.clickThrough = LiteApiManager.isFeatureBlocked("better_interact_click_through");
        blocked.antiSigns = LiteApiManager.isFeatureBlocked("better_interact_anti_signs");
        blocked.autoSigns = LiteApiManager.isFeatureBlocked("better_interact_auto_signs");
        blocked.safeHarvest = LiteApiManager.isFeatureBlocked("better_interact_safe_harvest");
        blocked.boatItemView = LiteApiManager.isFeatureBlocked("better_interact_boat_item_view");
    }

    private boolean isEnabledInternal() {
        return config.isBetterInteractEnabled() && !blocked.main;
    }

    private void setEnabledInternal(boolean enabled) {
        config.setBetterInteractEnabled(enabled);

        refreshBlockedStatusInternal();
    }

    private boolean isClickThroughEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterInteractClickThrough()
            && !blocked.clickThrough;
    }

    private void setClickThroughEnabledInternal(boolean enabled) {
        config.setBetterInteractClickThrough(enabled);
    }

    private boolean isAntiSignsEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterInteractAntiSigns()
            && !blocked.antiSigns;
    }

    private void setAntiSignsEnabledInternal(boolean enabled) {
        config.setBetterInteractAntiSigns(enabled);
    }

    private boolean isAutoSignsEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterInteractAutoSigns()
            && !blocked.autoSigns;
    }

    private void setAutoSignsEnabledInternal(boolean enabled) {
        config.setBetterInteractAutoSigns(enabled);
    }

    private boolean isSafeHarvestEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterInteractSafeHarvest()
            && !blocked.safeHarvest;
    }

    private void setSafeHarvestEnabledInternal(boolean enabled) {
        config.setBetterInteractSafeHarvest(enabled);
    }

    private boolean isBoatItemViewEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterInteractBoatItemView()
            && !blocked.boatItemView;
    }

    private void setBoatItemViewEnabledInternal(boolean enabled) {
        config.setBetterInteractBoatItemView(enabled);
    }

    public static boolean shouldShowBoatItemView() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (!isBoatItemViewEnabled()
            || client.player == null
            || !(client.player.getVehicle() instanceof AbstractBoatEntity boat)) {
            return false;
        }

        return boat.getVelocity().horizontalLengthSquared() > 1.0E-6;
    }
}