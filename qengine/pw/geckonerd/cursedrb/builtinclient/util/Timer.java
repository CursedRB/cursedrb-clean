package pw.geckonerd.cursedrb.builtinclient.util;

public class Timer {
    private long time;
    private long lastTrue;
    private long interval;

    public Timer(long intervalMs) {
        time = System.currentTimeMillis();
        lastTrue = System.currentTimeMillis();
        interval = intervalMs;
    }

    public boolean tick() {
        time = System.currentTimeMillis();
        if(time - lastTrue > interval) {
            lastTrue = System.currentTimeMillis();
            return true;
        }
        return false;
    }
    
}