package com.zavk1n.bqol.mixin;

import com.zavk1n.bqol.accessors.ACCESSORDurabilityLayerRenderState;

import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.model.BakedQuad;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(ItemRenderState.LayerRenderState.class)
public abstract class ACCESSORDurabilityLayers implements ACCESSORDurabilityLayerRenderState {

    @Override
    @Accessor("tints")
    public abstract int[] bqol$getTints();

    @Override
    @Accessor("tints")
    public abstract void bqol$setTints(int[] tints);

    @Override
    @Accessor("quads")
    public abstract List<BakedQuad> bqol$getQuads();
}