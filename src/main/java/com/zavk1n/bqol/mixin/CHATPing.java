package com.zavk1n.bqol.mixin;

import com.zavk1n.bqol.features.chat.BetterChat;

import com.zavk1n.bqol.features.chat.modes.Ping;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChatHud.class)
public abstract class CHATPing {

    @ModifyVariable(
        method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private Text bqol$processChatPing(Text message) {
        if (!BetterChat.isBetterChatPingEnabled()) {
            return message;
        }

        return Ping.processChatPing(message);
    }
}