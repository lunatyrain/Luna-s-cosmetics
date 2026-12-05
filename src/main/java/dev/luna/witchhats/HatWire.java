package dev.luna.witchhats;

import java.util.HashSet;

import com.google.gson.Gson;

/** The small JSON text that describes your hat when it is sent to other players. */
final class HatWire {
    /** Same limit as the payload codecs. */
    static final int MAX_LENGTH = 2048;

    private static final Gson GSON = new Gson();

    static final class Wire {
        boolean on;
        boolean hide;
        String hat;
        HatConfig.Look look;
    }

    private HatWire() {
    }

    /** Your own current hat, or "not wearing one". */
    static String encode(HatConfig config) {
        Wire wire = new Wire();
        wire.on = config.enabled;
        wire.hide = config.hideHelmet;
        wire.hat = HatModel.byId(config.selected).id;
        wire.look = config.look(wire.hat);
        String json = GSON.toJson(wire);
        if (json.length() > MAX_LENGTH) {
            wire.look = new HatConfig.Look();
            json = GSON.toJson(wire);
        }
        return json;
    }

    /** Another player's hat. Returns null when they are not wearing one or the data is not usable. */
    static HatData decode(String json) {
        try {
            Wire wire = GSON.fromJson(json, Wire.class);
            if (wire == null || !wire.on || wire.hat == null || wire.look == null) return null;
            HatModel hat = null;
            for (HatModel candidate : HatModel.ALL) {
                if (candidate.id.equals(wire.hat)) hat = candidate;
            }
            if (hat == null) return null;

            // other people's settings are not trusted: keep every value in a sane range
            HatConfig.Look look = wire.look;
            look.size = clamp(look.size, 25, 300);
            look.height = clamp(look.height, -64, 64);
            look.offsetX = clamp(look.offsetX, -40, 40);
            look.offsetZ = clamp(look.offsetZ, -40, 40);
            look.tilt = clamp(look.tilt, -90, 90);
            look.lean = clamp(look.lean, -90, 90);
            look.turn = clamp(look.turn, -180, 180);
            look.feltColor = Math.floorMod(look.feltColor, HatConfig.PALETTE.length);
            look.bandColor = Math.floorMod(look.bandColor, HatConfig.PALETTE.length);
            if (look.hidden == null || look.hidden.size() > 16) look.hidden = new HashSet<>();
            return new HatData(hat, look, wire.hide);
        } catch (Exception e) {
            return null;
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
