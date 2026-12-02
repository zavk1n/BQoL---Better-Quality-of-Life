
package com.zavk1n.bqol.mixin;

import com.zavk1n.bqol.features.chat.modes.Timestaps;

import net.minecraft.client.network.message.MessageHandler;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MessageHandler.class)
public abstract class CHATMessageHandler {

    @ModifyVariable(
        method = "processChatMessageInternal(Lnet/minecraft/network/message/MessageType$Parameters;Lnet/minecraft/network/message/SignedMessage;Lnet/minecraft/text/Text;Lcom/mojang/authlib/GameProfile;ZLjava/time/Instant;)Z",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private Text bqol$addTimestamp(Text message) {
        if (message == null) {
            return null;
        }

        return Timestaps.processTimestamp(message);
    }
}
