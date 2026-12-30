package dev.ethyck.pausewave.mixin;

import dev.ethyck.pausewave.PauseWave;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class ScreenMixin {
    @Inject(method = "renderBlurredBackground", at = @At("HEAD"), cancellable = true)
    private void pausewave$keepPixelsSharp(float partialTick, CallbackInfo ci) {
        if (PauseWave.pixelatedScreen((Screen)(Object)this)) ci.cancel();
    }
}
