package com.zavk1n.bqol.mixin;

import com.zavk1n.bqol.features.chat.BetterChat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.ParentElement;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.hud.ChatHud;

import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParentElement.class)
public interface ACCESSORChatSelection {

    @Inject(method = "mouseDragged", at = @At("HEAD"))
    private void bqol$dragSelection(Click click, double offsetX, double offsetY, CallbackInfoReturnable<Boolean> cir) {
        if (click.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (!(client.currentScreen instanceof ChatScreen) || client.inGameHud == null) {
            return;
        }

        ChatHud chatHud = client.inGameHud.getChatHud();

        BetterChat.drag(chatHud, click.x() + offsetX, click.y() + offsetY);
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"))
    private void bqol$stopSelection(Click click, CallbackInfoReturnable<Boolean> cir) {
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            BetterChat.stop();
        }
    }
}
