package dev.ethyck.pausewave.mixin;

import dev.ethyck.pausewave.PauseWave;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@blurMixinImports@

@Mixin(Screen.class)
abstract class ScreenMixin {
    @Inject(method = "@blurMethod@", at = @At("HEAD"), cancellable = true, remap = @remapMixins@)
    private void pausewave$keepPixelsSharp(@blurParameters@CallbackInfo ci) {
        if (PauseWave.keepsPixels((Screen) (Object) this)) ci.cancel();
    }
}
