package com.zavk1n.bqol.mixin;

import com.zavk1n.bqol.accessors.ACCESSORDurabilityItemRenderState;
import net.minecraft.client.render.item.ItemRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemRenderState.class)
public abstract class ACCESSORDurabilityItems implements ACCESSORDurabilityItemRenderState {

    @Override
    @Accessor("layers")
    public abstract ItemRenderState.LayerRenderState[] bqol$getLayers();

    @Override
    @Accessor("layerCount")
    public abstract int bqol$getLayerCount();
}