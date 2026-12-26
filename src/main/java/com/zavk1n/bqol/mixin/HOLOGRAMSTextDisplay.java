package com.zavk1n.bqol.mixin;

import com.zavk1n.bqol.features.BetterHolograms;

import net.minecraft.client.render.entity.DisplayEntityRenderer;
import net.minecraft.client.render.entity.state.DisplayEntityRenderState;
import net.minecraft.client.render.entity.state.TextDisplayEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisplayEntityRenderer.class)
public abstract class HOLOGRAMSTextDisplay {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void bqol$hideTextDisplay(DisplayEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState, CallbackInfo ci) {
        if (!BetterHolograms.isAntiHologramsEnabled()) {
            return;
        }

        if (state instanceof TextDisplayEntityRenderState) {
            ci.cancel();
        }
    }
}