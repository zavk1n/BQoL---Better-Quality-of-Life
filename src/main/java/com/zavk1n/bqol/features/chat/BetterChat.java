package com.zavk1n.bqol.features.chat;

import com.zavk1n.bqol.BQoL;
import com.zavk1n.bqol.features.chat.modes.CopyMessage;
import com.zavk1n.bqol.mixin.ACCESSORChatHud;
import com.zavk1n.bqol.config.MainConfig;
import com.zavk1n.bqol.utils.liteapi.LiteApiManager;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BetterChat {
    private BetterChat() {}

    private static BetterChat instance;
    private final MainConfig config = MainConfig.getInstance();

    private final BlockedFeatures blocked = new BlockedFeatures();
    private static class BlockedFeatures {
        boolean main;
        boolean stackMessages;
        boolean animation;
        boolean moreHistory;
        boolean heads;
        boolean ping;
        boolean transliteration;
        boolean copyingMessages;
        boolean timestamps;
        boolean antiDirect;
        boolean killMessage;
    }

    private static int anchorLine = -1;
    private static int anchorChar = -1;

    private static int endLine = -1;
    private static int endChar = -1;

    private static boolean selecting = false;
    private static boolean active = false;

    private record Position(int line, int character) {}

    private record Glyph(int codePoint, Style style, int width) {}

    private static List<Glyph> getGlyphs(OrderedText text, TextRenderer renderer) {
        List<Glyph> glyphs = new ArrayList<>();

        text.accept((index, style, codePoint) -> {
            String character = new String(Character.toChars(codePoint));

            glyphs.add(new Glyph(
                codePoint,
                style,
                renderer.getWidth(character)
            ));

            return true;
        });

        return glyphs;
    }

    public static void initialize() {
        if (instance == null) {
            instance = new BetterChat();
            if (CopyMessage.copyMessagesModifier == null) {
                CopyMessage.copyMessagesModifier = KeyBindingHelper.registerKeyBinding(new KeyBinding("Копирование сообщения", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, KeyBinding.Category.MISC));
            }
            instance.refreshBlockedStatusInternal();
            BQoL.LOGGER.info("Better Chat initialized");
        }
    }

    public static BetterChat getInstance() {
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

    public static boolean isBetterChatStackMessagesEnabled() {
        return instance != null && instance.isBetterChatStackMessagesEnabledInternal();
    }

    public static void setBetterChatStackMessagesEnabled(boolean enabled) {
        if (instance != null) instance.setBetterChatStackMessagesEnabledInternal(enabled);
    }

    public static boolean isBetterChatAnimationEnabled() {
        return instance != null && instance.isBetterChatAnimationEnabledInternal();
    }

    public static void setBetterChatAnimationEnabled(boolean enabled) {
        if (instance != null) instance.setBetterChatAnimationEnabledInternal(enabled);
    }

    public static boolean isBetterChatMoreHistoryEnabled() {
        return instance != null && instance.isBetterChatMoreHistoryEnabledInternal();
    }

    public static void setBetterChatMoreHistoryEnabled(boolean enabled) {
        if (instance != null) instance.setBetterChatMoreHistoryEnabledInternal(enabled);
    }

    public static boolean isBetterChatHeadsEnabled() {
        return instance != null && instance.isBetterChatHeadsEnabledInternal();
    }

    public static void setBetterChatHeadsEnabled(boolean enabled) {
        if (instance != null) instance.setBetterChatHeadsEnabledInternal(enabled);
    }

    public static boolean isBetterChatPingEnabled() {
        return instance != null && instance.isBetterChatPingEnabledInternal();
    }

    public static void setBetterChatPingEnabled(boolean enabled) {
        if (instance != null) instance.setBetterChatPingEnabledInternal(enabled);
    }

    public static boolean isBetterChatTransliterationEnabled() {
        return instance != null && instance.isBetterChatTransliterationEnabledInternal();
    }

    public static void setBetterChatTransliterationEnabled(boolean enabled) {
        if (instance != null) instance.setBetterChatTransliterationEnabledInternal(enabled);
    }

    public static boolean isBetterChatCopyingMessagesEnabled() {
        return instance != null && instance.isBetterChatCopyingMessagesEnabledInternal();
    }

    public static void setBetterChatCopyingMessagesEnabled(boolean enabled) {
        if (instance != null) instance.setBetterChatCopyingMessagesEnabledInternal(enabled);
    }

    public static boolean isBetterChatTimestampsEnabled() {
        return instance != null && instance.isBetterChatTimestampsEnabledInternal();
    }

    public static void setBetterChatTimestampsEnabled(boolean enabled) {
        if (instance != null) instance.setBetterChatTimestampsEnabledInternal(enabled);
    }

    public static boolean isBetterChatAntiDirectEnabled() {
        return instance != null && instance.isBetterChatAntiDirectEnabledInternal();
    }

    public static void setBetterChatAntiDirectEnabled(boolean enabled) {
        if (instance != null) instance.setBetterChatAntiDirectEnabledInternal(enabled);
    }

    public static boolean isBetterChatKillMessageEnabled() {
        return instance != null && instance.isBetterChatKillMessageEnabledInternal();
    }

    public static void setBetterChatKillMessageEnabled(boolean enabled) {
        if (instance != null) instance.setBetterChatKillMessageEnabledInternal(enabled);
    }

    private void refreshBlockedStatusInternal() {
        blocked.main = LiteApiManager.isFeatureBlocked("better_chat");
        blocked.stackMessages = LiteApiManager.isFeatureBlocked("better_chat_stack_messages");
        blocked.animation = LiteApiManager.isFeatureBlocked("better_chat_animation");
        blocked.moreHistory = LiteApiManager.isFeatureBlocked("better_chat_more_history");
        blocked.heads = LiteApiManager.isFeatureBlocked("better_chat_heads");
        blocked.ping = LiteApiManager.isFeatureBlocked("better_chat_ping");
        blocked.transliteration = LiteApiManager.isFeatureBlocked("better_chat_transliteration");
        blocked.copyingMessages = LiteApiManager.isFeatureBlocked("better_chat_copying_messages");
        blocked.timestamps = LiteApiManager.isFeatureBlocked("better_chat_timestamps");
        blocked.antiDirect = LiteApiManager.isFeatureBlocked("better_chat_anti_direct");
        blocked.killMessage = LiteApiManager.isFeatureBlocked("better_chat_kill_message");
    }

    private boolean isEnabledInternal() {
        return config.isBetterChatEnabled() && !blocked.main;
    }

    private void setEnabledInternal(boolean enabled) {
        config.setBetterChatEnabled(enabled);

        refreshBlockedStatusInternal();
    }

    private boolean isBetterChatStackMessagesEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterChatStackMessages()
            && !blocked.stackMessages;
    }

    private void setBetterChatStackMessagesEnabledInternal(boolean enabled) {
        config.setBetterChatStackMessages(enabled);
    }

    private boolean isBetterChatAnimationEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterChatAnimation()
            && !blocked.animation;
    }

    private void setBetterChatAnimationEnabledInternal(boolean enabled) {
        config.setBetterChatAnimation(enabled);
    }

    private boolean isBetterChatMoreHistoryEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterChatMoreHistory()
            && !blocked.moreHistory;
    }

    private void setBetterChatMoreHistoryEnabledInternal(boolean enabled) {
        config.setBetterChatMoreHistory(enabled);
    }

    private boolean isBetterChatHeadsEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterChatHeads()
            && !blocked.heads;
    }

    private void setBetterChatHeadsEnabledInternal(boolean enabled) {
        config.setBetterChatHeads(enabled);
    }

    private boolean isBetterChatPingEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterChatPing()
            && !blocked.ping;
    }

    private void setBetterChatPingEnabledInternal(boolean enabled) {
        config.setBetterChatPing(enabled);
    }

    private boolean isBetterChatTransliterationEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterChatTransliteration()
            && !blocked.transliteration;
    }

    private void setBetterChatTransliterationEnabledInternal(boolean enabled) {
        config.setBetterChatTransliteration(enabled);
    }

    private boolean isBetterChatCopyingMessagesEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterChatCopyingMessages()
            && !blocked.copyingMessages;
    }

    private void setBetterChatCopyingMessagesEnabledInternal(boolean enabled) {
        config.setBetterChatCopyingMessages(enabled);
    }

    private boolean isBetterChatTimestampsEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterChatTimestamps()
            && !blocked.timestamps;
    }

    private void setBetterChatTimestampsEnabledInternal(boolean enabled) {
        config.setBetterChatTimestamps(enabled);
    }

    private boolean isBetterChatAntiDirectEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterChatAntiDirect()
            && !blocked.antiDirect;
    }

    private void setBetterChatAntiDirectEnabledInternal(boolean enabled) {
        config.setBetterChatAntiDirect(enabled);
    }

    private boolean isBetterChatKillMessageEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterChatKillMessage()
            && !blocked.killMessage;
    }

    private void setBetterChatKillMessageEnabledInternal(boolean enabled) {
        config.setBetterChatKillMessage(enabled);
    }

    public interface ChatStackAccess {
        boolean bqol$removeLastStackMessage();
    }

    private static Position getPosition(ChatHud hud, double mouseX, double mouseY) {
        MinecraftClient client = MinecraftClient.getInstance();
        ACCESSORChatHud accessor = (ACCESSORChatHud) hud;
        List<ChatHudLine.Visible> lines = accessor.bqol$getVisibleMessages();

        double scale = client.options.getChatScale().getValue();

        if (scale <= 0 || lines.isEmpty()) {
            return null;
        }

        int lineHeight = (int) (9.0 * (client.options.getChatLineSpacing().getValue() + 1.0));
        int offset = (int) Math.round(8.0 * (client.options.getChatLineSpacing().getValue() + 1.0) - 4.0 * client.options.getChatLineSpacing().getValue());
        int bottom = (int) Math.floor((client.getWindow().getScaledHeight() - 40) / scale);
        int visibleCount = Math.min(lines.size() - accessor.bqol$getScrolledLines(), hud.getVisibleLineCount());
        int row = (int) Math.floor((bottom - offset - mouseY / scale + lineHeight / 2.0) / lineHeight);

        if (row < 0 || row >= visibleCount) {
            return null;
        }

        int lineIndex = row + accessor.bqol$getScrolledLines();

        if (lineIndex < 0 || lineIndex >= lines.size()) {
            return null;
        }

        ChatHudLine.Visible line = lines.get(lineIndex);

        List<Glyph> glyphs = getGlyphs(line.content(), client.textRenderer);

        double targetX = mouseX / scale - 4.0;

        int currentX = 0;
        int character = 0;

        for (Glyph glyph : glyphs) {
            if (targetX < currentX + glyph.width() / 2.0) {
                break;
            }

            currentX += glyph.width();
            character++;
        }

        return new Position(lineIndex, character);
    }

    public static boolean start(ChatHud hud, double mouseX, double mouseY) {
        Position position = getPosition(hud, mouseX, mouseY);

        if (position == null) {
            return false;
        }

        anchorLine = position.line();
        anchorChar = position.character();

        endLine = anchorLine;
        endChar = anchorChar;

        selecting = true;
        active = true;

        return true;
    }

    public static void drag(ChatHud hud, double mouseX, double mouseY) {
        if (!selecting) {
            return;
        }

        Position position = getPosition(hud, mouseX, mouseY);

        if (position == null) {
            return;
        }

        endLine = position.line();
        endChar = position.character();
    }

    public static void stop() {
        selecting = false;
    }

    public static boolean hasSelection() {
        return active && (anchorLine != endLine || anchorChar != endChar);
    }

    private static Position getStart() {
        if (anchorLine < endLine || (anchorLine == endLine && anchorChar <= endChar)) {
            return new Position(anchorLine, anchorChar);
        }

        return new Position(endLine, endChar);
    }

    private static Position getEnd() {
        if (anchorLine < endLine || (anchorLine == endLine && anchorChar <= endChar)) {
            return new Position(endLine, endChar);
        }

        return new Position(anchorLine, anchorChar);
    }

    public static String getSelectedText(ChatHud hud) {
        if (!hasSelection()) {
            return "";
        }

        List<ChatHudLine.Visible> lines = ((ACCESSORChatHud) hud).bqol$getVisibleMessages();

        Position start = getStart();
        Position end = getEnd();

        StringBuilder result = new StringBuilder();

        for (int i = start.line(); i <= end.line(); i++) {
            if (i < 0 || i >= lines.size()) {
                continue;
            }

            List<Glyph> glyphs = getGlyphs(
                lines.get(i).content(),
                MinecraftClient.getInstance().textRenderer
            );

            int from = i == start.line() ? start.character() : 0;
            int to = i == end.line() ? end.character() : glyphs.size();

            from = Math.max(0, Math.min(from, glyphs.size()));
            to = Math.max(from, Math.min(to, glyphs.size()));

            for (int j = from; j < to; j++) {
                result.appendCodePoint(glyphs.get(j).codePoint());
            }

            if (i < end.line()) {
                result.append('\n');
            }
        }

        return result.toString();
    }

    public static void copy(ChatHud hud) {
        String text = getSelectedText(hud);

        if (!text.isEmpty()) {
            MinecraftClient.getInstance().keyboard.setClipboard(text);
        }
    }

    public static void selectAll(ChatHud hud) {
        List<ChatHudLine.Visible> lines = ((ACCESSORChatHud) hud).bqol$getVisibleMessages();

        if (lines.isEmpty()) {
            return;
        }

        int first = Math.min(((ACCESSORChatHud) hud).bqol$getScrolledLines() + hud.getVisibleLineCount() - 1, lines.size() - 1);
        int last = ((ACCESSORChatHud) hud).bqol$getScrolledLines();

        if (first < last) {
            first = last;
        }

        anchorLine = first;
        anchorChar = getGlyphs(lines.get(first).content(), MinecraftClient.getInstance().textRenderer).size();

        endLine = last;
        endChar = 0;

        active = true;
        selecting = false;
    }


    public static void render(DrawContext context, ChatHud hud) {
        if (!hasSelection()) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        List<ChatHudLine.Visible> lines = ((ACCESSORChatHud) hud).bqol$getVisibleMessages();

        double scale = client.options.getChatScale().getValue();
        double lineSpacing = client.options.getChatLineSpacing().getValue();

        if (scale <= 0 || lines.isEmpty()) {
            return;
        }

        int lineHeight = (int) (9.0 * (lineSpacing + 1.0));
        int offset = (int) Math.round(8.0 * (lineSpacing + 1.0) - 4.0 * lineSpacing);

        int bottom = (int) Math.floor((client.getWindow().getScaledHeight() - 40) / scale);
        int scroll = ((ACCESSORChatHud) hud).bqol$getScrolledLines();
        int visibleCount = Math.min(lines.size() - scroll, hud.getVisibleLineCount());

        Position start = getStart();
        Position end = getEnd();

        for (int row = 0; row < visibleCount; row++) {
            int lineIndex = row + scroll;

            if (lineIndex < start.line() || lineIndex > end.line()) {
                continue;
            }

            List<Glyph> glyphs = getGlyphs(lines.get(lineIndex).content(), client.textRenderer);

            int from = lineIndex == start.line() ? start.character() : 0;
            int to = lineIndex == end.line() ? end.character() : glyphs.size();

            from = Math.max(0, Math.min(from, glyphs.size()));
            to = Math.max(from, Math.min(to, glyphs.size()));

            int x = 0;

            for (int i = 0; i < from; i++) {
                x += glyphs.get(i).width();
            }

            int width = 0;

            for (int i = from; i < to; i++) {
                width += glyphs.get(i).width();
            }

            if (width <= 0) {
                continue;
            }

            int lineY = bottom - row * lineHeight - offset;

            int top = lineY + 5;
            int bottomY = lineY + 8;

            context.fill(
                (int) Math.floor((4 + x) * scale), (int) Math.floor(top * scale),
                (int) Math.ceil((4 + x + width) * scale), (int) Math.ceil(bottomY * scale), 0x8094FF
            );
        }
    }

    public static void clear() {
        anchorLine = -1;
        anchorChar = -1;
        endLine = -1;
        endChar = -1;

        selecting = false;
        active = false;
    }
}