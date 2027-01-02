package dev.ethyck.pausewave;

import @configSpecImport@;

final class WaveConfig {
    private static final @configSpec@.Builder BUILDER = new @configSpec@.Builder();
    private static final Transition.Timing DEFAULT = Transition.Timing.DEFAULT;
    static final @configSpec@.BooleanValue ENABLED = BUILDER
            .comment("Play the wave on pause and resume.").define("enabled", true);
    static final @configSpec@.IntValue PAUSE = BUILDER
            .comment("Inward wave duration in milliseconds.").defineInRange("pauseMs", DEFAULT.pause(), 100, 1500);
    static final @configSpec@.IntValue DELAY = BUILDER
            .comment("Wait before fading in the menu in milliseconds.").defineInRange("delayMs", DEFAULT.delay(), 0, 600);
    static final @configSpec@.IntValue FADE = BUILDER
            .comment("Menu fade duration in milliseconds.").defineInRange("fadeMs", DEFAULT.fade(), 0, 1000);
    static final @configSpec@.IntValue RESUME = BUILDER
            .comment("Outward wave duration in milliseconds.").defineInRange("resumeMs", DEFAULT.resume(), 100, 1500);
    static final @configSpec@.BooleanValue PIXELATE = BUILDER
            .comment("Pixelate the world behind the pause menu.").define("pixelate", WaveClient.DEFAULT_PIXELATE);
    static final @configSpec@.IntValue PIXEL_SIZE = BUILDER
            .comment("Square width in scaled GUI pixels.").defineInRange("pixelSize", WaveClient.DEFAULT_PIXEL_SIZE, 1, 12);
    static final @configSpec@ SPEC = BUILDER.build();

    static boolean enabled() {
        return ENABLED.get();
    }

    static boolean pixelate() {
        return PIXELATE.get();
    }

    static int pixelSize() {
        return PIXEL_SIZE.get();
    }

    static Transition.Timing timing() {
        return new Transition.Timing(PAUSE.get(), DELAY.get(), FADE.get(), RESUME.get());
    }

    private WaveConfig() {}
}
