package com.zavk1n.bqol.mixin;

import net.minecraft.entity.projectile.FishingBobberEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FishingBobberEntity.class)
public interface ACCESSORClickerFishing {

    @Accessor("caughtFish")
    boolean bqol$isCaughtFish();
}