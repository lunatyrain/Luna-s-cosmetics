package dev.luna.witchhats.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;

import dev.luna.witchhats.HatConfig;
import dev.luna.witchhats.HatModel;
import dev.luna.witchhats.WitchHatsClient;

/** Tags your own player's render state with the hat to draw. Nobody else is touched. */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("RETURN"))
    private void witchhats$tag(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        HatConfig config = HatConfig.get();
        boolean mine = config.enabled && (Object) entity == Minecraft.getInstance().player;
        state.setData(WitchHatsClient.HAT, mine ? HatModel.byId(config.selected) : null);
    }
}
