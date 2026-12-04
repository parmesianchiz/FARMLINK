import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.Arrays;
import javax.swing.*;

class BackgroundPanel extends JPanel {
    private final BufferedImage source = ImageLoader.loadImage("background");
    private final BufferedImage logo = ImageLoader.loadImage("logo");
    private BufferedImage scaled, blurred, logoScaled;
    private int cw = -1, ch = -1, logoW = -1;
    final JPanel glass;

    BackgroundPanel(JPanel glass) {
        this.glass = glass;
        setLayout(null);
        add(glass);
    }

    BufferedImage getBlurred() {
        ensure();
        return blurred;
    }

    @Override
    public void doLayout() {
        int w = getWidth(), h = getHeight();
        int gw = Math.max(350, Math.min(410, (int) (w * 0.28)));
        int gh = Math.min(h - 60, 600);
        int gx = w - gw - (int) (w * 0.045);
        glass.setBounds(Math.max(gx, 20), (h - gh) / 2, gw, gh);
    }

    private void ensure() {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0 || (w == cw && h == ch)) return;
        cw = w;
        ch = h;

        scaled = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = scaled.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        if (source != null) {
            double s = Math.max((double) w / source.getWidth(), (double) h / source.getHeight());
            int dw = (int) Math.ceil(source.getWidth() * s), dh = (int) Math.ceil(source.getHeight() * s);
            g.drawImage(source, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
        } else {
            g.setPaint(new GradientPaint(0, 0, new Color(0x4A90D9), 0, h, new Color(0x6BBF59)));
            g.fillRect(0, 0, w, h);
        }
        g.dispose();

        int sw = Math.max(1, w / 6), sh = Math.max(1, h / 6);
        BufferedImage small = new BufferedImage(sw, sh, BufferedImage.TYPE_INT_RGB);
        Graphics2D sg = small.createGraphics();
        sg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        sg.drawImage(scaled, 0, 0, sw, sh, null);
        sg.dispose();
        float[] k = new float[25];
        Arrays.fill(k, 1f / 25f);
        ConvolveOp op = new ConvolveOp(new Kernel(5, 5, k), ConvolveOp.EDGE_NO_OP, null);
        small = op.filter(small, null);
        small = op.filter(small, null);
        blurred = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D bg = blurred.createGraphics();
        bg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        bg.drawImage(small, 0, 0, w, h, null);
        bg.dispose();
    }

    private static BufferedImage resize(BufferedImage src, int targetW) {
        int targetH = Math.max(1, targetW * src.getHeight() / src.getWidth());
        BufferedImage cur = src;
        int w = cur.getWidth(), h = cur.getHeight();
        while (w / 2 >= targetW) {
            w /= 2;
            h /= 2;
            cur = step(cur, w, h);
        }
        return step(cur, targetW, targetH);
    }

    private static BufferedImage step(BufferedImage s, int w, int h) {
        BufferedImage o = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = o.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(s, 0, 0, w, h, null);
        g.dispose();
        return o;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        ensure();
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (scaled != null) g.drawImage(scaled, 0, 0, null);

        int lw = Math.max(150, Math.min(250, (int) (getWidth() * 0.17)));
        int lx = 28, ly = 22;
        if (logo != null) {
            double sc = g.getTransform().getScaleX();
            int pw = (int) Math.round(lw * sc);
            int lh = lw * logo.getHeight() / logo.getWidth();
            if (logoScaled == null || logoW != pw) {
                logoScaled = resize(logo, pw);
                logoW = pw;
            }
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.drawImage(logoScaled, lx, ly, lw, lh, null);
        } else {
            g.setColor(new Color(0x0B, 0x4A, 0x25));
            g.fillRoundRect(lx, ly, lw, lw / 3, 24, 24);
            g.setColor(Color.WHITE);
            g.setFont(Theme.font(Font.BOLD, lw / 7f));
            g.drawString("FARMLINK", lx + 20, ly + lw / 5);
        }
        g.dispose();
    }
}
