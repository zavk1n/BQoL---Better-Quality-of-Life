package com.zavk1n.bqol.mixin;

import com.zavk1n.bqol.features.BetterInteract;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class INTERACTBoatItemView {
    @Shadow
    private float equipProgressMainHand;

    @Shadow
    private float equipProgressOffHand;

    @Shadow
    private ItemStack mainHand;

    @Shadow
    private ItemStack offHand;

    @Inject(method = "updateHeldItems", at = @At("TAIL"))
    private void bqol$modifyBoatHandRender(CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (!BetterInteract.shouldShowBoatItemView() || client.player == null) {
            return;
        }

        this.mainHand = client.player.getMainHandStack();
        this.offHand = client.player.getOffHandStack();

        this.equipProgressMainHand = 1.4F;
        this.equipProgressOffHand = 1.4F;
    }
}