package com.zavk1n.bqol.mixin;

import com.zavk1n.bqol.features.BetterHealth;

import com.zavk1n.bqol.features.BetterHitCounter;
import com.zavk1n.bqol.features.chat.modes.KillMessage;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class GLOBALDeathResetMixin {

    @Inject(method = "onDeath", at = @At("HEAD"))
    private void onDeath(DamageSource source, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;

        MinecraftClient client = MinecraftClient.getInstance();

        if (!(entity instanceof PlayerEntity player) || client.player == null) {
            return;
        }

        if (player == client.player || player.equals(BetterHealth.getLastAttackedPlayer())) {
            BetterHealth.resetDisplay();
        }

        if (player == client.player) {
            BetterHitCounter.onDeath();
            KillMessage.resetKillTarget();
        } else {
            KillMessage.onDeath(player);
        }
    }
}