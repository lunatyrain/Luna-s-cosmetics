package dev.luna.witchhats;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.server.level.ServerPlayer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/**
 * Runs on whichever game is hosting the world (including a single-player world opened to LAN or
 * shared with a tool like e4mc) and passes each player's hat on to everyone else who has the mod.
 * The host needs the mod for this; players without it are simply never sent anything.
 */
public final class WitchHats implements ModInitializer {
    /** Latest hat of every player in the current world, so people who join later can see it too. */
    private static final Map<UUID, String> HATS = new ConcurrentHashMap<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(HatUpdatePayload.TYPE, HatUpdatePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(HatBroadcastPayload.TYPE, HatBroadcastPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(HatUpdatePayload.TYPE, (payload, context) -> {
            ServerPlayer sender = context.player();
            HATS.put(sender.getUUID(), payload.data());
            HatBroadcastPayload out = new HatBroadcastPayload(sender.getUUID(), payload.data());
            for (ServerPlayer other : context.server().getPlayerList().getPlayers()) {
                if (other != sender && ServerPlayNetworking.canSend(other, HatBroadcastPayload.TYPE)) {
                    ServerPlayNetworking.send(other, out);
                }
            }
        });

        // someone new joins: show them the hats that are already being worn
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer joined = handler.getPlayer();
            if (!ServerPlayNetworking.canSend(joined, HatBroadcastPayload.TYPE)) return;
            for (Map.Entry<UUID, String> entry : HATS.entrySet()) {
                if (!entry.getKey().equals(joined.getUUID())) {
                    ServerPlayNetworking.send(joined, new HatBroadcastPayload(entry.getKey(), entry.getValue()));
                }
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> HATS.remove(handler.getPlayer().getUUID()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> HATS.clear());
    }
}
