package dev.luna.witchhats.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

import dev.luna.witchhats.HatData;
import dev.luna.witchhats.WitchHatsClient;

/** Also hides non-armour headgear: player heads, mob skulls, carved pumpkins, blocks. */
@Mixin(CustomHeadLayer.class)
public abstract class CustomHeadLayerMixin {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V",
            at = @At("HEAD"), cancellable = true)
    private void witchhats$hideHeadItem(PoseStack poseStack, SubmitNodeCollector collector, int light,
                                        LivingEntityRenderState state, float yRot, float xRot, CallbackInfo ci) {
        HatData data = state.getData(WitchHatsClient.HAT);
        if (data != null && data.hideHelmet()) {
            ci.cancel();
        }
    }
}
