import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.*;

final class Theme {
    private Theme() { }

    static final Color GREEN = new Color(0x22, 0xC9, 0x40);
    static final Color GREEN_DARK = new Color(0x1B, 0xA8, 0x35);
    static final Color TEXT = new Color(0x1A, 0x1A, 0x1A);
    static final Color MUTED = new Color(0x5A, 0x5A, 0x5A);
    static final Color ERROR = new Color(0xC0, 0x39, 0x2B);

    static final Set<String> FAMILIES = new HashSet<>(Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));

    static Font font(int style, float size) {
        for (String n : new String[]{"Poppins", "Segoe UI", "Helvetica Neue", "Arial"}) {
            if (FAMILIES.contains(n)) return new Font(n, style, 1).deriveFont(size);
        }
        return new Font(Font.SANS_SERIF, style, 1).deriveFont(size);
    }
}
