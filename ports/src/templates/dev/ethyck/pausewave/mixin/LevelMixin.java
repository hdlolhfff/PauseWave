package dev.ethyck.pausewave.mixin;

import dev.ethyck.pausewave.PauseWave;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@levelMixinImports@

@Mixin(LevelRenderer.class)
abstract class LevelMixin {
    @projectionField@

    // World color and depth are both available before the hand pass.
    @Inject(method = "@levelMethod@", at = @At("TAIL"), remap = @remapMixins@)
    private void pausewave$capture(@levelParameters@, CallbackInfo ci) {
        @projectionLocal@
        @projectionCapture@
    }
}
