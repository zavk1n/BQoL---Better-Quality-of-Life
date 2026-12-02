package com.zavk1n.bqol.mixin;

import com.zavk1n.bqol.features.chat.BetterChat;

import com.zavk1n.bqol.features.chat.modes.CopyMessage;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.text.Style;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import org.lwjgl.glfw.GLFW;

@Mixin(ChatScreen.class)
public abstract class CHATCopy {

    @Inject(method = "handleClickEvent(Lnet/minecraft/text/Style;Z)Z", at = @At("HEAD"), cancellable = true)
    private void bqol$preventChatClick(Style style, boolean insert, CallbackInfoReturnable<Boolean> cir) {
        if (BetterChat.isBetterChatCopyingMessagesEnabled() && CopyMessage.isCopyMessagesModifierPressed()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "mouseClicked(Lnet/minecraft/client/gui/Click;Z)Z", at = @At("HEAD"), cancellable = true)
    private void bqol$copyChatMessage(Click click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        if (click.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT
            || !BetterChat.isBetterChatCopyingMessagesEnabled()
            || !CopyMessage.isCopyMessagesModifierPressed()) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.inGameHud == null) {
            return;
        }

        ChatHud chatHud = client.inGameHud.getChatHud();

        if (CopyMessage.tryCopyMessage(chatHud, click.x(), click.y())) {
            cir.setReturnValue(true);
        }
    }
}