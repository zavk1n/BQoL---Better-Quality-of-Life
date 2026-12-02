package com.zavk1n.bqol.features.chat.modes;

import com.zavk1n.bqol.features.chat.BetterChat;

public class Transliteration {
    private Transliteration() {}

    public static String transliterateOutgoingMessage(String message) {
        if (!BetterChat.isBetterChatTransliterationEnabled() || message == null || message.isEmpty()) {
            return message;
        }

        StringBuilder result = new StringBuilder(message.length());

        for (int i = 0; i < message.length(); i++) {
            char c = message.charAt(i);

            switch (c) {
                case 'Ы':
                case 'ы':
                    result.append("bI");
                    break;
                case 'Я':
                case 'я':
                    result.append("9I");
                    break;
                case 'б':
                    result.append('6');
                    break;
                case 'Ь':
                case 'ь':
                    result.append('b');
                    break;
                case 'O':
                case 'о':
                case 'o':
                    result.append('0');
                    break;
                case 'е':
                case 'Е':
                    result.append('3');
                    break;
                case 'Ч':
                case 'ч':
                    result.append('4');
                    break;
                case 'Ю':
                case 'ю':
                    result.append("IO");
                    break;
                case 't':
                    result.append('T');
                    break;
                case 'x':
                    result.append('X');
                    break;
                default:
                    result.append(c);
                    break;
            }
        }

        return result.toString();
    }
}
