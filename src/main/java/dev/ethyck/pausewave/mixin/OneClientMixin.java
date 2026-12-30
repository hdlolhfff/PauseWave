package dev.ethyck.pausewave.mixin;

import dev.ethyck.pausewave.PauseWave;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets="org.polyfrost.polyplus.client.gui.pausescreen.OneClientPauseScreen", remap=false)
abstract class OneClientMixin {
    // Keep square edges sharp. Other OneConfig screens retain their usual blur.
    @Inject(method="getBlurBackground", at=@At("HEAD"), cancellable=true, require=0)
    private void pausewave$skipBlur(CallbackInfoReturnable<Boolean> cir) {
        if (PauseWave.usesPixels()) cir.setReturnValue(false);
    }
}
