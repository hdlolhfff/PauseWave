package dev.ethyck.pausewave.mixin;

import dev.ethyck.pausewave.PauseWave;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class PresentMixin {
    @Inject(method = "runTick", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/pipeline/RenderTarget;blitToScreen()V"))
    private void pausewave$composite(boolean tick, CallbackInfo ci) {
        PauseWave.present();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void pausewave$close(CallbackInfo ci) {
        PauseWave.release();
    }
}
