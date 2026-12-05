package dev.luna.witchhats;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Sends your hat to the world you are in and remembers the hats other players have sent. */
public final class HatSync {
    private static final Map<UUID, HatData> OTHERS = new ConcurrentHashMap<>();
    private static String lastSent;
    private static int countdown;

    private HatSync() {
    }

    /** The hat another player is wearing, or null. */
    public static HatData of(UUID player) {
        return OTHERS.get(player);
    }

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(HatBroadcastPayload.TYPE, (payload, context) -> {
            LocalPlayer self = Minecraft.getInstance().player;
            if (self != null && self.getUUID().equals(payload.player())) return;
            HatData data = HatWire.decode(payload.data());
            if (data == null) {
                OTHERS.remove(payload.player());
            } else {
                OTHERS.put(payload.player(), data);
            }
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            lastSent = null;
            countdown = 0;
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            OTHERS.clear();
            lastSent = null;
        });
    }

    /** Called every client tick; checks twice a second and only sends when something changed. */
    static void tick() {
        if (countdown-- > 0) return;
        countdown = 10;
        if (!ClientPlayNetworking.canSend(HatUpdatePayload.TYPE)) return; // this world cannot pass hats on
        String now = HatWire.encode(HatConfig.get());
        if (now.equals(lastSent)) return;
        ClientPlayNetworking.send(new HatUpdatePayload(now));
        lastSent = now;
    }
}
