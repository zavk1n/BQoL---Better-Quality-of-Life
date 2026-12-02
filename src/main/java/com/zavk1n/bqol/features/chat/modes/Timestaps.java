package com.zavk1n.bqol.features.chat.modes;

import com.zavk1n.bqol.features.chat.BetterChat;
import net.minecraft.text.Text;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Timestaps {
    private Timestaps() {}

    public static Text processTimestamp(Text message) {
        if (message == null || !BetterChat.isBetterChatTimestampsEnabled()) {
            return message;
        }

        String timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        return message.copy().append(Text.literal(" [" + timestamp + "]")
            .styled(style -> style.withColor(0x808080))
        );
    }

    public static Text removeTimestamp(Text message) {
        if (message == null || !BetterChat.isBetterChatTimestampsEnabled()) {
            return message;
        }

        String value = message.getString();

        int timestampIndex = value.lastIndexOf(" [");

        if (timestampIndex < 0 || !value.endsWith("]")) {
            return message;
        }

        return Text.literal(value.substring(0, timestampIndex));
    }
}
