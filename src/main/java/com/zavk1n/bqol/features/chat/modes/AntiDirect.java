
package com.zavk1n.bqol.mixin;

import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.regex.Pattern;

@Mixin(ChatHud.class)
public class AntiDirect {

    private static final Pattern DIRECT_MESSAGE_PATTERN =
        Pattern.compile("^\\[[^\\r\\n\\]]+ -> я\\]");

    @Inject(
        method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void bqol$filterDirectMessages(
        Text message,
        MessageSignatureData signature,
        MessageIndicator indicator,
        CallbackInfo ci
    ) {
        if (message == null) {
            return;
        }

        String content = message.getString();

        if (DIRECT_MESSAGE_PATTERN.matcher(content).find()) {
            ci.cancel();
        }
    }
}
