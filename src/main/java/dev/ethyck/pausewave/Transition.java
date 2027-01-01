package dev.ethyck.pausewave;

import java.util.function.Supplier;

/** Real time and shader time are separate so the menu waits for the complete wave. */
final class Transition {
    enum ScreenType { GAME, PAUSE, OTHER }
    static final class Timing {
        static final Timing DEFAULT = new Timing(300, 160, 350, 580);
        private final int pause, delay, fade, resume;

        Timing(int pause, int delay, int fade, int resume) {
            this.pause = Math.max(100, Math.min(1500, pause));
            this.delay = Math.max(0, Math.min(600, delay));
            this.fade = Math.max(0, Math.min(1000, fade));
            this.resume = Math.max(100, Math.min(1500, resume));
        }

        int pause() { return pause; }
        int delay() { return delay; }
        int fade() { return fade; }
        int resume() { return resume; }
    }

    private ScreenType previous = ScreenType.OTHER;
    private long last;
    private boolean active, reversing;
    private Timing timing = Timing.DEFAULT;
    private double elapsedMs;
    boolean inward;
    float time;

    boolean update(ScreenType screen, long now) {
        return update(screen, now, () -> Timing.DEFAULT);
    }

    boolean update(ScreenType screen, long now, Supplier<Timing> next) {
        double dt = Math.max(0, Math.min(50, (now - last) / 1_000_000.0));
        last = now;
        if (screen != previous) {
            if (screen == ScreenType.OTHER || previous == ScreenType.OTHER) {
                active = false;
            } else if (active && (reversing || (inward ? elapsedMs < timing.pause : time < .15f))) {
                reversing = !reversing;
            } else {
                timing = next.get();
                inward = screen == ScreenType.PAUSE;
                active = true;
                reversing = false;
                elapsedMs = 0;
                dt = 0;
            }
            previous = screen;
        }
        if (active) {
            elapsedMs += reversing ? -dt : dt;
            time = (float)(inward ? .26 * elapsedMs / timing.pause : .35 * elapsedMs / timing.resume);
            double end = inward ? timing.pause + timing.delay + timing.fade : timing.resume;
            if (elapsedMs < 0 || elapsedMs >= end) active = false;
        }
        return active;
    }

    float opacity() {
        double x = inward ? (elapsedMs - timing.pause - timing.delay) / Math.max(timing.fade, 1)
                          : (time - .15) / .20;
        x = Math.max(0, Math.min(1, x));
        return (float)(1 - x*x*(3 - 2*x));
    }
}
