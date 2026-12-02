package com.zavk1n.bqol.features.chat.modes;

import com.zavk1n.bqol.features.chat.BetterChat;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.util.Objects;

public class StackMessages {
    private StackMessages () {}

    private static final long STACK_INTERVAL_NANOS = 4_000_000_000L;
    private static final int STACK_COLOR = 0x8C8C8C;

    private static int stackCount = 0;
    private static long lastStackTime = 0L;

    private static Text lastStackMessage = null;
    private static boolean stackUpdating = false;

    public static boolean isStackUpdating() {
        return stackUpdating;
    }

    public static boolean processStackMessage(ChatHud hud, Text message, MessageSignatureData signature, MessageIndicator indicator) {
        if (stackUpdating || message == null) {
            return false;
        }

        if (!BetterChat.isBetterChatStackMessagesEnabled()) {
            resetStackMessages();
            return false;
        }

        long now = System.nanoTime();

        Text cleanMessage = Timestaps.removeTimestamp(message);

        boolean sameMessage = lastStackMessage != null && Objects.equals(lastStackMessage, cleanMessage);
        boolean withinInterval = now - lastStackTime < STACK_INTERVAL_NANOS;

        if (!sameMessage || !withinInterval) {
            lastStackMessage = cleanMessage.copy();
            lastStackTime = now;
            stackCount = 1;
            return false;
        }

        lastStackTime = now;
        stackCount++;

        MutableText stacked = lastStackMessage.copy();

        stacked.append(Text.literal(" (x" + stackCount + ")")
            .styled(style -> style.withColor(STACK_COLOR))
        );

        stackUpdating = true;

        try {
            if (!removeLastStackMessage(hud)) {
                resetStackMessages();
                return false;
            }

            hud.addMessage(stacked, signature, indicator);

            return true;
        } finally {
            stackUpdating = false;
        }
    }

    public static void resetStackMessages() {
        lastStackMessage = null;
        lastStackTime = 0L;
        stackCount = 0;
    }

    private static boolean removeLastStackMessage(ChatHud hud) {
        return ((BetterChat.ChatStackAccess) hud).bqol$removeLastStackMessage();
    }
}
