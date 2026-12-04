package dev.luna.witchhats;

import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.Supplier;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Hats and decorations on the left, live preview in the middle, adjustments on the right. */
public final class WardrobeScreen extends Screen {
    private static final int SIDE = 130;
    private static final int ROW = 17;

    /** The key binding waiting for its new key, or null. */
    private KeyMapping listening;

    public WardrobeScreen() {
        super(Component.literal("Witch Hat Wardrobe"));
    }

    @Override
    protected void init() {
        HatConfig config = HatConfig.get();
        HatModel hat = HatModel.byId(config.selected);
        HatConfig.Look look = config.look(hat.id);

        int y = 22;
        for (HatModel option : HatModel.ALL) {
            boolean worn = config.enabled && option.id.equals(hat.id);
            button(8, y, SIDE, (worn ? "✦ " : "") + option.name, () -> {
                config.selected = option.id;
                config.enabled = true;
            });
            y += ROW;
        }
        button(8, y, SIDE, config.enabled ? "Take hat off" : "✦ No hat", () -> config.enabled = false);
        y += ROW + 4;
        for (HatModel.Decoration deco : hat.decorations) {
            boolean shown = !look.hidden.contains(deco.id);
            button(8, y, SIDE, (shown ? "[x] " : "[ ] ") + deco.label, () -> {
                if (!look.hidden.remove(deco.id)) look.hidden.add(deco.id);
            });
            y += ROW;
        }

        int x = this.width - SIDE - 8;
        int step = 17;
        y = 22;
        slider(x, y, 70, 140, look.size, v -> "Size: " + v + "%", v -> look.size = v);
        slider(x, y += step, -16, 24, look.height, v -> "Up / down: " + pixels(v), v -> look.height = v);
        slider(x, y += step, -20, 20, look.offsetX, v -> "Left / right: " + pixels(v), v -> look.offsetX = v);
        slider(x, y += step, -20, 20, look.offsetZ, v -> "Back / front: " + pixels(v), v -> look.offsetZ = v);
        slider(x, y += step, -45, 45, look.tilt, v -> "Tilt back: " + v + "\u00b0", v -> look.tilt = v);
        slider(x, y += step, -45, 45, look.lean, v -> "Side tilt: " + v + "\u00b0", v -> look.lean = v);
        slider(x, y += step, -180, 180, look.turn, v -> "Turn: " + v + "\u00b0", v -> look.turn = v);
        int colors = HatConfig.PALETTE.length;
        stepper(x, y += step, () -> "Felt: " + HatConfig.COLOR_NAMES[look.feltColor], d -> look.feltColor = Math.floorMod(look.feltColor + d, colors));
        stepper(x, y += step, () -> "Band: " + HatConfig.COLOR_NAMES[look.bandColor], d -> look.bandColor = Math.floorMod(look.bandColor + d, colors));
        int half = SIDE / 2;
        button(x, y += step, half - 1, "Anim: " + onOff(look.sway), () -> look.sway = !look.sway);
        button(x + half, y, half, "Glow: " + onOff(look.glow), () -> look.glow = !look.glow);
        button(x, y += step, SIDE, "Hide helmet: " + onOff(config.hideHelmet), () -> config.hideHelmet = !config.hideHelmet);
        button(x, y += step, half - 1, "Recentre", () -> {
            look.size = 100;
            look.height = look.offsetX = look.offsetZ = 0;
            look.tilt = look.lean = look.turn = 0;
        });
        button(x + half, y, half, "Reset all", () -> config.looks.remove(hat.id));

        int middle = this.width - 2 * (SIDE + 14);
        keyButton(SIDE + 14, this.height - 64, middle, "Wardrobe key", WitchHatsClient.wardrobeKey);
        keyButton(SIDE + 14, this.height - 45, middle, "On/off key", WitchHatsClient.toggleKey);

        this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose())
                .pos(this.width / 2 - 50, this.height - 24).size(100, 18).build());
    }

    private void button(int x, int y, int w, String label, Runnable action) {
        this.addRenderableWidget(Button.builder(Component.literal(label), b -> {
            action.run();
            HatConfig.save();
            this.rebuildWidgets();
        }).pos(x, y).size(w, 16).build());
    }

    private void keyButton(int x, int y, int w, String name, KeyMapping mapping) {
        String value = listening == mapping ? "> press a key <" : mapping.getTranslatedKeyMessage().getString();
        button(x, y, w, name + ": " + value, () -> listening = mapping);
    }

    private void bind(InputConstants.Key key) {
        listening.setKey(key);
        listening = null;
        KeyMapping.resetMapping();
        this.minecraft.options.save();
        this.rebuildWidgets();
    }

    /** While listening: Esc cancels, Delete unbinds, anything else becomes the new key. */
    @Override
    public boolean keyPressed(KeyEvent event) {
        if (listening == null) return super.keyPressed(event);
        if (event.isEscape()) {
            listening = null;
            this.rebuildWidgets();
        } else if (event.key() == GLFW.GLFW_KEY_DELETE) {
            bind(InputConstants.UNKNOWN);
        } else {
            bind(InputConstants.getKey(event));
        }
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (listening == null) return super.mouseClicked(event, doubleClick);
        bind(InputConstants.Type.MOUSE.getOrCreate(event.button()));
        return true;
    }

    private interface Step {
        void by(int direction);
    }

    private void stepper(int x, int y, Supplier<String> label, Step step) {
        button(x, y, 18, "<", () -> step.by(-1));
        Button middle = this.addRenderableWidget(Button.builder(Component.literal(label.get()), b -> { })
                .pos(x + 19, y).size(SIDE - 38, 16).build());
        middle.active = false;
        button(x + SIDE - 18, y, 18, ">", () -> step.by(1));
    }

    private void slider(int x, int y, int min, int max, int current, IntFunction<String> label, IntConsumer setter) {
        this.addRenderableWidget(new OptionSlider(x, y, SIDE, 16, min, max, current, label, setter));
    }

    /** Offsets are stored in quarter pixels. */
    private static String pixels(int quarters) {
        return (quarters > 0 ? "+" : "") + quarters / 4.0F + " px";
    }

    /** Sliders change the hat live; the file is written once when the screen closes. */
    @Override
    public void removed() {
        HatConfig.save();
        super.removed();
    }

    private static String onOff(boolean b) {
        return b ? "On" : "Off";
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);

        int left = SIDE + 14;
        int right = this.width - SIDE - 14;
        int bottom = this.height - 68;
        if (this.minecraft.player != null && right - left > 40) {
            graphics.fill(left, 22, right, bottom, 0x66000000);
            int size = Math.max(18, Math.min((right - left) / 2, (bottom - 22) / 3));
            // full body plus hat: aim the centre of the box higher than usual; the mouse turns the model
            InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, left, 22, right, bottom,
                    size, 0.45F, mouseX, mouseY, this.minecraft.player);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
