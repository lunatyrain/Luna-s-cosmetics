package dev.luna.witchhats;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

/** Saved to config/witchhats.json. Every hat remembers its own look. */
public final class HatConfig {
    public boolean enabled = false;
    public boolean hideHelmet = true;
    public String selected = "crimson";
    public Map<String, Look> looks = new HashMap<>();

    public static final class Look {
        public int size = 100;     // percent
        public int height = 0;     // quarter pixels, positive is higher
        public int offsetX = 0;    // quarter pixels, positive is towards your right
        public int offsetZ = 0;    // quarter pixels, positive is forward
        public int tilt = 0;       // degrees, positive tips backwards
        public int lean = 0;       // degrees, sideways
        public int turn = 0;       // degrees, spins the hat on your head
        public int feltColor = 0;  // index into PALETTE, 0 = original
        public int bandColor = 0;
        public boolean sway = true;
        public boolean glow = true;
        public Set<String> hidden = new HashSet<>();
    }

    public static final String[] COLOR_NAMES = {
            "Original", "Midnight", "Violet", "Moss", "Onyx", "Crimson", "Scarlet", "Pumpkin",
            "Gold", "Teal", "Royal", "Rose", "Cocoa", "Ash", "Snow"};
    public static final int[] PALETTE = {
            0, 0x2F264F, 0x7434AD, 0x42611C, 0x17141F, 0x470000, 0x8F0309, 0xB85A0C,
            0xD9A21F, 0x1C6670, 0x23398F, 0xC96A96, 0x5C2E18, 0x6B6873, 0xE8E4DC};

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static HatConfig instance = new HatConfig();

    public static HatConfig get() {
        return instance;
    }

    public Look look(String hatId) {
        return looks.computeIfAbsent(hatId, k -> new Look());
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("witchhats.json");
    }

    static void load() {
        try {
            if (Files.exists(path())) {
                HatConfig loaded = GSON.fromJson(Files.readString(path()), HatConfig.class);
                if (loaded != null) instance = loaded;
                if (instance.looks == null) instance.looks = new HashMap<>();
                for (Look look : instance.looks.values()) {
                    if (look.hidden == null) look.hidden = new HashSet<>();
                    look.feltColor = Math.floorMod(look.feltColor, PALETTE.length);
                    look.bandColor = Math.floorMod(look.bandColor, PALETTE.length);
                }
            }
        } catch (Exception e) {
            System.err.println("Witch Hats: config unreadable, using defaults: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(path(), GSON.toJson(instance));
        } catch (IOException e) {
            System.err.println("Witch Hats: could not save config: " + e);
        }
    }
}
