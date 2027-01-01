package dev.ethyck.pausewave;

import net.minecraft.client.Minecraft;
import @cameraType@;
import @pauseScreenType@;
import @screenType@;
import @targetType@;
@oldTitleImport@

import java.nio.ByteBuffer;

final class MinecraftAccess {
    @oldTitle@
    private static final String ONECLIENT = "org.polyfrost.polyplus.client.gui.pausescreen.OneClientPauseScreen";

    static Screen screen(Minecraft mc) {
        return @screen@;
    }

    static boolean inWorld(Minecraft mc) {
        return mc.level != null && mc.player != null && @overlay@ == null;
    }

    static boolean isPauseMenu(Screen screen) {
        return screen != null && (ONECLIENT.equals(screen.getClass().getName())
                || screen instanceof @pauseScreenSimpleName@ && @showsPauseMenu@);
    }

    static @targetSimpleName@ target(Minecraft mc) {
        return @mainTarget@;
    }

    static float cellSize(Minecraft mc) {
        return (float) (WaveConfig.PIXEL_SIZE.get() * mc.getWindow().getGuiScale());
    }

    static void cameraUniforms(ByteBuffer data, Minecraft mc, float size, float time) {
        @cameraSimpleName@ camera = @mainCamera@;
        @vectorType@ up = camera.@upVector@();
        @vectorType@ forward = camera.@forwardVector@();
        float distance = 17.92f * @renderDistance@ + 28f;
        data.putFloat(forward.y() * up.z() - forward.z() * up.y());
        data.putFloat(forward.z() * up.x() - forward.x() * up.z());
        data.putFloat(forward.x() * up.y() - forward.y() * up.x()).putFloat(distance);
        data.putFloat(up.x()).putFloat(up.y()).putFloat(up.z()).putFloat(size);
        data.putFloat(forward.x()).putFloat(forward.y()).putFloat(forward.z()).putFloat(time);
    }

    private MinecraftAccess() {}
}
