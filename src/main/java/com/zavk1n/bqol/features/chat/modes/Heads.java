package com.zavk1n.bqol.features.chat.modes;

import com.zavk1n.bqol.features.chat.BetterChat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.SkinTextures;

public class Heads {
    private Heads () {}

    private static final int HEAD_SIZE = 8;

    public static boolean renderHeadForMessage(DrawContext context, int x, int y, String message, float opacity) {
        if (!BetterChat.isBetterChatHeadsEnabled() || context == null || message == null) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.getNetworkHandler() == null) {
            return false;
        }

        PlayerListEntry sender = Sender.getCachedSender(message);

        if (sender == null) {
            sender = Sender.findSender(message);

            if (sender != null) {
                Sender.cacheSender(message, sender);
            }
        }

        if (sender == null) {
            return false;
        }

        SkinTextures skin;

        if (sender.getProfile().id().equals(client.player.getUuid())) {
            skin = client.player.getSkin();
        } else {
            skin = sender.getSkinTextures();
        }

        int alpha = (int) (Math.max(0.0F, Math.min(1.0F, opacity)) * 255.0F);

        if (alpha == 0) {
            return false;
        }

        PlayerSkinDrawer.draw(context, skin, x, y, HEAD_SIZE, (alpha << 24) | 0xFFFFFF);

        return true;
    }
}
