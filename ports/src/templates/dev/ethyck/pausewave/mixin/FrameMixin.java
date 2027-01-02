package dev.ethyck.pausewave.mixin;

import dev.ethyck.pausewave.PauseWave;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class FrameMixin {
    // The GUI is on the main target here, before the frame is presented.
    @Inject(method = "render", at = @At("RETURN"), remap = @remapMixins@)
    private void pausewave$present(CallbackInfo ci) {
        PauseWave.present();
    }

    @Inject(method = "close", at = @At("HEAD"), remap = @remapMixins@)
    private void pausewave$close(CallbackInfo ci) {
        PauseWave.release();
    }
}
