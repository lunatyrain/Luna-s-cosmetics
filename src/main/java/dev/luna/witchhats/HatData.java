package dev.luna.witchhats;

/** One player's hat as it should be drawn: the model, their look settings and whether their helmet is hidden. */
public record HatData(HatModel hat, HatConfig.Look look, boolean hideHelmet) {
}
