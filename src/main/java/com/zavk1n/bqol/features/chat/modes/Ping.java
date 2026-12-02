package com.zavk1n.bqol.features.chat.modes;

import com.zavk1n.bqol.features.chat.BetterChat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;

public class Ping {
    private Ping () {}

    private record StyleRun(int start, int end, Style style) {}

    private static final int CHAT_PING_COLOR = 0xA099FF;

    public static Text processChatPing(Text message) {
        if (message == null || !BetterChat.isBetterChatPingEnabled()) {
            return message;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.getNetworkHandler() == null) {
            return message;
        }

        String nickname = client.player.getNameForScoreboard();

        if (nickname == null || nickname.isEmpty()) {
            return message;
        }

        PlayerListEntry sender = Sender.findSender(message.getString());

        if (sender == null || sender.getProfile().id().equals(client.player.getUuid())) {
            return message;
        }

        String plainText = message.getString();

        if (plainText.isEmpty() || !Sender.getSenderPattern(nickname).matcher(plainText).find()) {
            return message;
        }

        StringBuilder plain = new StringBuilder(plainText.length());
        List<StyleRun> styles = new ArrayList<>();

        message.visit((style, part) -> {
            int start = plain.length();

            plain.append(part);

            int end = plain.length();

            if (start < end) {
                if (!styles.isEmpty()) {
                    int lastIndex = styles.size() - 1;

                    StyleRun last = styles.get(lastIndex);

                    if (last.end() == start && last.style().equals(style)) {
                        styles.set(lastIndex, new StyleRun(last.start(), end, style));
                    } else {
                        styles.add(new StyleRun(start, end, style));
                    }
                } else {
                    styles.add(new StyleRun(start, end, style));
                }
            }

            return Optional.<Void>empty();
        }, Style.EMPTY);

        if (plain.isEmpty()) {
            return message;
        }

        Matcher matcher = Sender.getSenderPattern(nickname).matcher(plain);

        if (!matcher.find()) {
            return message;
        }

        MutableText result = Text.empty();

        int position = 0;

        do {
            appendStyledRange(result, plain, styles, position, matcher.start(), false);
            appendStyledRange(result, plain, styles, matcher.start(), matcher.end(), true);

            position = matcher.end();

        } while (matcher.find());

        appendStyledRange(result, plain, styles, position, plain.length(), false);

        return result;
    }

    private static void appendStyledRange(MutableText result, CharSequence source, List<StyleRun> styles, int start, int end, boolean highlighted) {
        if (start >= end) {
            return;
        }

        for (StyleRun run : styles) {
            if (run.end() <= start) {
                continue;
            }

            if (run.start() >= end) {
                break;
            }

            int from = Math.max(start, run.start());
            int to = Math.min(end, run.end());

            if (from >= to) {
                continue;
            }

            Style style = run.style();

            if (highlighted) {
                style = style
                    .withColor(CHAT_PING_COLOR)
                    .withBold(true);
            }

            result.append(Text.literal(source.subSequence(from, to).toString())
                .setStyle(style)
            );
        }
    }
}
