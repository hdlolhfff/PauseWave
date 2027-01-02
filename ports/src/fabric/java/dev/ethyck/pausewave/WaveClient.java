package dev.ethyck.pausewave;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class WaveClient implements ClientModInitializer {
    static final int DEFAULT_PIXEL_SIZE = 3;
    static final boolean DEFAULT_PIXELATE = true;

    @Override
    public void onInitializeClient() {
        WaveConfig.load(FabricLoader.getInstance().getConfigDir().resolve("pausewave-client.properties"));
    }
}
