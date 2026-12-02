package com.zavk1n.bqol.features.rct.fillcube;

import com.zavk1n.bqol.features.rct.BetterRCT;
import com.zavk1n.bqol.utils.chat.Chat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

import java.util.Locale;
import java.util.OptionalInt;

@Environment(EnvType.CLIENT)
public class FillCubeProcess {
    private static FillCubeProcess instance;

    public FillCubeProcess() {
        instance = this;
    }

    public static FillCubeProcess getInstance() {
        return instance;
    }

    private static final String HUB_COMMAND = "hub";

    private static final int HUB_TIMEOUT_TICKS = 60;
    private static final int SUCCESS_DELAY_TICKS = 40;
    private static final int COMPASS_CLICK_INTERVAL_TICKS = 10;
    private static final int INVENTORY_SIZE = 9;

    private int compassClickTicks;
    private int compassSlot = -1;

    public int operationTimeoutTicks = 1000;
    public String lastNumber;

    private int stateTicks;
    private int operationTicks;
    private int finishDelayTicks;

    private String targetNumber;
    private String targetServerName;
    private String targetServerNumber;

    private int lastClickedSyncId = -1;
    private int lastClickedSlot = -1;

    private State state = State.IDLE;

    private enum State {
        IDLE,
        TRAVELLING_TO_HUB,
        WAITING_MENU,
        WAITING_SERVER_LIST,
        WAITING_FINISH
    }

    public boolean isBusy() {
        return state != State.IDLE;
    }

    public void start(String number) {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null || mc.getNetworkHandler() == null || isBusy()) {
            return;
        }

        final int value;

        try {
            value = Integer.parseInt(number);
        } catch (NumberFormatException e) {
            Chat.send(mc, Chat.invalidNumber());
            return;
        }

        String serverName = getServerName(value);

        if (serverName == null) {
            Chat.send(mc, Chat.invalidNumber());
            return;
        }

        targetNumber = Integer.toString(value);
        targetServerName = serverName;

        operationTicks = 0;
        finishDelayTicks = 0;
        lastClickedSyncId = -1;
        lastClickedSlot = -1;

        OptionalInt foundCompass = findHubСompass(mc);

        if (foundCompass.isPresent()) {
            compassSlot = foundCompass.getAsInt();
            compassClickTicks = COMPASS_CLICK_INTERVAL_TICKS;

            switchTo(State.WAITING_MENU);
            return;
        }

        switchTo(State.TRAVELLING_TO_HUB);
        sendCommand(mc, HUB_COMMAND);
    }

    public void tick(MinecraftClient mc) {
        if (state == State.IDLE) {
            return;
        }

        if (mc.player == null || mc.getNetworkHandler() == null) {
            reset();
            return;
        }

        if (++operationTicks > operationTimeoutTicks) {
            fail(mc, "Истек таймаут операции.");
            return;
        }

        stateTicks++;

        switch (state) {
            case TRAVELLING_TO_HUB -> waitForHub(mc);
            case WAITING_MENU -> waitForMenu(mc);
            case WAITING_SERVER_LIST -> waitForServerList(mc);
            case WAITING_FINISH -> waitForFinish(mc);
            case IDLE -> {
            }
        }
    }

    private void waitForHub(MinecraftClient mc) {
        OptionalInt slot = findHubСompass(mc);

        if (slot.isPresent()) {
            compassSlot = slot.getAsInt();
            compassClickTicks = COMPASS_CLICK_INTERVAL_TICKS;

            switchTo(State.WAITING_MENU);
            return;
        }

        if (stateTicks >= HUB_TIMEOUT_TICKS) {
            fail(mc, "Произошел сбой: после /hub компас не появился.");
        }
    }

    private static OptionalInt findHubСompass(MinecraftClient mc) {
        ClientPlayerEntity player = mc.player;

        if (player == null) {
            return OptionalInt.empty();
        }

        ItemStack stack = player.getInventory().getStack(0);

        if (isServerCompass(stack)) {
            return OptionalInt.of(0);
        }

        return OptionalInt.empty();
    }

    private static boolean isServerCompass(ItemStack stack) {
        return !stack.isEmpty() && stack.isOf(Items.COMPASS);
    }

    private static boolean openCompass(MinecraftClient mc, int inventorySlot) {
        ClientPlayerEntity player = mc.player;

        if (player == null || mc.interactionManager == null) {
            return false;
        }

        int hotbarSlot;

        if (inventorySlot < INVENTORY_SIZE) {
            hotbarSlot = inventorySlot;
        } else {
            hotbarSlot = player.getInventory().getSelectedSlot();

            mc.interactionManager.clickSlot(
                player.playerScreenHandler.syncId,
                inventorySlot,
                hotbarSlot,
                SlotActionType.SWAP,
                player
            );
        }

        player.getInventory().setSelectedSlot(hotbarSlot);
        mc.interactionManager.interactItem(player, Hand.MAIN_HAND);
        player.swingHand(Hand.MAIN_HAND);

        return true;
    }

    private void waitForMenu(MinecraftClient mc) {
        HandledScreen<?> screen = getOpenMenu(mc);

        if (screen == null) {
            if (++compassClickTicks >= COMPASS_CLICK_INTERVAL_TICKS) {
                compassClickTicks = 0;

                OptionalInt foundCompass = findHubСompass(mc);

                if (foundCompass.isPresent()) {
                    compassSlot = foundCompass.getAsInt();

                    openCompass(mc, compassSlot);
                }
            }

            return;
        }

        compassSlot = -1;
        compassClickTicks = 0;

        ScreenHandler menu = screen.getScreenHandler();
        OptionalInt slot = findServerItem(mc, menu);

        if (slot.isEmpty()) {
            return;
        }

        if (clickSlot(mc, menu, slot.getAsInt())) {
            switchTo(State.WAITING_SERVER_LIST);
        }
    }

    private static String getAnarchyNumber(String name) {
        if (name == null) {
            return null;
        }

        String normalized = normalize(name);

        if (!normalized.startsWith("анархия")) {
            return null;
        }

        String number = normalized.substring("анархия".length())
            .replaceFirst("^\\D+", "");

        if (number.isEmpty() || !number.matches("\\d+")) {
            return null;
        }

        return number;
    }

    private void waitForServerList(MinecraftClient mc) {
        HandledScreen<?> screen = getOpenMenu(mc);

        if (screen == null) {
            return;
        }

        ScreenHandler menu = screen.getScreenHandler();
        OptionalInt slot = findAnarchyServer(mc, menu);

        if (slot.isEmpty()) {
            return;
        }

        ItemStack stack = menu.getSlot(slot.getAsInt()).getStack();

        targetServerNumber = getAnarchyNumber(stack.getName().getString());

        if (targetServerNumber == null) {
            return;
        }

        if (clickSlot(mc, menu, slot.getAsInt())) {
            switchTo(State.WAITING_FINISH);
        }
    }

    private OptionalInt findServerItem(MinecraftClient mc, ScreenHandler menu) {
        if (menu == null || targetServerName == null) {
            return OptionalInt.empty();
        }

        String expected = normalize(targetServerName);

        for (Slot slot : menu.slots) {
            ItemStack stack = slot.getStack();

            if (stack.isEmpty()) {
                continue;
            }

            String name = normalize(stack.getName().getString());
            String tooltip = getTooltipText(mc, stack);

            if (containsServerName(name, expected)
                || containsServerName(tooltip, expected)) {
                return OptionalInt.of(slot.id);
            }
        }

        return OptionalInt.empty();
    }

    private OptionalInt findAnarchyServer(MinecraftClient mc, ScreenHandler menu) {
        if (menu == null || targetNumber == null) {
            return OptionalInt.empty();
        }

        String expectedType = switch (targetNumber) {
            case "1" -> "соло";
            case "2" -> "дуо";
            case "3" -> "трио";
            case "4" -> "клан";
            default -> null;
        };

        if (expectedType == null) {
            return OptionalInt.empty();
        }

        for (Slot slot : menu.slots) {
            ItemStack stack = slot.getStack();

            if (stack.isEmpty()) {
                continue;
            }

            String name = normalize(stack.getName().getString());

            if (!name.contains("анархия")) {
                continue;
            }

            String tooltip = getTooltipText(mc, stack);

            if (tooltip.contains("тип:" + expectedType)) {
                return OptionalInt.of(slot.id);
            }
        }

        return OptionalInt.empty();
    }

    private static String getTooltipText(MinecraftClient mc, ItemStack stack) {
        if (stack.isEmpty() || mc.player == null) {
            return "";
        }

        StringBuilder result = new StringBuilder();

        for (Text line : stack.getTooltip(net.minecraft.item.Item.TooltipContext.DEFAULT, mc.player, net.minecraft.item.tooltip.TooltipType.BASIC)) {
            result.append(normalize(line.getString())).append(" ");
        }

        return result.toString();
    }

    private void waitForFinish(MinecraftClient mc) {
        BetterRCT betterRCT = BetterRCT.getInstance();

        if (betterRCT == null
            || targetServerNumber == null
            || !betterRCT.isOnServer(targetServerNumber)) {
            finishDelayTicks = 0;
            return;
        }

        if (++finishDelayTicks < SUCCESS_DELAY_TICKS) {
            return;
        }

        lastNumber = targetNumber;

        Text message = Text.literal("Я успешно зашел на сервер - ")
            .styled(style -> style.withColor(betterRCT.MESSAGE_COLOR))
            .append(Text.literal(targetServerName)
                .styled(style -> style
                    .withColor(betterRCT.MESSAGE_COLOR)
                    .withBold(true)));

        closeMenu(mc);
        Chat.info(mc, message);
        reset();
    }

    private static boolean containsServerName(String text, String expected) {
        if (text == null || expected == null || expected.isEmpty()) {
            return false;
        }

        int index = text.indexOf(expected);

        while (index >= 0) {
            int end = index + expected.length();

            if (end >= text.length() || !Character.isDigit(text.charAt(end))) {
                return true;
            }

            index = text.indexOf(expected, index + 1);
        }

        return false;
    }

    private static String getServerName(int number) {
        return switch (number) {
            case 1 -> "Соло Анархия";
            case 2 -> "Дуо Анархия";
            case 3 -> "Трио Анархия";
            case 4 -> "Клановая Анархия";
            default -> null;
        };
    }

    private static String normalize(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }

        return BetterRCT.normalize(text)
            .replaceAll("\\s+", "")
            .toLowerCase(Locale.ROOT);
    }

    private static HandledScreen<?> getOpenMenu(MinecraftClient mc) {
        return mc.currentScreen instanceof HandledScreen<?> screen ? screen : null;
    }

    private boolean clickSlot(MinecraftClient mc, ScreenHandler menu, int slot) {
        if (mc.interactionManager == null || mc.player == null || menu == null) {
            return false;
        }

        if (lastClickedSyncId == menu.syncId && lastClickedSlot == slot) {
            return false;
        }

        mc.interactionManager.clickSlot(menu.syncId, slot, 0, SlotActionType.PICKUP, mc.player);

        lastClickedSyncId = menu.syncId;
        lastClickedSlot = slot;

        return true;
    }

    private static void closeMenu(MinecraftClient mc) {
        if (mc.player != null && getOpenMenu(mc) != null) {
            mc.player.closeHandledScreen();
            mc.setScreen(null);
        }
    }

    private static void sendCommand(MinecraftClient mc, String command) {
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendChatCommand(command);
        }
    }

    private void switchTo(State next) {
        state = next;
        stateTicks = 0;
    }

    public void handleIncomingMessageInternal(String message) {
        if (message != null
            && isBusy()
            && message.contains("Не удалось подключиться к серверу")) {
            stop();
        }
    }

    public static void handleIncomingMessage(String message) {
        if (instance != null) {
            instance.handleIncomingMessageInternal(message);
        }
    }

    public void stop() {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (!isBusy()) {
            return;
        }

        closeMenu(mc);

        BetterRCT betterRCT = BetterRCT.getInstance();
        int color = betterRCT != null ? betterRCT.MESSAGE_COLOR : 0xFFC7C2FF;

        Chat.info(mc, Text.literal("Скрипт RCT был остановлен.")
            .styled(style -> style
                .withColor(color)
                .withBold(true)));

        reset();
    }

    public void fail(MinecraftClient mc, String text) {
        closeMenu(mc);

        BetterRCT betterRCT = BetterRCT.getInstance();

        int color = betterRCT != null ? betterRCT.MESSAGE_COLOR : 0xFFC7C2FF;

        Chat.info(mc, Text.literal(text)
            .styled(style -> style
                .withColor(color)
                .withBold(true)));

        reset();
    }

    private void reset() {
        targetNumber = null;
        targetServerNumber = null;
        targetServerName = null;

        compassClickTicks = 0;
        compassSlot = -1;

        stateTicks = 0;
        operationTicks = 0;
        finishDelayTicks = 0;

        lastClickedSyncId = -1;
        lastClickedSlot = -1;

        state = State.IDLE;
    }
}