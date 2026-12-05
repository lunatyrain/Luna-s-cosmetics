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
import dev.luna.witchhats.HatData;
import dev.luna.witchhats.HatModel;
import dev.luna.witchhats.HatSync;
import dev.luna.witchhats.WitchHatsClient;

/** Tags a player's render state with the hat to draw: your own, or one sent by another player with the mod. */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("RETURN"))
    private void witchhats$tag(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        HatData data;
        if ((Object) entity == Minecraft.getInstance().player) {
            HatConfig config = HatConfig.get();
            HatModel hat = HatModel.byId(config.selected);
            data = config.enabled ? new HatData(hat, config.look(hat.id), config.hideHelmet) : null;
        } else {
            data = HatSync.of(entity.getUUID());
        }
        state.setData(WitchHatsClient.HAT, data);
    }
}
