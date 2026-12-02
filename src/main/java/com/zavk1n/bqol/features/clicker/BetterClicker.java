
package com.zavk1n.bqol.features.clicker;

import com.zavk1n.bqol.BQoL;
import com.zavk1n.bqol.config.MainConfig;
import com.zavk1n.bqol.mixin.ACCESSORMinecraftClient;
import com.zavk1n.bqol.utils.chat.Chat;
import com.zavk1n.bqol.utils.liteapi.LiteApiManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.item.ItemStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Items;

import java.util.Locale;

public class BetterClicker {

    private static BetterClicker instance;
    private MinecraftClient client;
    private final MainConfig config = MainConfig.getInstance();

    private final BlockedFeatures blocked = new BlockedFeatures();

    private static class BlockedFeatures {
        private boolean main;
    }

    private enum Mode {
        NONE, LMB, RMB, BOTH, EAT, DRINK, JUMP
    }

    private Mode mode = Mode.NONE;

    private double delay = 50.0;

    private long delayNanos;
    private long nextAction;

    private boolean syntheticAttack;
    private boolean syntheticUse;
    private boolean syntheticJump;

    private MinecraftClient mc() {
        if (client == null) {
            client = MinecraftClient.getInstance();
        }
        return client;
    }

    public static void initialize() {
        if (instance != null) {
            return;
        }

        instance = new BetterClicker();

        BQoL.LOGGER.info("Better Clicker initialized");
    }

    public static BetterClicker getInstance() {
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
        if (instance != null) {
            instance.setEnabledInternal(enabled);
        }
    }

    public void refreshBlockedStatusInternal() {
        blocked.main = LiteApiManager.isFeatureBlocked("better_clicker");
    }

    public boolean isEnabledInternal() {
        return config.isBetterClickerEnabled() && !blocked.main;
    }

    public void setEnabledInternal(boolean enabled) {
        config.setBetterClickerEnabled(enabled);

        refreshBlockedStatusInternal();

        if (!isEnabledInternal()) {
            stop();
        }
    }

    public void executeCommand(String[] args) {
        MinecraftClient mc = mc();

        if (args.length == 1 && args[0].equalsIgnoreCase("stop")) {
            stop();
            Chat.info(mc, message("Кликер остановлен."));
            return;
        }

        if (!isEnabledInternal()) {
            Chat.info(mc, message("Better Clicker выключен или заблокирован."));
            return;
        }

        if (args.length != 2) {
            Chat.info(mc, message("Использование: .clicker <LMB/RMB/both/eat/drink/jump/stop> <задержка>"));
            return;
        }

        Mode selected;

        try {
            String modeName = args[0].toUpperCase(Locale.ROOT);

            if (modeName.equals("LMB+RMB") || modeName.equals("BOTH")) {
                selected = Mode.BOTH;
            } else {
                selected = Mode.valueOf(modeName);
            }

        } catch (IllegalArgumentException e) {
            Chat.info(mc, message("Неизвестный режим: " + args[0]));
            return;
        }

        if (selected == Mode.NONE) {
            stop();
            return;
        }

        double selectedDelay;

        try {
            selectedDelay = Double.parseDouble(args[1].replace(',', '.'));
        } catch (NumberFormatException e) {
            Chat.info(mc, message("Задержка должна быть числом."));
            return;
        }

        if (!Double.isFinite(selectedDelay) || selectedDelay < 0.1 || selectedDelay > 1000000) {
            Chat.info(mc, message("Задержка должна быть от 0.1 до 1000000 ms."));
            return;
        }

        stop();

        mode = selected;
        delay = selectedDelay;

        delayNanos = Math.round(delay * 1_000_000.0);
        nextAction = System.nanoTime();

        Chat.info(mc, message("Запущен " + selected.name() + " | Задержка: " + delay + " ms"));
    }


    public void onTick(MinecraftClient client) {
        syntheticAttack = false;
        syntheticUse = false;
        syntheticJump = false;

        if (mode == Mode.NONE) {
            return;
        }

        if (!isEnabledInternal() || client.player == null || client.world == null) {
            stop();
            return;
        }

        if (client.currentScreen != null) {
            return;
        }

        long now = System.nanoTime();

        switch (mode) {
            case JUMP -> syntheticJump = true;
            case EAT -> {
                ItemStack mainHand = client.player.getMainHandStack();
                ItemStack offHand = client.player.getOffHandStack();

                syntheticUse = isFood(mainHand) || isFood(offHand);
            }

            case DRINK -> {
                ItemStack mainHand = client.player.getMainHandStack();
                ItemStack offHand = client.player.getOffHandStack();

                syntheticUse = isDrink(mainHand) || isDrink(offHand);
            }

            case LMB, RMB, BOTH -> {
                if (now < nextAction) {
                    return;
                }

                if (mode == Mode.LMB || mode == Mode.BOTH) {
                    ((ACCESSORMinecraftClient) (Object) client).bqol$doAttack();
                }

                if (mode == Mode.RMB || mode == Mode.BOTH) {
                    syntheticUse = true;
                }

                nextAction = now + delayNanos;
            }

            default -> stop();
        }
    }

    private boolean isFood(ItemStack stack) {
        return stack.contains(DataComponentTypes.FOOD);
    }

    private boolean isDrink(ItemStack stack) {
        return stack.isOf(Items.POTION)
            || stack.isOf(Items.HONEY_BOTTLE)
            || stack.isOf(Items.MILK_BUCKET);
    }

    public boolean onCommand(String message) {
        return handleCommand(message);
    }

    public boolean handleCommand(String message) {
        String trimmed = message.trim();

        if (!trimmed.equalsIgnoreCase(".clicker") && !trimmed.toLowerCase(Locale.ROOT).startsWith(".clicker ")) {
            return true;
        }

        String arguments = trimmed.length() > 8 ? trimmed.substring(8).trim() : "";
        String[] args = arguments.isEmpty() ? new String[0] : arguments.split("\\s+");

        executeCommand(args);

        return false;
    }

    private void releaseKeys() {
        syntheticAttack = false;
        syntheticUse = false;
        syntheticJump = false;
    }

    public void stop() {
        releaseKeys();

        mode = Mode.NONE;

        nextAction = 0;
        delayNanos = 0;
    }

    public static boolean isSyntheticPressed(KeyBinding key) {
        if (instance == null) {
            return false;
        }

        MinecraftClient mc = instance.mc();

        if (key == mc.options.attackKey) {
            return instance.syntheticAttack;
        }

        if (key == mc.options.useKey) {
            return instance.syntheticUse;
        }

        if (key == mc.options.jumpKey) {
            return instance.syntheticJump;
        }

        return false;
    }

    private static Text message(String text) {
        return Text.literal(text);
    }
}
