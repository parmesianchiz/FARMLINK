import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.List;
import javax.swing.*;

/**
 * The guided tutorial. It dims the whole window, cuts a glowing hole around the button being
 * explained, and shows a small card with the explanation and Back / Next buttons.
 */
class TourOverlay extends JComponent {

    private final JFrame frame;
    private final List<TourStep> steps;
    private final Runnable onFinish;
    private final Component oldGlass;
    private boolean tagalog;
    private int index = 0;
    private Rectangle hole = null;
    private float pulse = 0f;
    private final Timer pulseTimer;

    private final Ui.Round card = new Ui.Round(Color.WHITE, 18, true).pad(14, 18, 14, 18);
    private final JLabel counter = Ui.label(" ", Font.BOLD, 11, new Color(0x6B, 0x7F, 0x68));
    private final JLabel title = Ui.label(" ", Font.BOLD, 16, Ui.DARK);
    private final JLabel text = Ui.label(" ", Font.PLAIN, 12, Ui.TEXT);
    private final Ui.Btn enBtn = new Ui.Btn("English", Ui.DARK, Color.WHITE, 10);
    private final Ui.Btn tlBtn = new Ui.Btn("Tagalog", Ui.CARD, Ui.DARK, 10);
    private final Ui.Btn backBtn = new Ui.Btn("Back", Ui.CARD, Ui.DARK, 12);
    private final Ui.Btn nextBtn = new Ui.Btn("Next", Ui.DARK, Color.WHITE, 12);
    private final JLabel skip = new JLabel("Skip tutorial");

    TourOverlay(JFrame frame, List<TourStep> steps, boolean tagalog, Runnable onFinish) {
        this.frame = frame;
        this.steps = steps;
        this.tagalog = tagalog;
        this.onFinish = onFinish;
        this.oldGlass = frame.getGlassPane();

        setLayout(null);
        setOpaque(false);
        // swallow clicks so the page underneath cannot be used during the tutorial
        addMouseListener(new MouseAdapter() { });
        addMouseMotionListener(new MouseMotionAdapter() { });
        addMouseWheelListener(e -> { });
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) { layoutStep(); }
        });

        card.setLayout(new BorderLayout(0, 8));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(counter, BorderLayout.WEST);
        JPanel langs = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        langs.setOpaque(false);
        enBtn.setPreferredSize(new Dimension(64, 22));
        tlBtn.setPreferredSize(new Dimension(64, 22));
        enBtn.addActionListener(e -> { this.tagalog = false; renderCard(); layoutStep(); });
        tlBtn.addActionListener(e -> { this.tagalog = true; renderCard(); layoutStep(); });
        langs.add(enBtn);
        langs.add(tlBtn);
        top.add(langs, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        JPanel mid = new JPanel();
        mid.setOpaque(false);
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.setAlignmentX(Component.LEFT_ALIGNMENT);
        mid.add(title);
        mid.add(Box.createVerticalStrut(6));
        mid.add(text);
        card.add(mid, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        skip.setFont(Ui.f(Font.PLAIN, 11));
        skip.setForeground(new Color(0x6B, 0x7F, 0x68));
        skip.setCursor(Ui.HAND);
        skip.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { finish(); }
        });
        bottom.add(skip, BorderLayout.WEST);
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        nav.setOpaque(false);
        backBtn.setPreferredSize(new Dimension(80, 30));
        nextBtn.setPreferredSize(new Dimension(86, 30));
        backBtn.addActionListener(e -> {
            if (index > 0) { index--; showStep(); }
        });
        nextBtn.addActionListener(e -> {
            if (index < steps.size() - 1) { index++; showStep(); }
            else finish();
        });
        nav.add(backBtn);
        nav.add(nextBtn);
        bottom.add(nav, BorderLayout.EAST);
        card.add(bottom, BorderLayout.SOUTH);
        add(card);

        pulseTimer = new Timer(45, e -> {
            pulse = (pulse + 0.04f) % 1f;
            if (hole != null) {
                Rectangle r = new Rectangle(hole);
                r.grow(20, 20);
                repaint(r);
            }
        });
    }

    void start() {
        frame.setGlassPane(this);
        setVisible(true);
        frame.getRootPane().validate();
        index = 0;
        pulseTimer.start();
        showStep();
    }

    private void finish() {
        pulseTimer.stop();
        setVisible(false);
        frame.setGlassPane(oldGlass);
        oldGlass.setVisible(false);
        if (onFinish != null) onFinish.run();
    }

    private void showStep() {
        TourStep st = steps.get(index);
        if (st.before != null) st.before.run();
        renderCard();
        layoutStep();
        SwingUtilities.invokeLater(this::layoutStep);
    }

    private static void styleLang(Ui.Btn b, boolean selected) {
        b.bg = selected ? Ui.DARK : Ui.CARD;
        b.setForeground(selected ? Color.WHITE : Ui.DARK);
        b.repaint();
    }

    private void renderCard() {
        TourStep st = steps.get(index);
        String t = tagalog ? st.titleTl : st.titleEn;
        String d = tagalog ? st.textTl : st.textEn;
        counter.setText((tagalog ? "Hakbang " : "Step ") + (index + 1) + (tagalog ? " ng " : " of ") + steps.size());
        title.setText("<html><div style='width:300px'>" + Ui.esc(t) + "</div></html>");
        text.setText("<html><div style='width:300px'>" + Ui.esc(d) + "</div></html>");
        boolean last = index == steps.size() - 1;
        nextBtn.setText(last ? (tagalog ? "Tapos na" : "Finish") : (tagalog ? "Susunod" : "Next"));
        backBtn.setText(tagalog ? "Bumalik" : "Back");
        backBtn.setVisible(index > 0);
        skip.setText(tagalog ? "Laktawan ang tutorial" : "Skip tutorial");
        styleLang(enBtn, !tagalog);
        styleLang(tlBtn, tagalog);
    }

    private void layoutStep() {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        TourStep st = steps.get(index);

        Rectangle union = null;
        for (Component c : st.targets) {
            if (c == null || !c.isShowing() || c.getParent() == null) continue;
            Rectangle r = SwingUtilities.convertRectangle(c.getParent(), c.getBounds(), this);
            union = union == null ? r : union.union(r);
        }
        hole = null;
        if (union != null) {
            union.grow(6, 6);
            Rectangle clipped = union.intersection(new Rectangle(0, 0, w, h));
            if (!clipped.isEmpty()) hole = clipped;
        }

        card.revalidate();
        Dimension d = card.getPreferredSize();
        card.setSize(d);
        card.validate();
        card.setLocation(place(d, w, h));
        repaint();
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private Point place(Dimension d, int w, int h) {
        if (hole == null) return new Point((w - d.width) / 2, (h - d.height) / 2);
        int gap = 14;
        int cx = clamp(hole.x + hole.width / 2 - d.width / 2, 12, Math.max(12, w - d.width - 12));
        int cy = clamp(hole.y + hole.height / 2 - d.height / 2, 12, Math.max(12, h - d.height - 12));
        Point[] tries = {
            new Point(cx, hole.y + hole.height + gap),   // below
            new Point(cx, hole.y - d.height - gap),      // above
            new Point(hole.x - d.width - gap, cy),       // left
            new Point(hole.x + hole.width + gap, cy)     // right
        };
        for (Point p : tries) {
            if (p.x >= 8 && p.y >= 8 && p.x + d.width <= w - 8 && p.y + d.height <= h - 8) return p;
        }
        return new Point(cx, h - d.height - 16);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Ui.quality(g);
        Area dim = new Area(new Rectangle(0, 0, getWidth(), getHeight()));
        RoundRectangle2D.Float ring = null;
        if (hole != null) {
            ring = new RoundRectangle2D.Float(hole.x, hole.y, hole.width, hole.height, 18, 18);
            dim.subtract(new Area(ring));
        }
        g.setColor(new Color(0, 0, 0, 160));
        g.fill(dim);
        if (ring != null) {
            g.setStroke(new BasicStroke(3f));
            g.setColor(Ui.GOLD);
            g.draw(ring);
            float grow = pulse * 12f;
            int alpha = Math.max(0, (int) (180 * (1f - pulse)));
            g.setColor(new Color(0xE9, 0xB0, 0x3A, alpha));
            g.draw(new RoundRectangle2D.Float(hole.x - grow, hole.y - grow,
                    hole.width + 2 * grow, hole.height + 2 * grow, 18 + grow, 18 + grow));
        }
        g.dispose();
    }
}
