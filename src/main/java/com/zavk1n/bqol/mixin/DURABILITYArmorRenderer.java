package com.zavk1n.bqol.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.zavk1n.bqol.features.BetterDurability;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "net.minecraft.client.render.entity.equipment.EquipmentRenderer")
public abstract class DURABILITYArmorRenderer {
    private static final String RENDER_METHOD = "render(Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;" +
            "Lnet/minecraft/registry/RegistryKey;" + "Lnet/minecraft/client/model/Model;" + "Ljava/lang/Object;" + "Lnet/minecraft/item/ItemStack;" +
            "Lnet/minecraft/client/util/math/MatrixStack;" + "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;" +
            "ILnet/minecraft/util/Identifier;II)V";

    private static final String SUBMIT_MODEL = "Lnet/minecraft/client/render/command/RenderCommandQueue;" + "submitModel(" +
            "Lnet/minecraft/client/model/Model;" + "Ljava/lang/Object;" + "Lnet/minecraft/client/util/math/MatrixStack;" +
            "Lnet/minecraft/client/render/RenderLayer;" + "IIILnet/minecraft/client/texture/Sprite;" +
            "ILnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V";

    @ModifyArg(
        method = RENDER_METHOD,
        at = @At(
            value = "INVOKE",
            target = SUBMIT_MODEL,
            ordinal = 0
        ),
        index = 6,
        require = 1
    )
    private int bqol$modifyArmorColor(int originalColor, @Local(argsOnly = true) ItemStack stack) {
        return BetterDurability.applyArmorDurabilityColor(stack, originalColor);
    }

    @ModifyArg(
        method = RENDER_METHOD,
        at = @At(
            value = "INVOKE",
            target = SUBMIT_MODEL,
            ordinal = 0
        ),
        index = 4,
        require = 1
    )
    private int bqol$makeArmorFullBright(int originalLight, @Local(argsOnly = true) ItemStack stack) {
        if (BetterDurability.isEnabled()
            && BetterDurability.isArmorEnabled()
            && BetterDurability.isArmor(stack)) {
            return 0x00F000F0;
        }

        return originalLight;
    }
}