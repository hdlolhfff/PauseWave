package dev.ethyck.pausewave;

import net.minecraft.client.Minecraft;
import @screenType@;
import @targetType@;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import static dev.ethyck.pausewave.Transition.ScreenType.*;

public final class PauseWave {
    private static final Logger LOGGER = LogManager.getLogger("PauseWave");
    private static final Transition CLOCK = new Transition();
    private static final WaveRenderer RENDERER = new WaveRenderer();
    private static final ByteBuffer UNIFORMS = ByteBuffer.allocateDirect(80).order(ByteOrder.nativeOrder());
    private static Screen renderedScreen;
    private static boolean ready;
    private static boolean disabled;

    public static void render(float m00, float m11, float m22, float m32) {
        ready = false;
        renderedScreen = null;
        if (disabled) return;

        Minecraft mc = Minecraft.getInstance();
        Screen screen = MinecraftAccess.screen(mc);
        Transition.ScreenType type = classify(mc, screen);
        boolean wave = CLOCK.update(type, System.nanoTime(), WaveConfig::timing);
        boolean pixels = type == PAUSE && WaveConfig.pixelate();
        try {
            if (!wave) RENDERER.releaseWave();
            if (!pixels) RENDERER.releasePixels();
            if (!wave && !pixels) return;

            @targetSimpleName@ target = MinecraftAccess.target(mc);
            if (!RENDERER.hasDepth(target)) return;
            float size = MinecraftAccess.cellSize(mc);
            if (wave) {
                UNIFORMS.clear();
                MinecraftAccess.cameraUniforms(UNIFORMS, mc, size, CLOCK.time);
                UNIFORMS.putFloat(1f / m00).putFloat(1f / m11);
                UNIFORMS.putFloat(target.width).putFloat(target.height);
                @depthRow@
                UNIFORMS.putFloat(CLOCK.inward ? 1f : 0f).putFloat(CLOCK.opacity());
                UNIFORMS.flip();
                RENDERER.drawWave(target, UNIFORMS);
                renderedScreen = screen;
                ready = true;
            }
            if (pixels && (!wave || CLOCK.opacity() < 1f)) RENDERER.pixelate(target, size);
        } catch (RuntimeException failure) {
            disable(failure);
        }
    }

    public static void present() {
        Minecraft mc = Minecraft.getInstance();
        if (!MinecraftAccess.inWorld(mc)) {
            release();
            CLOCK.update(OTHER, System.nanoTime());
            return;
        }
        if (!ready) return;
        ready = false;
        Screen screen = renderedScreen;
        renderedScreen = null;
        if (screen != MinecraftAccess.screen(mc)) return;
        try {
            RENDERER.present(MinecraftAccess.target(mc));
        } catch (RuntimeException failure) {
            disable(failure);
        }
    }

    public static boolean keepsPixels(Screen screen) {
        Minecraft mc = Minecraft.getInstance();
        return !disabled && WaveConfig.pixelate() && classify(mc, screen) == PAUSE;
    }

    private static Transition.ScreenType classify(Minecraft mc, Screen screen) {
        if (!MinecraftAccess.inWorld(mc) || !WaveConfig.enabled()) return OTHER;
        if (screen == null) return GAME;
        return MinecraftAccess.isPauseMenu(screen) ? PAUSE : OTHER;
    }

    private static void disable(RuntimeException failure) {
        disabled = true;
        LOGGER.warn("Skipping Pause Wave for this session", failure);
        release();
    }

    public static void release() {
        ready = false;
        renderedScreen = null;
        RENDERER.release();
    }

    private PauseWave() {}
}
