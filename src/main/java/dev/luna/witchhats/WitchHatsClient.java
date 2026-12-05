package dev.luna.witchhats;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

public final class WitchHatsClient implements ClientModInitializer {
    /** Set on the render state of any player (you or someone else with the mod) who is wearing a hat. */
    public static final RenderStateDataKey<HatData> HAT = RenderStateDataKey.create(() -> "witchhats:hat");

    static KeyMapping wardrobeKey;
    static KeyMapping toggleKey;

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void onInitializeClient() {
        HatModel.loadAll();
        HatConfig.load();
        HatSync.init();

        LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer avatar) {
                helper.register(new HatLayer(avatar));
            }
        });

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("witchhats", "main"));
        wardrobeKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.witchhats.wardrobe", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category));
        toggleKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.witchhats.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            HatSync.tick();
            while (wardrobeKey.consumeClick()) {
                if (client.gui.screen() == null) client.gui.setScreen(new WardrobeScreen());
            }
            while (toggleKey.consumeClick()) {
                HatConfig.get().enabled = !HatConfig.get().enabled;
                HatConfig.save();
            }
        });
    }
}
