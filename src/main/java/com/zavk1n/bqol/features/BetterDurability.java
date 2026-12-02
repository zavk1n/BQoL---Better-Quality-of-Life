package com.zavk1n.bqol.features;

import com.zavk1n.bqol.BQoL;
import com.zavk1n.bqol.config.MainConfig;
import com.zavk1n.bqol.utils.liteapi.LiteApiManager;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class BetterDurability {
    private BetterDurability() {}

    private static BetterDurability instance;
    private final MainConfig config = MainConfig.getInstance();

    private final BlockedFeatures blocked = new BlockedFeatures();
    private static class BlockedFeatures {
        boolean main;
        boolean armor;
        boolean tool;
    }

    public static void initialize() {
        if (instance == null) {
            instance = new BetterDurability();
            instance.refreshBlockedStatusInternal();
            BQoL.LOGGER.info("Better Durability initialized");
        }
    }

    public static BetterDurability getInstance() {
        if (instance == null) {
            initialize();
        }

        return instance;
    }

    public static void refreshBlockedStatus() {
        if (instance != null) {
            instance.refreshBlockedStatusInternal();
        }
    }

    public static boolean isEnabled() {
        return instance != null && instance.isEnabledInternal();
    }

    public static void setEnabled(boolean enabled) {
        getInstance().setEnabledInternal(enabled);
    }

    public static boolean isArmorEnabled() {
        return instance != null && instance.isArmorEnabledInternal();
    }

    public static void setArmorEnabled(boolean enabled) {
        getInstance().setArmorEnabledInternal(enabled);
    }

    public static boolean isToolEnabled() {
        return instance != null && instance.isToolEnabledInternal();
    }

    public static void setToolEnabled(boolean enabled) {
        getInstance().setToolEnabledInternal(enabled);
    }

    private void refreshBlockedStatusInternal() {
        blocked.main = LiteApiManager.isFeatureBlocked("better_durability");
        blocked.armor = LiteApiManager.isFeatureBlocked("better_durability_armor");
        blocked.tool = LiteApiManager.isFeatureBlocked("better_durability_tool");
    }

    private boolean isEnabledInternal() {
        return config.isBetterDurabilityEnabled() && !blocked.main;
    }

    private void setEnabledInternal(boolean enabled) {
        config.setBetterDurabilityEnabled(enabled);

        refreshBlockedStatusInternal();
    }

    private boolean isArmorEnabledInternal() {
        return config.isBetterDurabilityArmor() && !blocked.armor;
    }

    private void setArmorEnabledInternal(boolean enabled) {
        config.setBetterDurabilityArmor(enabled);
    }

    private boolean isToolEnabledInternal() {
        return config.isBetterDurabilityTool() && !blocked.tool;
    }

    private void setToolEnabledInternal(boolean enabled) {
        config.setBetterDurabilityTool(enabled);
    }

    public static boolean isTool(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.isDamageable()) {
            return false;
        }

        return stack.isOf(Items.WOODEN_SWORD)
            || stack.isOf(Items.STONE_SWORD)
            || stack.isOf(Items.IRON_SWORD)
            || stack.isOf(Items.GOLDEN_SWORD)
            || stack.isOf(Items.DIAMOND_SWORD)
            || stack.isOf(Items.NETHERITE_SWORD)

            || stack.isOf(Items.WOODEN_SHOVEL)
            || stack.isOf(Items.STONE_SHOVEL)
            || stack.isOf(Items.IRON_SHOVEL)
            || stack.isOf(Items.GOLDEN_SHOVEL)
            || stack.isOf(Items.DIAMOND_SHOVEL)
            || stack.isOf(Items.NETHERITE_SHOVEL)

            || stack.isOf(Items.WOODEN_AXE)
            || stack.isOf(Items.STONE_AXE)
            || stack.isOf(Items.IRON_AXE)
            || stack.isOf(Items.GOLDEN_AXE)
            || stack.isOf(Items.DIAMOND_AXE)
            || stack.isOf(Items.NETHERITE_AXE)

            || stack.isOf(Items.WOODEN_PICKAXE)
            || stack.isOf(Items.STONE_PICKAXE)
            || stack.isOf(Items.IRON_PICKAXE)
            || stack.isOf(Items.GOLDEN_PICKAXE)
            || stack.isOf(Items.DIAMOND_PICKAXE)
            || stack.isOf(Items.NETHERITE_PICKAXE)

            || stack.isOf(Items.WOODEN_HOE)
            || stack.isOf(Items.STONE_HOE)
            || stack.isOf(Items.IRON_HOE)
            || stack.isOf(Items.GOLDEN_HOE)
            || stack.isOf(Items.DIAMOND_HOE)
            || stack.isOf(Items.NETHERITE_HOE)

            || stack.isOf(Items.SHEARS)
            || stack.isOf(Items.BOW)
            || stack.isOf(Items.CROSSBOW);
    }

    public static boolean isArmor(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.isDamageable()) {
            return false;
        }

        return stack.isOf(Items.LEATHER_HELMET)
            || stack.isOf(Items.LEATHER_CHESTPLATE)
            || stack.isOf(Items.LEATHER_LEGGINGS)
            || stack.isOf(Items.LEATHER_BOOTS)

            || stack.isOf(Items.CHAINMAIL_HELMET)
            || stack.isOf(Items.CHAINMAIL_CHESTPLATE)
            || stack.isOf(Items.CHAINMAIL_LEGGINGS)
            || stack.isOf(Items.CHAINMAIL_BOOTS)

            | stack.isOf(Items.COPPER_HELMET)
            || stack.isOf(Items.COPPER_CHESTPLATE)
            || stack.isOf(Items.COPPER_LEGGINGS)
            || stack.isOf(Items.COPPER_BOOTS)

            || stack.isOf(Items.IRON_HELMET)
            || stack.isOf(Items.IRON_CHESTPLATE)
            || stack.isOf(Items.IRON_LEGGINGS)
            || stack.isOf(Items.IRON_BOOTS)

            || stack.isOf(Items.GOLDEN_HELMET)
            || stack.isOf(Items.GOLDEN_CHESTPLATE)
            || stack.isOf(Items.GOLDEN_LEGGINGS)
            || stack.isOf(Items.GOLDEN_BOOTS)

            || stack.isOf(Items.DIAMOND_HELMET)
            || stack.isOf(Items.DIAMOND_CHESTPLATE)
            || stack.isOf(Items.DIAMOND_LEGGINGS)
            || stack.isOf(Items.DIAMOND_BOOTS)

            || stack.isOf(Items.NETHERITE_HELMET)
            || stack.isOf(Items.NETHERITE_CHESTPLATE)
            || stack.isOf(Items.NETHERITE_LEGGINGS)
            || stack.isOf(Items.NETHERITE_BOOTS)

            || stack.isOf(Items.ELYTRA)
            || stack.isOf(Items.TURTLE_HELMET);
    }

    public static float getDurabilityPercent(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.isDamageable()) {
            return -1.0F;
        }

        int maxDamage = stack.getMaxDamage();
        int damage = stack.getDamage();

        if (maxDamage <= 0) {
            return -1.0F;
        }

        return Math.max(0.0F, (maxDamage - damage) * 100.0F / maxDamage);
    }

    public static int getDurabilityColor(float durabilityPercent) {
        if (durabilityPercent >= 75.0F) return 0x00DE00;
        if (durabilityPercent >= 50.0F) return 0xFFFF00;
        if (durabilityPercent >= 25.0F) return 0xFF8000;
        if (durabilityPercent >= 5.0F) return 0xE80000;

        return 0x800000;
    }

    public static int getDurabilityColor(ItemStack stack) {
        float percent = getDurabilityPercent(stack);

        if (percent < 0.0F) {
            return -1;
        }

        return 0xFF000000 | getDurabilityColor(percent);
    }

    public static int applyArmorDurabilityColor(ItemStack stack, int originalColor) {
        if (!isEnabled() || !isArmorEnabled() || !isArmor(stack)) {
            return originalColor;
        }

        return applyColor(stack, originalColor);
    }

    public static int applyToolDurabilityColor(ItemStack stack, int originalColor) {
        if (!isEnabled() || !isToolEnabled() || !isTool(stack)) {
            return originalColor;
        }

        return applyColor(stack, originalColor);
    }

    private static int applyColor(ItemStack stack, int originalColor) {
        int durabilityColor = getDurabilityColor(stack);

        if (durabilityColor == -1) {
            return originalColor;
        }

        return (originalColor & 0xFF000000) | (durabilityColor & 0x00FFFFFF);
    }
}