package dev.ethyck.pausewave.mixin;

import dev.ethyck.pausewave.PauseWave;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@levelMixinImports@

@Mixin(LevelRenderer.class)
abstract class LevelMixin {
    // World color and depth are both available before the hand pass.
    @Inject(method = "@levelMethod@", at = @At("TAIL"), remap = false)
    private void pausewave$capture(@levelParameters@, CallbackInfo ci) {
        @projectionLocal@
        PauseWave.render(projection.m00(), projection.m11(), projection.m22(), projection.m32());
    }
}
