package dev.ethyck.pausewave;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3fc;
import org.slf4j.LoggerFactory;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.OptionalInt;

import static dev.ethyck.pausewave.Transition.ScreenType.*;

public final class PauseWave {
    private static final String ONECLIENT =
            "org.polyfrost.polyplus.client.gui.pausescreen.OneClientPauseScreen";
    private static final Transition clock = new Transition();
    private static final ByteBuffer data = ByteBuffer.allocateDirect(80).order(ByteOrder.nativeOrder());
    private static final RenderPipeline pipeline = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("pausewave", "wave"))
            .withVertexShader("core/screenquad")
            .withFragmentShader(Identifier.fromNamespaceAndPath("pausewave", "core/pause_wave"))
            .withSampler("Sampler0").withSampler("Sampler1")
            .withUniform("Wave", UniformType.UNIFORM_BUFFER)
            .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false).withCull(false).build();

    private static TextureTarget layer, pixels;

    public static boolean usesPixels() {
        return !disabled && WaveClient.pixelate();
    }

    // Downsample before the hand and menu; nearest-neighbor expansion keeps the UI sharp.
    private static void pixelateWorld(Minecraft mc) {
        var target = mc.getMainRenderTarget();
        int size = WaveClient.pixelSize() * mc.getWindow().getGuiScale();
        int w = Math.max(1, Math.round((float)target.width / size));
        int h = Math.max(1, Math.round((float)target.height / size));
        if (pixels == null) pixels = new TextureTarget("Pause Wave background", w, h, false);
        else if (pixels.width != w || pixels.height != h) pixels.resize(w, h);
        RenderSystem.getDevice().createCommandEncoder().clearColorTexture(pixels.getColorTexture(), 0xff000000);
        target.blitAndBlendToTexture(pixels.getColorTextureView());
        pixels.blitAndBlendToTexture(target.getColorTextureView());
    }

    private static GpuBuffer uniform;
    private static boolean ready, disabled;
    private static Screen renderedScreen;

    private static Transition.ScreenType classify(Screen screen) {
        if (screen == null) return GAME;
        if (ONECLIENT.equals(screen.getClass().getName())
                || screen instanceof PauseScreen pause && pause.showsPauseMenu()) return PAUSE;
        return OTHER;
    }

    private static void vector(Vector3fc v, float sign, float w) {
        data.putFloat(v.x()*sign).putFloat(v.y()*sign).putFloat(v.z()*sign).putFloat(w);
    }

    public static void render(Camera camera, Matrix4f projection) {
        if (disabled) return;
        ready = false;
        var mc = Minecraft.getInstance();
        var screen = mc.getOverlay() != null || mc.level == null || mc.player == null
                ? OTHER : classify(mc.screen);
        if (!WaveClient.enabled()) screen = OTHER;
        boolean wave = clock.update(screen, System.nanoTime(), WaveClient::timing);
        boolean background = screen == PAUSE && usesPixels();
        if (!background && pixels != null) {
            pixels.destroyBuffers();
            pixels = null;
        }
        if (!wave && layer != null) releaseWave();
        if (!wave && !background) return;
        var target = mc.getMainRenderTarget();
        if (target.width < 1 || target.height < 1 || target.getDepthTextureView() == null) return;
        try {
            if (!wave) {
                pixelateWorld(mc);
                return;
            }
            var device = RenderSystem.getDevice();
            if (layer == null) {
                if (!device.precompilePipeline(pipeline).isValid())
                    throw new IllegalStateException("Pause wave shader unavailable");
                layer = new TextureTarget("Pause Wave", target.width, target.height, false);
                uniform = device.createBuffer(() -> "Pause Wave parameters",
                        GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, data.capacity());
            } else if (layer.width != target.width || layer.height != target.height) {
                layer.resize(target.width, target.height);
            }
            data.clear();
            vector(camera.leftVector(), -1, 17.92f * mc.options.getEffectiveRenderDistance() + 28f);
            vector(camera.upVector(), 1, (float)WaveClient.pixelSize() * mc.getWindow().getGuiScale());
            vector(camera.forwardVector(), 1, clock.time);
            data.putFloat(1f/projection.m00()).putFloat(1f/projection.m11());
            data.putFloat(target.width).putFloat(target.height);
            data.putFloat(projection.m22()).putFloat(projection.m32());
            data.putFloat(clock.inward ? 1f : 0f).putFloat(clock.opacity()).flip();
            var encoder = device.createCommandEncoder();
            encoder.writeToBuffer(uniform.slice(), data);
            var sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
            try (var pass = encoder.createRenderPass(() -> "Pause Wave",
                    layer.getColorTextureView(), OptionalInt.empty())) {
                pass.setPipeline(pipeline);
                pass.setUniform("Wave", uniform);
                pass.bindTexture("Sampler0", target.getColorTextureView(), sampler);
                pass.bindTexture("Sampler1", target.getDepthTextureView(), sampler);
                pass.draw(0, 3);
            }
            if (background && clock.opacity() < 1f) pixelateWorld(mc);
            renderedScreen = mc.screen;
            ready = true;
        } catch (RuntimeException failure) {
            disable(failure);
        }
    }

    public static void present() {
        if (!ready) return;
        ready = false;
        var mc = Minecraft.getInstance();
        boolean same = renderedScreen == mc.screen;
        renderedScreen = null;
        if (!same || mc.getOverlay() != null || mc.level == null) return;
        try {
            layer.blitAndBlendToTexture(mc.getMainRenderTarget().getColorTextureView());
        } catch (RuntimeException failure) {
            disable(failure);
        }
    }

    private static void disable(RuntimeException failure) {
        disabled = true;
        LoggerFactory.getLogger("PauseWave").warn("Skipping wave for this session", failure);
        release();
    }

    public static void release() {
        releaseWave();
        if (pixels != null) pixels.destroyBuffers();
        pixels = null;
    }

    private static void releaseWave() {
        ready = false;
        renderedScreen = null;
        if (layer != null) layer.destroyBuffers();
        if (uniform != null) uniform.close();
        layer = null;
        uniform = null;
    }
}
