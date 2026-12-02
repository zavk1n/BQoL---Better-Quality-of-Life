package com.zavk1n.bqol.mixin;

import com.zavk1n.bqol.accessors.ACCESSORDurabilityItemRenderState;
import com.zavk1n.bqol.accessors.ACCESSORDurabilityLayerRenderState;
import com.zavk1n.bqol.features.BetterDurability;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.HeldItemContext;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;
import java.util.List;

@Mixin(ItemModelManager.class)
public abstract class DURABILITYToolRenderer {

    @Inject(method = "update(Lnet/minecraft/client/render/item/ItemRenderState;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/world/World;Lnet/minecraft/util/HeldItemContext;I)V", at = @At("TAIL"))
    private void bqol$updateDurabilityColor(ItemRenderState renderState, ItemStack stack, ItemDisplayContext displayContext, World world, HeldItemContext heldItemContext, int seed, CallbackInfo ci) {
        if (!BetterDurability.isEnabled() || stack.isEmpty()) {
            return;
        }

        if (!bqol$isAllowedContext(displayContext)) {
            return;
        }

        boolean tool = BetterDurability.isToolEnabled() && BetterDurability.isTool(stack);
        boolean armor = BetterDurability.isArmorEnabled() && BetterDurability.isArmor(stack);

        if (!tool && !armor) {
            return;
        }

        int color = BetterDurability.getDurabilityColor(stack);

        if (color == -1) {
            return;
        }

        ACCESSORDurabilityItemRenderState state = (ACCESSORDurabilityItemRenderState) (Object) renderState;
        ItemRenderState.LayerRenderState[] layers = state.bqol$getLayers();

        for (int layerIndex = 0; layerIndex < state.bqol$getLayerCount(); layerIndex++) {
            ACCESSORDurabilityLayerRenderState layer = (ACCESSORDurabilityLayerRenderState) (Object) layers[layerIndex];
            List<BakedQuad> quads = layer.bqol$getQuads();

            if (quads.isEmpty()) {
                continue;
            }

            int[] tints = layer.bqol$getTints();

            if (tints.length == 0) {
                tints = Arrays.copyOf(tints, 1);
                layer.bqol$setTints(tints);
            }

            tints[0] = color;

            for (int i = 0; i < quads.size(); i++) {
                BakedQuad quad = quads.get(i);

                if (quad.tintIndex() == 0) {
                    continue;
                }

                quads.set(i, new BakedQuad(
                    quad.position0(), quad.position1(), quad.position2(), quad.position3(),
                    quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(),
                    0, quad.face(), quad.sprite(), quad.shade(), quad.lightEmission()
                ));
            }
        }
    }

    private boolean bqol$isAllowedContext(ItemDisplayContext context) {
        if (context == ItemDisplayContext.GUI) {
            return MinecraftClient.getInstance().currentScreen instanceof InventoryScreen;
        }

        return context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
            || context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
            || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
            || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
    }
}