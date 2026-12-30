package dev.ethyck.pausewave;

import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.ValueFormatter;
import org.polyfrost.oneconfig.api.config.v1.annotations.MasterToggle;
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider;
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch;

public final class WaveConfig extends Config {
    @MasterToggle
    public static boolean enabled = true;

    @Slider(title="Pause wave duration", description="Higher values slow the wave as it moves toward you.",
            min=100, max=1500, step=10, formatter=Millis.class)
    public static int pauseMs = Transition.Timing.DEFAULT.pause();

    @Slider(title="Menu delay", description="How long to wait after the wave reaches you.",
            min=0, max=600, step=10, formatter=Millis.class)
    public static int delayMs = Transition.Timing.DEFAULT.delay();

    @Slider(title="Menu fade", description="How long it takes the pause menu to fade in.",
            min=0, max=1000, step=10, formatter=Millis.class)
    public static int fadeMs = Transition.Timing.DEFAULT.fade();

    @Slider(title="Resume duration", description="Higher values slow the reverse wave when you unpause.",
            min=100, max=1500, step=10, formatter=Millis.class)
    public static int resumeMs = Transition.Timing.DEFAULT.resume();

    @Switch(title="Pixelated background", description="Keep the world pixelated behind the pause menu.")
    public static boolean pixelate = WaveClient.DEFAULT_PIXELATE;

    @Slider(title="Pixel size", description="Size of the squares in the wave and paused world.",
            min=1, max=12, step=1)
    public static int pixelSize = WaveClient.DEFAULT_PIXEL_SIZE;

    public static final WaveConfig INSTANCE = new WaveConfig();

    private WaveConfig() {
        super("pausewave.json", "/assets/pausewave/icon.png", "Pause Wave", Category.VISUALS);
    }

    public static final class Millis implements ValueFormatter {
        @Override public String format(Number n) { return n.intValue() + " ms"; }
    }
}
