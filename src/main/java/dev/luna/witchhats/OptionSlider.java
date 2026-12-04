package dev.luna.witchhats;

import java.util.function.IntConsumer;
import java.util.function.IntFunction;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

/** A whole-number slider that updates the hat while you drag it. */
final class OptionSlider extends AbstractSliderButton {
    private final int min;
    private final int max;
    private final IntFunction<String> label;
    private final IntConsumer setter;

    OptionSlider(int x, int y, int width, int height, int min, int max, int current,
                 IntFunction<String> label, IntConsumer setter) {
        super(x, y, width, height, Component.empty(), (double) (Math.max(min, Math.min(max, current)) - min) / (max - min));
        this.min = min;
        this.max = max;
        this.label = label;
        this.setter = setter;
        this.updateMessage();
    }

    private int current() {
        return min + (int) Math.round(this.value * (max - min));
    }

    @Override
    protected void updateMessage() {
        this.setMessage(Component.literal(label.apply(current())));
    }

    @Override
    protected void applyValue() {
        setter.accept(current());
    }
}
