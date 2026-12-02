
package com.zavk1n.bqol.mixin;

import com.zavk1n.bqol.features.chat.BetterChat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.hud.ChatHud;

import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class CHATTextSelection {

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void bqol$startSelection(Click click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        if (click.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.inGameHud == null) {
            return;
        }

        ChatHud chatHud = client.inGameHud.getChatHud();

        BetterChat.start(chatHud, click.x(), click.y());
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void bqol$handleSelectionKeys(KeyInput input, CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient client = MinecraftClient.getInstance();

        long window = client.getWindow().getHandle();

        boolean controlPressed = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;

        if (!controlPressed) {
            return;
        }

        if (input.key() == GLFW.GLFW_KEY_C) {
            if (client.inGameHud != null) {
                ChatHud hud = client.inGameHud.getChatHud();

                if (BetterChat.hasSelection()) {
                    BetterChat.copy(hud);
                    cir.setReturnValue(true);
                }
            }
        }
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void bqol$clearSelection(CallbackInfo ci) {
        BetterChat.clear();
    }
}
