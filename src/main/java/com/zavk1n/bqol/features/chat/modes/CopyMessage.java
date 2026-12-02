package com.zavk1n.bqol.features.chat.modes;

import com.zavk1n.bqol.features.chat.BetterChat;
import com.zavk1n.bqol.mixin.ACCESSORChatHud;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.sound.SoundEvents;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class CopyMessage {
    private CopyMessage () {}

    public static KeyBinding copyMessagesModifier;

    public static boolean isCopyMessagesModifierPressed() {
        if (copyMessagesModifier == null) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.getWindow() == null) {
            return false;
        }

        int keyCode = KeyBindingHelper.getBoundKeyOf(copyMessagesModifier).getCode();

        return keyCode >= 0 && GLFW.glfwGetKey(client.getWindow().getHandle(), keyCode) == GLFW.GLFW_PRESS;
    }

    public static boolean tryCopyMessage(ChatHud chatHud, double mouseX, double mouseY) {
        if (chatHud == null
            || !BetterChat.isBetterChatCopyingMessagesEnabled()
            || !CopyMessage.isCopyMessagesModifierPressed()) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.getWindow() == null) {
            return false;
        }

        ACCESSORChatHud accessor = (ACCESSORChatHud) chatHud;

        List<ChatHudLine.Visible> visibleMessages = accessor.bqol$getVisibleMessages();
        List<ChatHudLine> messages = accessor.bqol$getMessages();

        if (visibleMessages.isEmpty() || messages.isEmpty()) {
            return false;
        }

        double scale = client.options.getChatScale().getValue();

        if (scale <= 0.0) {
            return false;
        }

        double x = mouseX / scale - 4.0;
        double y = (client.getWindow().getScaledHeight() - mouseY - 40.0) / (scale * 9.0 * (client.options.getChatLineSpacing().getValue() + 1.0));
        double width = ChatHud.getWidth(client.options.getChatWidth().getValue());

        if (x < -4.0 || x > width / scale) {
            return false;
        }

        int line = (int) y;
        int totalLines = Math.min(chatHud.getVisibleLineCount(), visibleMessages.size());

        if (line < 1 || line > totalLines) {
            return false;
        }

        int visibleMessageIndex = (int) Math.floor(y + accessor.bqol$getScrolledLines());

        if (visibleMessageIndex < 0 || visibleMessageIndex >= visibleMessages.size()) {
            return false;
        }

        int[] mapping = new int[visibleMessages.size()];

        int currentMessage = -1;

        for (int i = 0; i < visibleMessages.size(); i++) {
            if (visibleMessages.get(i).endOfEntry()) {
                currentMessage++;
            }

            mapping[i] = currentMessage;
        }

        int messageIndex = mapping[visibleMessageIndex];

        if (messageIndex < 0 || messageIndex >= messages.size()) {
            return false;
        }

        ChatHudLine message = messages.get(messageIndex);

        if (message == null || message.content() == null) {
            return false;
        }

        String text = message.content().getString();

        if (text.isEmpty()) {
            return false;
        }

        client.keyboard.setClipboard(text);
        client.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 1.0F);

        return true;
    }
}
