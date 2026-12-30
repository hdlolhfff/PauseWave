package dev.ethyck.pausewave;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.GameShuttingDownEvent;

@Mod(value = "pausewave", dist = Dist.CLIENT)
public final class WaveClient {
    static final int DEFAULT_PIXEL_SIZE = 3;
    static final boolean DEFAULT_PIXELATE = true;

    public WaveClient(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, WaveConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener(PauseWave::registerShader);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, WaveClient::afterLevel);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, WaveClient::afterFrame);
        NeoForge.EVENT_BUS.addListener(WaveClient::shutdown);
    }

    private static void afterLevel(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            PauseWave.render(event.getCamera(), event.getProjectionMatrix());
        }
    }

    private static void afterFrame(RenderFrameEvent.Post event) {
        PauseWave.present();
    }

    private static void shutdown(GameShuttingDownEvent event) {
        PauseWave.release();
    }
}
