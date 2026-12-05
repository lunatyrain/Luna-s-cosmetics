package dev.luna.witchhats.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import dev.luna.witchhats.HatData;
import dev.luna.witchhats.WitchHatsClient;

/** Skips drawing the helmet of anyone wearing a hat. The item stays equipped and keeps protecting you. */
@Mixin(value = HumanoidArmorLayer.class, priority = 500)
public abstract class HumanoidArmorLayerMixin {
    @Inject(method = "renderArmorPiece", at = @At("HEAD"), cancellable = true)
    private void witchhats$hideHelmet(PoseStack poseStack, SubmitNodeCollector collector, ItemStack stack,
                                      EquipmentSlot slot, int light, HumanoidRenderState state, CallbackInfo ci) {
        HatData data = state.getData(WitchHatsClient.HAT);
        if (slot == EquipmentSlot.HEAD && data != null && data.hideHelmet()) {
            ci.cancel();
        }
    }
}
