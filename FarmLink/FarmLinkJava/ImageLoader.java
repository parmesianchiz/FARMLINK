import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;

final class ImageLoader {
    private ImageLoader() { }

    static BufferedImage loadImage(String base) {
        java.util.List<File> dirs = new java.util.ArrayList<>();
        java.util.List<File> starts = new java.util.ArrayList<>();
        starts.add(new File(System.getProperty("user.dir")).getAbsoluteFile());
        try {
            File c = new File(ImageLoader.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            starts.add(c.isFile() ? c.getParentFile() : c);
        } catch (Exception ignored) { }

        for (File s : starts) {
            int up = 0;
            for (File d = s; d != null && up < 4; d = d.getParentFile(), up++) {
                if (!dirs.contains(d)) dirs.add(d);
                File[] kids = d.listFiles(File::isDirectory);
                if (kids != null) {
                    for (File k : kids) {
                        if (k.getName().toLowerCase().contains("farm") && !dirs.contains(k)) dirs.add(k);
                    }
                }
            }
        }
        for (File x : new ArrayList<>(dirs)) {
            File im = new File(x, "images");
            if (im.isDirectory() && !dirs.contains(im)) dirs.add(im);
        }
        for (File d : dirs) {
            File[] files = d.listFiles();
            if (files == null) continue;
            for (File f : files) {
                String n = f.getName().toLowerCase();
                if (f.isFile() && n.startsWith(base)
                        && (n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg"))) {
                    try {
                        BufferedImage img = ImageIO.read(f);
                        if (img != null) return img;
                    } catch (IOException ignored) { }
                }
            }
        }
        System.err.println("Could not find an image starting with \"" + base + "\". Looked in: " + dirs);
        return null;
    }
}
