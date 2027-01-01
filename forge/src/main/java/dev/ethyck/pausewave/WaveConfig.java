package dev.ethyck.pausewave;

import net.minecraftforge.common.ForgeConfigSpec;

final class WaveConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    private static final Transition.Timing DEFAULT = Transition.Timing.DEFAULT;
    static final ForgeConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Play the wave on pause and resume.").define("enabled", true);
    static final ForgeConfigSpec.IntValue PAUSE = BUILDER
            .comment("Inward wave duration in milliseconds.").defineInRange("pauseMs", DEFAULT.pause(), 100, 1500);
    static final ForgeConfigSpec.IntValue DELAY = BUILDER
            .comment("Wait before fading in the menu in milliseconds.").defineInRange("delayMs", DEFAULT.delay(), 0, 600);
    static final ForgeConfigSpec.IntValue FADE = BUILDER
            .comment("Menu fade duration in milliseconds.").defineInRange("fadeMs", DEFAULT.fade(), 0, 1000);
    static final ForgeConfigSpec.IntValue RESUME = BUILDER
            .comment("Outward wave duration in milliseconds.").defineInRange("resumeMs", DEFAULT.resume(), 100, 1500);
    static final ForgeConfigSpec.BooleanValue PIXELATE = BUILDER
            .comment("Pixelate the world behind the pause menu.").define("pixelate", WaveClient.DEFAULT_PIXELATE);
    static final ForgeConfigSpec.IntValue PIXEL_SIZE = BUILDER
            .comment("Square width in scaled GUI pixels.").defineInRange("pixelSize", WaveClient.DEFAULT_PIXEL_SIZE, 1, 12);
    static final ForgeConfigSpec SPEC = BUILDER.build();

    static Transition.Timing timing() {
        return new Transition.Timing(PAUSE.get(), DELAY.get(), FADE.get(), RESUME.get());
    }

    private WaveConfig() {}
}
