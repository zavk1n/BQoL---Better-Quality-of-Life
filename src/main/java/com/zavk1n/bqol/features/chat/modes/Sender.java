package com.zavk1n.bqol.features.chat.modes;

import com.zavk1n.bqol.features.chat.BetterChat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Sender {
    private Sender () {}

    private record StyleRun(int start, int end, Style style) {}

    private static final Pattern VALID_PREFIX_PATTERN = Pattern.compile("(?:\\s*(?:\\[[^\\]]*\\]|\\{[^}]*\\}):?)*\\s*");

    private static final int CHAT_PING_COLOR = 0xA099FF;
    private static final int MAX_PATTERN_CACHE_SIZE = 128;

    private static final Map<String, Pattern> SENDER_PATTERN_CACHE =
        new LinkedHashMap<>(MAX_PATTERN_CACHE_SIZE, 0.75F, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Pattern> eldest) {
                return size() > MAX_PATTERN_CACHE_SIZE;
            }
        };
    private static final int MAX_SENDER_CACHE_SIZE = 256;
    private static final Map<String, PlayerListEntry> SENDER_CACHE =
        new LinkedHashMap<>(MAX_SENDER_CACHE_SIZE, 0.75F, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, PlayerListEntry> eldest) {
                return size() > MAX_SENDER_CACHE_SIZE;
            }
        };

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

        PlayerListEntry sender = findSender(message.getString());

        if (sender == null || sender.getProfile().id().equals(client.player.getUuid())) {
            return message;
        }

        String plainText = message.getString();

        if (plainText.isEmpty() || !getSenderPattern(nickname).matcher(plainText).find()) {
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

        Matcher matcher = getSenderPattern(nickname).matcher(plain);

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

    public static PlayerListEntry findSender(String message) {
        if ((!BetterChat.isBetterChatHeadsEnabled() && !BetterChat.isBetterChatPingEnabled())
            || message == null
            || message.isEmpty()) {
            return null;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        ClientPlayNetworkHandler connection = client.getNetworkHandler();

        if (connection == null) {
            return null;
        }

        String clean = cleanChatMessage(message);

        Collection<PlayerListEntry> players = connection.getPlayerList();

        PlayerListEntry bestMatch = null;

        int bestPosition = Integer.MAX_VALUE;

        for (PlayerListEntry player : players) {
            if (player == null || player.getProfile() == null) {
                continue;
            }

            String nickname = player.getProfile().name();

            if (nickname == null || nickname.isEmpty()) {
                continue;
            }

            Matcher matcher = getSenderPattern(nickname).matcher(clean);

            while (matcher.find()) {
                if (!isValidChatSender(clean, matcher.start(), matcher.end())) {
                    continue;
                }

                if (matcher.start() < bestPosition) {
                    bestPosition = matcher.start();
                    bestMatch = player;
                }

                break;
            }

            if (bestPosition == 0) {
                break;
            }
        }

        return bestMatch;
    }

    private static String cleanChatMessage(String message) {
        if (message == null || message.isEmpty()) {
            return "";
        }

        StringBuilder result = new StringBuilder(message.length());

        for (int i = 0; i < message.length(); i++) {
            char c = message.charAt(i);

            if (c == '§' && i + 1 < message.length()) {
                i++;
                continue;
            }

            result.append(c);
        }

        return result.toString();
    }

    private static boolean isValidChatSender(String message, int start, int end) {
        if (start < 0 || end > message.length()) {
            return false;
        }

        int colon = message.indexOf(':', end);

        if (colon >= 0 && colon - end <= 40) {
            return true;
        }

        if (start > 0
            && message.charAt(start - 1) == '<'
            && end < message.length()
            && message.charAt(end) == '>') {
            return true;
        }

        if (!VALID_PREFIX_PATTERN.matcher(message)
            .region(0, start)
            .matches()) {
            return false;
        }

        return end < message.length() && Character.isWhitespace(message.charAt(end));
    }

    public static PlayerListEntry getCachedSender(String message) {
        PlayerListEntry sender = SENDER_CACHE.get(message);

        if (sender == null) {
            return null;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayNetworkHandler connection = client.getNetworkHandler();

        if (connection == null || !connection.getPlayerList().contains(sender)) {
            SENDER_CACHE.remove(message);
            return null;
        }

        return sender;
    }

    public static void cacheSender(String message, PlayerListEntry sender) {
        if (message != null && sender != null) {
            SENDER_CACHE.put(message, sender);
        }
    }

    static Pattern getSenderPattern(String nickname) {
        return SENDER_PATTERN_CACHE.computeIfAbsent(nickname, name -> Pattern.compile("(?<![A-Za-z0-9_])" + Pattern.quote(name) + "(?![A-Za-z0-9_])", Pattern.CASE_INSENSITIVE));
    }

    public static void clearSenderCache() {
        SENDER_CACHE.clear();
        SENDER_PATTERN_CACHE.clear();
    }
}
