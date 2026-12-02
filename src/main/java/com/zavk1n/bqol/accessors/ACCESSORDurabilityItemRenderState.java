package com.zavk1n.bqol.accessors;

import net.minecraft.client.render.item.ItemRenderState;

public interface ACCESSORDurabilityItemRenderState {
    ItemRenderState.LayerRenderState[] bqol$getLayers();

    int bqol$getLayerCount();
}