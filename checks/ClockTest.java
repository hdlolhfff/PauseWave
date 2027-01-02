package dev.ethyck.pausewave;
import static dev.ethyck.pausewave.Transition.ScreenType.*;
public class ClockTest {
    static long t;
    static Transition clock = new Transition();
    static boolean step(Transition.ScreenType s) {
        boolean a=clock.update(s,t+=10000000L);
        if(a) assert clock.opacity()>=0 && clock.opacity()<=1;
        return a;
    }
    public static void main(String[] args) {
        Transition.Timing defaults = Transition.Timing.DEFAULT;
        assert defaults.pause() == 300 && defaults.delay() == 160 && defaults.fade() == 350 && defaults.resume() == 580;
        assert WaveClient.DEFAULT_PIXEL_SIZE == 3 && WaveClient.DEFAULT_PIXELATE;
        assert !step(GAME);
        assert step(PAUSE) && clock.inward;
        for(int i=0;i<10;i++)assert step(PAUSE);
        float before=clock.time;
        assert step(GAME) && clock.time<before;
        assert step(PAUSE) && Math.abs(clock.time-before)<0.0001;
        for(int i=0;i<20;i++)assert step(PAUSE);
        assert Math.abs(clock.time - .26f) < .0001 && clock.opacity() == 1f;
        for(int i=0;i<16;i++)assert step(PAUSE) && clock.opacity() == 1f;
        for(int i=0;i<34;i++){
            float prev=clock.opacity();
            assert step(PAUSE) && clock.opacity() < prev;
        }
        assert clock.opacity()<.005f;
        step(PAUSE);
        assert !step(PAUSE);
        assert !step(OTHER);
        assert !step(PAUSE);
        assert step(GAME) && !clock.inward;
        for(int i=0;i<57;i++)assert step(GAME);
        assert !step(GAME);
        assert !step(OTHER);
        assert !step(GAME);
        assert step(PAUSE);
        assert !step(OTHER);
        for(int hz:new int[]{20,30,60,90,120,144,240}) {
            Transition wave = new Transition();
            long ns = 1_000_000_000L/hz;
            wave.update(GAME,0);
            float reveal = -1;
            int frame=0;
            while(wave.update(PAUSE,ns*(frame+1))){
                if(wave.time <= .26f) assert wave.opacity()==1f;
                if(wave.opacity()<1 && reveal<0) reveal = frame*ns*1e-9f;
                assert ++frame < hz;
            }
            assert reveal >= .459f && reveal <= .461f+1f/hz;
            assert Math.abs(frame*ns*1e-9f-.81f) <= 1f/hz+.0001f;
            System.out.printf("%d FPS first fade %.3f s, menu %.3f s%n",hz,reveal,frame*ns*1e-9f);
        }
        for (int pause : new int[]{100,300,600,1500})
            for (int delay : new int[]{0,160,600})
                for (int fade : new int[]{0,350,1000})
                    for (int resume : new int[]{100,350,580,1500}) {
                        Transition test = new Transition();
                        Transition.Timing timing = new Transition.Timing(pause, delay, fade, resume);
                        long ms = 1_000_000L;
                        int menu = pause + delay + fade;
                        test.update(GAME, 0);
                        for (int i=0; i<=menu; i+=10) {
                            boolean visible = test.update(PAUSE, (i+10)*ms, () -> timing);
                            assert visible == (i < menu);
                            if (visible && i<=pause+delay) assert test.opacity()==1f;
                            if (i==pause) assert Math.abs(test.time-.26)<.0001;
                        }
                        for (int i=0; i<=resume; i+=10) {
                            boolean visible = test.update(GAME, (menu+i+20)*ms, () -> timing);
                            assert visible == (i < resume);
                            assert Math.abs(test.time-.35*i/resume)<.0001;
                        }
                    }
        System.out.println("Transition checks passed, including 144 slider combinations");
    }
}
