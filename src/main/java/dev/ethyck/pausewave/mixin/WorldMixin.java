package dev.ethyck.pausewave.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import dev.ethyck.pausewave.PauseWave;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
abstract class WorldMixin {
    // At this point the main target still contains world depth. The hand pass clears it.
    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void pausewave$world(GraphicsResourceAllocator pool, DeltaTracker tick, boolean outline,
            Camera camera, Matrix4f view, Matrix4f projection, Matrix4f culling,
            GpuBufferSlice fog, Vector4f fogColor, boolean sky, CallbackInfo ci) {
        PauseWave.render(camera, projection);
    }
}
