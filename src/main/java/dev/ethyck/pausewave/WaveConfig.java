package dev.ethyck.pausewave;

import net.neoforged.neoforge.common.ModConfigSpec;

final class WaveConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final Transition.Timing DEFAULT = Transition.Timing.DEFAULT;
    static final ModConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Play the wave on pause and resume.").define("enabled", true);
    static final ModConfigSpec.IntValue PAUSE = BUILDER
            .comment("Inward wave duration in milliseconds.").defineInRange("pauseMs", DEFAULT.pause(), 100, 1500);
    static final ModConfigSpec.IntValue DELAY = BUILDER
            .comment("Wait before showing the menu in milliseconds.").defineInRange("delayMs", DEFAULT.delay(), 0, 600);
    static final ModConfigSpec.IntValue FADE = BUILDER
            .comment("Menu fade duration in milliseconds.").defineInRange("fadeMs", DEFAULT.fade(), 0, 1000);
    static final ModConfigSpec.IntValue RESUME = BUILDER
            .comment("Outward wave duration in milliseconds.").defineInRange("resumeMs", DEFAULT.resume(), 100, 1500);
    static final ModConfigSpec.BooleanValue PIXELATE = BUILDER
            .comment("Pixelate the world behind the pause menu.").define("pixelate", WaveClient.DEFAULT_PIXELATE);
    static final ModConfigSpec.IntValue PIXEL_SIZE = BUILDER
            .comment("Square width in scaled GUI pixels.").defineInRange("pixelSize", WaveClient.DEFAULT_PIXEL_SIZE, 1, 12);
    static final ModConfigSpec SPEC = BUILDER.build();

    static Transition.Timing timing() {
        return new Transition.Timing(PAUSE.get(), DELAY.get(), FADE.get(), RESUME.get());
    }
}
