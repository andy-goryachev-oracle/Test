package goryachev.research;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import javax.imageio.ImageIO;

/**
 *
 */
public class TestImageIOMemoryAllocation {
    
    private static final double MB = 1024 * 1024;
    
    public static void main(String[] args) throws Exception {
        ImageIO.setUseCache(false);
        
        int count = 1000;
        for(int i=0; i<count; i++) {
            processFile();
            if((i % 100) == 0) {
                stat();
            }
        }
    }

    private static void processFile() throws Exception {
        Path path = Path.of("work/jpeg.jpg");
        byte[] b = Files.readAllBytes(path);
        ByteArrayInputStream in = new ByteArrayInputStream(b);
        BufferedImage im = ImageIO.read(in);
        
        // unsharpen image
        var cm = im.getColorModel();
        new BufferedImage(cm, cm.createCompatibleWritableRaster(im.getWidth(), im.getHeight()), cm.isAlphaPremultiplied(), null);
    }

    private static void stat() {        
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
