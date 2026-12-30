package dev.ethyck.pausewave;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.slf4j.LoggerFactory;

import java.io.IOException;

import static dev.ethyck.pausewave.Transition.ScreenType.*;

public final class PauseWave {
    private static final String ONECLIENT =
            "org.polyfrost.polyplus.client.gui.pausescreen.OneClientPauseScreen";
    private static final Transition clock = new Transition();
    private static ShaderInstance shader;
    private static TextureTarget layer, pixels;
    private static boolean ready, disabled;
    private static Screen renderedScreen, pixelated;

    static void registerShader(RegisterShadersEvent event) {
        try {
            var id = ResourceLocation.fromNamespaceAndPath("pausewave", "pause_wave");
            var instance = new ShaderInstance(event.getResourceProvider(), id, DefaultVertexFormat.POSITION);
            event.registerShader(instance, loaded -> {
                shader = loaded;
                disabled = false;
            });
        } catch (IOException | RuntimeException failure) {
            disabled = true;
            LoggerFactory.getLogger("PauseWave").warn("Unable to load wave shader", failure);
        }
    }

    private static Transition.ScreenType classify(Screen screen) {
        if (screen == null) return GAME;
        if (ONECLIENT.equals(screen.getClass().getName())
                || screen instanceof PauseScreen pause && pause.showsPauseMenu()) return PAUSE;
        return OTHER;
    }

    public static boolean pixelatedScreen(Screen screen) {
        return screen != null && pixelated == screen;
    }

    private static TextureTarget resize(TextureTarget buffer, int width, int height) {
        if (buffer == null) return new TextureTarget(width, height, false, Minecraft.ON_OSX);
        if (buffer.width != width || buffer.height != height) buffer.resize(width, height, Minecraft.ON_OSX);
        return buffer;
    }

    // Only move color. Preserve world depth for other renderers and the hand pass.
    private static void blit(RenderTarget from, RenderTarget to) {
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, from.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, to.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, from.width, from.height, 0, 0, to.width, to.height,
                GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
    }

    static void render(Camera camera, Matrix4f projection) {
        ready = false;
        pixelated = null;
        var mc = Minecraft.getInstance();
        var screen = disabled || shader == null || mc.getOverlay() != null || mc.level == null
                || mc.player == null || !WaveConfig.ENABLED.get()
                ? OTHER : classify(mc.screen);
        boolean wave = clock.update(screen, System.nanoTime(), WaveConfig::timing);
        boolean background = screen == PAUSE && WaveConfig.PIXELATE.get();
        if (!wave && !background && layer == null && pixels == null) return;
        var target = mc.getMainRenderTarget();
        try {
            // destroyBuffers unbinds the framebuffer, even when we are done drawing.
            if (!background && pixels != null) {
                pixels.destroyBuffers();
                pixels = null;
            }
            if (!wave && layer != null) {
                layer.destroyBuffers();
                layer = null;
            }
            if (!wave && !background) return;
            if (target.width < 1 || target.height < 1 || target.getDepthTextureId() <= 0) return;
            float size = (float)(WaveConfig.PIXEL_SIZE.get() * mc.getWindow().getGuiScale());
            if (wave) {
                layer = resize(layer, target.width, target.height);
                drawWave(camera, projection, target, size, mc.options.getEffectiveRenderDistance());
                renderedScreen = mc.screen;
                ready = true;
            }
            if (background) {
                if (!wave || clock.opacity() < 1f) {
                    pixels = resize(pixels, Math.max(1, Math.round(target.width / size)),
                            Math.max(1, Math.round(target.height / size)));
                    blit(target, pixels);
                    blit(pixels, target);
                }
                pixelated = mc.screen;
            }
        } catch (RuntimeException failure) {
            disable(failure);
        } finally {
            target.bindWrite(true);
        }
    }

    private static void drawWave(Camera camera, Matrix4f projection, RenderTarget target, float size, int distance) {
        layer.bindWrite(true);
        var left = camera.getLeftVector();
        shader.safeGetUniform("CamRight").set(-left.x(), -left.y(), -left.z());
        shader.safeGetUniform("CamUp").set(camera.getUpVector());
        shader.safeGetUniform("CamForward").set(camera.getLookVector());
        shader.safeGetUniform("MaxDist").set(17.92f * distance + 28f);
        shader.safeGetUniform("CellSize").set(size);
        shader.safeGetUniform("WaveTime").set(clock.time);
        shader.safeGetUniform("TanHalfFov").set(1f / projection.m00(), 1f / projection.m11());
        shader.safeGetUniform("ScreenSize2").set((float)target.width, (float)target.height);
        shader.safeGetUniform("DepthRow").set(projection.m22(), projection.m32());
        shader.safeGetUniform("Pausing").set(clock.inward ? 1f : 0f);
        shader.safeGetUniform("Opacity").set(clock.opacity());
        shader.setSampler("Sampler0", target.getColorTextureId());
        shader.setSampler("Sampler1", target.getDepthTextureId());
        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        try {
            shader.apply();
            var vertices = RenderSystem.renderThreadTesselator().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION);
            vertices.addVertex(-1, -1, 0);
            vertices.addVertex(3, -1, 0);
            vertices.addVertex(-1, 3, 0);
            BufferUploader.draw(vertices.buildOrThrow());
        } finally {
            shader.clear();
            RenderSystem.enableDepthTest();
        }
    }

    // Blend after the GUI so the shader's alpha gradually reveals the actual pause menu.
    static void present() {
        var mc = Minecraft.getInstance();
        pixelated = null;
        if (mc.level == null) {
            if (layer != null || pixels != null) {
                release();
                mc.getMainRenderTarget().bindWrite(true);
            }
            clock.update(OTHER, System.nanoTime());
            return;
        }
        if (!ready) return;
        ready = false;
        boolean same = renderedScreen == mc.screen;
        renderedScreen = null;
        if (!same || mc.getOverlay() != null) return;
        var target = mc.getMainRenderTarget();
        try {
            target.bindWrite(true);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            layer.blitToScreen(target.width, target.height, false);
        } catch (RuntimeException failure) {
            disable(failure);
        } finally {
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.colorMask(true, true, true, true);
            target.bindWrite(true);
        }
    }

    private static void disable(RuntimeException failure) {
        disabled = true;
        LoggerFactory.getLogger("PauseWave").warn("Skipping wave until next resource reload", failure);
        release();
    }

    static void release() {
        ready = false;
        pixelated = renderedScreen = null;
        if (layer != null) layer.destroyBuffers();
        if (pixels != null) pixels.destroyBuffers();
        layer = pixels = null;
    }
}
