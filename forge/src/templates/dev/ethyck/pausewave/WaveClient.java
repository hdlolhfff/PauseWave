package dev.ethyck.pausewave;

import net.minecraftforge.api.distmarker.Dist;
@contextImport@
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;
@networkImports@

@Mod("pausewave")
public final class WaveClient {
    static final int DEFAULT_PIXEL_SIZE = 3;
    static final boolean DEFAULT_PIXELATE = true;

    public WaveClient(@contextParameter@) {
        @displayTest@
        if (FMLEnvironment.dist == Dist.CLIENT) {
            @configContext@.registerConfig(ModConfig.Type.CLIENT, WaveConfig.SPEC);
            ClientHooks.register();
        }
    }
}
