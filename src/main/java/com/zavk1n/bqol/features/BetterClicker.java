package com.zavk1n.bqol.features;

import com.zavk1n.bqol.BQoL;
import com.zavk1n.bqol.config.MainConfig;
import com.zavk1n.bqol.mixin.ACCESSORBossHealthOverlay;
import com.zavk1n.bqol.mixin.ACCESSORClickerFishing;
import com.zavk1n.bqol.mixin.ACCESSORMinecraftClient;
import com.zavk1n.bqol.utils.chat.Chat;
import com.zavk1n.bqol.utils.liteapi.LiteApiManager;

import com.zavk1n.bqol.utils.serverchecker.ServerChecker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.client.gui.hud.ClientBossBar;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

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
        NONE, LMB, RMB, EAT, DRINK, JUMP, FISH
    }

    private Mode mode = Mode.NONE;

    private double delay = 50.0;

    private long delayNanos;
    private long nextAction;

    private boolean syntheticAttack;
    private boolean syntheticUse;
    private boolean syntheticJump;

    private boolean fishCastPending;
    private boolean fishReeling;
    private long fishNextAction;

    private boolean pvpWarningShown;
    private boolean pvpBlocked;

    public int MESSAGE_COLOR = 0xC7C2FF;

    private MinecraftClient mc() {
        if (client == null) {
            client = MinecraftClient.getInstance();
        }

        return client;
    }

    public static void initialize() {
        if (instance == null) {
            instance = new BetterClicker();
            instance.refreshBlockedStatusInternal();
            BQoL.LOGGER.info("Better Clicker initialized");
        }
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

    public void executeCommand(String[] args) {
        MinecraftClient mc = mc();

        if (args.length == 1 && args[0].equalsIgnoreCase("stop")) {
            stop();
            Chat.info(mc, Text.literal("Кликер остановлен.").styled(style -> style.withColor(MESSAGE_COLOR)));
            return;
        }

        if (!isEnabledInternal()) {
            Chat.info(mc, Text.literal("Better Clicker выключен.").styled(style -> style.withColor(MESSAGE_COLOR)));
            return;
        }

        if (args.length < 1 || args.length > 2) {
            Chat.info(mc, Text.literal("Использование: .clicker <LMB/RMB/BOTH/eat/drink/jump/fish/stop> [задержка]").styled(style -> style.withColor(MESSAGE_COLOR)));
            return;
        }

        Mode selected;

        try {
            selected = Mode.valueOf(args[0].toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            Chat.info(mc, Text.literal("Неизвестный режим: " + args[0]).styled(style -> style.withColor(MESSAGE_COLOR)));
            return;
        }

        if (selected == Mode.NONE) {
            stop();
            return;
        }

        if (selected == Mode.EAT || selected == Mode.DRINK) {
            if (args.length != 1) {
                Chat.info(mc, Text.literal("Использование: .clicker eat/drink").styled(style -> style.withColor(MESSAGE_COLOR)));
                return;
            }

            stop();

            mode = selected;

            Chat.info(mc, Text.literal("Запущен " + selected.name()).styled(style -> style.withColor(MESSAGE_COLOR)));
            return;
        }

        if (selected == Mode.FISH) {
            if (args.length != 1) {
                Chat.info(mc, Text.literal("Использование: .clicker fish").styled(style -> style.withColor(MESSAGE_COLOR)));
                return;
            }

            stop();

            mode = selected;

            fishCastPending = false;
            fishReeling = false;
            fishNextAction = 0;

            Chat.info(mc, Text.literal("Запущен FISH").styled(style -> style.withColor(MESSAGE_COLOR)));
            return;
        }

        if (args.length != 2) {
            Chat.info(mc, Text.literal("Для режима " + selected.name() + " необходимо указать задержку.").styled(style -> style.withColor(MESSAGE_COLOR)));
            return;
        }

        double selectedDelay;

        try {
            selectedDelay = Double.parseDouble(args[1].replace(',', '.'));
        } catch (NumberFormatException e) {
            Chat.info(mc, Text.literal("Задержка должна быть числом.").styled(style -> style.withColor(MESSAGE_COLOR)));
            return;
        }

        if (!Double.isFinite(selectedDelay)
            || selectedDelay < 0.1
            || selectedDelay > 1000000) {
            Chat.info(mc, Text.literal("Задержка должна быть от 0.1 до 1000000 ms.").styled(style -> style.withColor(MESSAGE_COLOR)));
            return;
        }

        stop();

        mode = selected;
        delay = selectedDelay;

        delayNanos = Math.round(delay * 1_000_000.0);
        nextAction = System.nanoTime();

        Chat.info(mc, Text.literal("Запущен " + selected.name() + " | Задержка: " + delay + " ms").styled(style -> style.withColor(MESSAGE_COLOR)));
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

    public void onTick(MinecraftClient client) {
        syntheticAttack = false;
        syntheticUse = false;
        syntheticJump = false;

        if (mode == Mode.NONE) {
            return;
        }

        if (!isEnabledInternal() || client.getNetworkHandler() == null) {
            stop();
            return;
        }

        if (isBlockedByPvp()) {
            syntheticAttack = false;
            syntheticUse = false;
            syntheticJump = false;
            return;
        }

        if (client.player == null
            || client.world == null
            || client.currentScreen != null) {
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

            case FISH -> tickFishing(client);

            case LMB -> {
                if (now >= nextAction) {
                    ((ACCESSORMinecraftClient) (Object) client).bqol$doAttack();
                    nextAction = now + delayNanos;
                }
            }

            case RMB -> {
                if (now >= nextAction) {
                    syntheticUse = true;
                    nextAction = now + delayNanos;
                }
            }

            default -> stop();
        }
    }

    private void tickFishing(MinecraftClient client) {
        ItemStack rod = client.player.getMainHandStack();

        if (!rod.isOf(Items.FISHING_ROD)) {
            return;
        }

        long now = System.nanoTime();

        if (now < fishNextAction) {
            return;
        }

        FishingBobberEntity bobber = client.player.fishHook;

        if (bobber == null) {
            syntheticUse = true;
            fishCastPending = true;
            fishReeling = false;
            fishNextAction = now + 500_000_000L;
            return;
        }

        fishCastPending = false;

        boolean caught = ((ACCESSORClickerFishing) (Object) bobber).bqol$isCaughtFish();

        if (caught && !fishReeling) {
            syntheticUse = true;
            fishReeling = true;
            fishNextAction = now + 500_000_000L;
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

    private static boolean isPvpbarActive(MinecraftClient mc) {
        if (mc == null || mc.inGameHud == null) {
            return false;
        }

        BossBarHud overlay = mc.inGameHud.getBossBarHud();

        for (ClientBossBar event : ((ACCESSORBossHealthOverlay) overlay)
            .bqol$getEvents()
            .values()) {

            String name = event.getName()
                .getString()
                .toLowerCase(Locale.ROOT);

            if (name.contains("pvp") || name.contains("пвп")) {
                return true;
            }
        }

        return false;
    }

    private void warnAboutPvp() {
        Text message = Text.literal("PvP ⚔").styled(style -> style.withColor(MESSAGE_COLOR).withBold(true))
            .append(Text.literal(" — Использовать автокликер нельзя!").styled(style -> style.withColor(MESSAGE_COLOR).withBold(true)));

        Chat.info(mc(), message);
    }

    private boolean isBlockedByPvp() {
        if (!ServerChecker.isHolyWorld()) {
            pvpWarningShown = false;
            pvpBlocked = false;
            return false;
        }

        boolean active = isPvpbarActive(mc());

        if (active) {
            pvpBlocked = true;

            if (!pvpWarningShown) {
                warnAboutPvp();
                pvpWarningShown = true;
            }

            return true;
        }

        pvpBlocked = false;
        pvpWarningShown = false;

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

        fishCastPending = false;
        fishReeling = false;
        fishNextAction = 0;
    }
}