package dev.ethyck.pausewave;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

final class WaveConfig {
    private static final Logger LOGGER = LogManager.getLogger("PauseWave");
    private static final Transition.Timing DEFAULT = Transition.Timing.DEFAULT;
    private static boolean enabled = true;
    private static boolean pixelate = WaveClient.DEFAULT_PIXELATE;
    private static int pixelSize = WaveClient.DEFAULT_PIXEL_SIZE;
    private static Transition.Timing timing = DEFAULT;

    static void load(Path path) {
        Properties settings = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            settings.load(in);
        } catch (NoSuchFileException missing) {
            writeDefaults(path);
            return;
        } catch (IOException | IllegalArgumentException failure) {
            LOGGER.warn("Could not read Pause Wave settings from {}", path, failure);
            return;
        }

        enabled = bool(settings, "enabled", true);
        pixelate = bool(settings, "pixelate", WaveClient.DEFAULT_PIXELATE);
        pixelSize = number(settings, "pixelSize", WaveClient.DEFAULT_PIXEL_SIZE, 1, 12);
        timing = new Transition.Timing(
                number(settings, "pauseMs", DEFAULT.pause(), 100, 1500),
                number(settings, "delayMs", DEFAULT.delay(), 0, 600),
                number(settings, "fadeMs", DEFAULT.fade(), 0, 1000),
                number(settings, "resumeMs", DEFAULT.resume(), 100, 1500));
    }

    private static void writeDefaults(Path path) {
        Properties defaults = new Properties();
        defaults.setProperty("enabled", "true");
        defaults.setProperty("pixelate", Boolean.toString(WaveClient.DEFAULT_PIXELATE));
        defaults.setProperty("pixelSize", Integer.toString(WaveClient.DEFAULT_PIXEL_SIZE));
        defaults.setProperty("pauseMs", Integer.toString(DEFAULT.pause()));
        defaults.setProperty("delayMs", Integer.toString(DEFAULT.delay()));
        defaults.setProperty("fadeMs", Integer.toString(DEFAULT.fade()));
        defaults.setProperty("resumeMs", Integer.toString(DEFAULT.resume()));
        try {
            Files.createDirectories(path.getParent());
            try (OutputStream out = Files.newOutputStream(path, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
                defaults.store(out, "Pause Wave client settings. Timing values are in milliseconds.");
            }
        } catch (FileAlreadyExistsException ignored) {
            // Another client profile created the file first.
        } catch (IOException failure) {
            LOGGER.warn("Could not write Pause Wave settings to {}", path, failure);
        }
    }

    private static boolean bool(Properties settings, String key, boolean fallback) {
        String value = settings.getProperty(key, "").trim();
        if ("true".equalsIgnoreCase(value)) return true;
        if ("false".equalsIgnoreCase(value)) return false;
        return fallback;
    }

    private static int number(Properties settings, String key, int fallback, int min, int max) {
        try {
            int value = Integer.parseInt(settings.getProperty(key, "").trim());
            if (value >= min && value <= max) return value;
        } catch (NumberFormatException ignored) {
            // Use the default for missing or malformed settings.
        }
        return fallback;
    }

    static boolean enabled() { return enabled; }
    static boolean pixelate() { return pixelate; }
    static int pixelSize() { return pixelSize; }
    static Transition.Timing timing() { return timing; }

    private WaveConfig() {}
}
