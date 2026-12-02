package com.zavk1n.bqol.accessors;

import net.minecraft.client.render.model.BakedQuad;

import java.util.List;

public interface ACCESSORDurabilityLayerRenderState {
    int[] bqol$getTints();

    void bqol$setTints(int[] tints);

    List<BakedQuad> bqol$getQuads();
}