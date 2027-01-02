package dev.ethyck.pausewave;

import net.neoforged.api.distmarker.Dist;
import @neoContextImport@;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
@neoDistImport@
@neoConfigImport@

@Mod(@neoAnnotation@)
public final class WaveClient {
    static final int DEFAULT_PIXEL_SIZE = 3;
    static final boolean DEFAULT_PIXELATE = true;

    public WaveClient(@neoConstructor@) {
        @neoGuard@
        @neoContext@.registerConfig(ModConfig.Type.CLIENT, WaveConfig.SPEC);
        @neoRegisterScreen@
    }
}
