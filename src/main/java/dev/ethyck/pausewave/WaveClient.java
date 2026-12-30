package dev.ethyck.pausewave;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** The standalone mod retains its defaults on installations without OneConfig. */
public final class WaveClient implements ClientModInitializer {
    static final int DEFAULT_PIXEL_SIZE = 3;
    static final boolean DEFAULT_PIXELATE = true;
    private static final boolean ONE_CONFIG = FabricLoader.getInstance().isModLoaded("oneconfig");

    public void onInitializeClient() {
        if (ONE_CONFIG) WaveConfig.INSTANCE.preload();
    }

    static boolean enabled() { return !ONE_CONFIG || WaveConfig.enabled; }

    static int pixelSize() {
        return ONE_CONFIG ? Math.clamp(WaveConfig.pixelSize, 1, 12) : DEFAULT_PIXEL_SIZE;
    }

    public static boolean pixelate() {
        return enabled() && (ONE_CONFIG ? WaveConfig.pixelate : DEFAULT_PIXELATE);
    }

    static Transition.Timing timing() {
        if (!ONE_CONFIG) return Transition.Timing.DEFAULT;
        return new Transition.Timing(WaveConfig.pauseMs, WaveConfig.delayMs,
                WaveConfig.fadeMs, WaveConfig.resumeMs);
    }
}
