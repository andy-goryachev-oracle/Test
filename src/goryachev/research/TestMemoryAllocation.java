package goryachev.research;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

/**
 *
 */
public class TestMemoryAllocation {
    
    private static final double MB = 1024 * 1024;
    private static final ArrayList<byte[]> objects = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        Timer timer = new Timer();
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                iteration();
            }
        };
        timer.schedule(task, 0, 1000);
        Thread.sleep(Long.MAX_VALUE);
    }

    private static void iteration() {        
        Random rnd = new Random();
        for(int i=0; i<10_000; i++) {
            byte[] b = new byte[1 + rnd.nextInt(1_000_000)];
            objects.add(b);
        }
        
        objects.clear();

        System.gc();
        System.gc();
        System.gc();
        Runtime r = Runtime.getRuntime();
        IO.println(MessageFormat.format("max={0,number,.1} free={1,number,.1} total={2,number,.1}",
            r.maxMemory() / MB,
            r.freeMemory() / MB,
            r.totalMemory() / MB
        ));
    }
}
