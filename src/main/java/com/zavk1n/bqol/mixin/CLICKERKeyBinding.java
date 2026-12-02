package com.zavk1n.bqol.mixin;

import com.zavk1n.bqol.features.clicker.BetterClicker;

import net.minecraft.client.option.KeyBinding;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyBinding.class)
public abstract class CLICKERKeyBinding {

    @Inject(method = "isPressed", at = @At("HEAD"), cancellable = true)
    private void bqol$combineClickerInput(CallbackInfoReturnable<Boolean> cir) {
        if (BetterClicker.isSyntheticPressed((KeyBinding) (Object) this)) {
            cir.setReturnValue(true);
        }
    }
}
