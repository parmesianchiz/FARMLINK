import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.swing.*;

class GlassPanel extends JPanel {
    BackgroundPanel bg;

    GlassPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(26, 34, 26, 34));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 40, 40);

        if (bg != null && bg.getBlurred() != null) {
            BufferedImage tmp = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D t = tmp.createGraphics();
            t.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            t.setColor(Color.WHITE);
            t.fill(shape);
            t.setComposite(AlphaComposite.SrcIn);
            t.drawImage(bg.getBlurred(), -getX(), -getY(), null);
            t.dispose();
            g.drawImage(tmp, 0, 0, null);
        }
        g.setColor(new Color(255, 247, 222, 175));
        g.fill(shape);
        g.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 110), 0, h, new Color(255, 255, 255, 5)));
        g.fill(shape);
        g.setStroke(new BasicStroke(1.6f));
        g.setColor(new Color(255, 255, 255, 190));
        g.draw(shape);
        g.dispose();
        super.paintComponent(g0);
    }
}
