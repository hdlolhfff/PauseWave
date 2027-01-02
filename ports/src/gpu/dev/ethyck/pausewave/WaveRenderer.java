package dev.ethyck.pausewave;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
@gpuImports@

import java.nio.ByteBuffer;

final class WaveRenderer {
    private static final RenderPipeline WAVE = RenderPipeline.builder()
            .withLocation(@resourceId@.fromNamespaceAndPath("pausewave", "wave"))
            .withVertexShader(@vertexShader@)
            .withFragmentShader(@resourceId@.fromNamespaceAndPath("pausewave", "core/pause_wave"))
            @pipelineOptions@
            .withCull(false).build();

    private TextureTarget layer, pixels;
    private GpuBuffer uniform;

    boolean hasDepth(RenderTarget target) {
        return target.width > 0 && target.height > 0 && target.getDepthTextureView() != null;
    }

    void drawWave(RenderTarget target, ByteBuffer data) {
        var device = RenderSystem.getDevice();
        if (layer == null) {
            @precompile@
            uniform = device.createBuffer(() -> "Pause Wave parameters",
                    GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, data.remaining());
        }
        layer = resize(layer, target.width, target.height);
        var encoder = device.createCommandEncoder();
        encoder.writeToBuffer(uniform.slice(), data);
        @samplerSetup@
        try (var pass = encoder.createRenderPass(() -> "Pause Wave", @passTarget@)) {
            pass.setPipeline(@pipeline@);
            pass.setUniform("Wave", uniform);
            @bindColor@
            @bindDepth@
            pass.draw(@drawTriangle@);
        }
    }

    void pixelate(RenderTarget target, float size) {
        pixels = resize(pixels, Math.max(1, Math.round(target.width / size)),
                Math.max(1, Math.round(target.height / size)));
        RenderSystem.getDevice().createCommandEncoder().clearColorTexture(pixels.getColorTexture(), @black@);
        target.blitAndBlendToTexture(pixels.getColorTextureView()@blitDepth@);
        pixels.blitAndBlendToTexture(target.getColorTextureView()@blitDepth@);
    }

    void present(RenderTarget target) {
        layer.blitAndBlendToTexture(target.getColorTextureView()@blitDepth@);
    }

    void releaseWave() {
        if (layer != null) layer.destroyBuffers();
        if (uniform != null) uniform.close();
        layer = null;
        uniform = null;
    }

    void releasePixels() {
        if (pixels != null) pixels.destroyBuffers();
        pixels = null;
    }

    void release() {
        releaseWave();
        releasePixels();
    }

    private static TextureTarget resize(TextureTarget buffer, int width, int height) {
        if (buffer == null) return new TextureTarget("Pause Wave", width, height, @targetFormat@);
        if (buffer.width != width || buffer.height != height) buffer.resize(width, height);
        return buffer;
    }
}
