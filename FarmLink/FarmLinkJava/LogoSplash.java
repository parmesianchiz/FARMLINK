import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.function.Consumer;
import javax.swing.*;

/**
 * Logo animation shown right after login: the logo fades in, stays for a few seconds,
 * then zooms in and fades out before the farmer / buyer page opens (about 4 seconds total).
 */
class LogoSplash extends JFrame {
    private static final int FADE_IN = 600;     // ms
    private static final int HOLD_END = 3000;   // ms, logo stays until here
    private static final int TOTAL = 4000;      // ms, zoom-out finishes here

    private final BufferedImage logo = Ui.image("logo");
    private final BufferedImage base;
    private final long start = System.currentTimeMillis();
    private final Timer timer;

    private JFrame page;
    private final java.util.function.Supplier<JFrame> builder;
    private final Consumer<JFrame> afterShown;
    private final Rectangle bounds;
    private final int state;

    static void play(Rectangle bounds, int state, java.util.function.Supplier<JFrame> builder,
                     Consumer<JFrame> afterShown) {
        new LogoSplash(bounds, state, builder, afterShown);
    }

    private LogoSplash(Rectangle bounds, int state, java.util.function.Supplier<JFrame> builder,
                       Consumer<JFrame> afterShown) {
        super("FarmLink");
        this.bounds = bounds;
        this.state = state;
        this.builder = builder;
        this.afterShown = afterShown;
        base = logo == null ? null : Ui.scale(logo, 900);
        setUndecorated(true);
        JPanel canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g0) {
                paintSplash((Graphics2D) g0.create(), getWidth(), getHeight());
            }
        };
        canvas.setBackground(Ui.PAGE);
        setContentPane(canvas);
        setBounds(bounds);
        setExtendedState(state);
        setVisible(true);

        // build the next page while the logo is on screen
        SwingUtilities.invokeLater(() -> page = builder.get());

        timer = new Timer(16, e -> {
            canvas.repaint();
            if (System.currentTimeMillis() - start >= TOTAL) {
                ((Timer) e.getSource()).stop();
                openPage();
            }
        });
        timer.start();
    }

    private void openPage() {
        if (page == null) page = builder.get();
        page.setBounds(bounds);
        page.setExtendedState(state);
        page.setVisible(true);      // the page appears first...
        dispose();                  // ...then the logo screen goes away, so nothing flashes in between
        afterShown.accept(page);
    }

    private void paintSplash(Graphics2D g, int w, int h) {
        Ui.quality(g);
        g.setColor(Ui.PAGE);
        g.fillRect(0, 0, w, h);

        long t = System.currentTimeMillis() - start;
        double alpha, scale;
        if (t < FADE_IN) {
            double k = t / (double) FADE_IN;
            double ease = 1 - (1 - k) * (1 - k);
            alpha = k;
            scale = 0.8 + 0.2 * ease;
        } else if (t < HOLD_END) {
            alpha = 1;
            scale = 1.0 + 0.05 * (t - FADE_IN) / (double) (HOLD_END - FADE_IN);   // gentle drift
        } else {
            double k = Math.min(1.0, (t - HOLD_END) / (double) (TOTAL - HOLD_END));
            alpha = 1 - k;
            scale = 1.05 + 2.0 * k * k;                                            // zoom in
        }
        alpha = Math.max(0, Math.min(1, alpha));
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) alpha));

        double lw = Math.max(320, w * 0.33) * scale;
        int cx = w / 2, cy = h / 2;
        if (base != null) {
            double lh = lw * base.getHeight() / base.getWidth();
            g.drawImage(base, (int) (cx - lw / 2), (int) (cy - lh / 2), (int) lw, (int) lh, null);
        } else {
            g.setColor(Ui.DARK);
            g.setFont(Ui.f(Font.BOLD, (float) (64 * scale)));
            FontMetrics fm = g.getFontMetrics();
            String s = "FARMLINK";
            g.drawString(s, cx - fm.stringWidth(s) / 2, cy + fm.getAscent() / 3);
        }
        g.dispose();
    }
}
