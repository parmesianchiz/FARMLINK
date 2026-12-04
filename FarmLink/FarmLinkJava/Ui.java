import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

final class Ui {
    private Ui() { }

    static final Color DARK = new Color(0x0B, 0x4A, 0x25);
    static final Color BANNER = new Color(0x0F, 0x4D, 0x26);
    static final Color SAGE = new Color(0x9A, 0xAE, 0x96);
    static final Color PAGE = new Color(0xFA, 0xFA, 0xF8);
    static final Color CARD = new Color(0xEC, 0xEF, 0xEA);
    static final Color FORM = new Color(0xC9, 0xD6, 0xC4);
    static final Color GOLD = new Color(0xE9, 0xB0, 0x3A);
    static final Color ORANGE = new Color(0xF5, 0xA6, 0x23);
    static final Color TEXT = new Color(0x1A, 0x1A, 0x1A);
    static final Color GRAY = new Color(0xDA, 0xDA, 0xDA);
    static final Cursor HAND = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);

    static Font f(int style, float size) {
        return Theme.font(style, size);
    }

    static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(f(style, size));
        l.setForeground(color);
        return l;
    }

    static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    static String trunc(String s, int n) {
        if (s == null || s.isEmpty()) return " ";
        s = s.replace("\n", " ");
        return s.length() > n ? s.substring(0, n - 3) + "..." : s;
    }

    static void quality(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    static void onChange(JTextComponent c, Runnable r) {
        c.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { r.run(); }
            public void removeUpdate(DocumentEvent e) { r.run(); }
            public void changedUpdate(DocumentEvent e) { r.run(); }
        });
    }

    static GridBagConstraints row(int y, double weightY) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = y;
        c.weightx = 1;
        c.weighty = weightY;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTH;
        c.insets = new Insets(y == 0 ? 0 : 14, 0, 0, 0);
        return c;
    }

    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    static BufferedImage image(String base) {
        if (CACHE.containsKey(base)) return CACHE.get(base);
        BufferedImage found = null;
        List<File> dirs = new ArrayList<>();
        File d = new File(System.getProperty("user.dir")).getAbsoluteFile();
        for (int up = 0; d != null && up < 4; d = d.getParentFile(), up++) {
            dirs.add(d);
            File[] kids = d.listFiles(File::isDirectory);
            if (kids != null) {
                for (File k : kids) {
                    if (k.getName().toLowerCase().contains("farm")) dirs.add(k);
                }
            }
        }
        for (File x : new ArrayList<>(dirs)) {
            File im = new File(x, "images");
            if (im.isDirectory() && !dirs.contains(im)) dirs.add(im);
        }
        search:
        for (File dir : dirs) {
            File[] files = dir.listFiles();
            if (files == null) continue;
            for (File fl : files) {
                String n = fl.getName().toLowerCase();
                if (fl.isFile() && n.startsWith(base)
                        && (n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg"))) {
                    try { found = ImageIO.read(fl); } catch (Exception ignored) { }
                    if (found != null) break search;
                }
            }
        }
        CACHE.put(base, found);
        return found;
    }

    static BufferedImage scale(BufferedImage src, int targetW) {
        int targetH = Math.max(1, targetW * src.getHeight() / src.getWidth());
        BufferedImage cur = src;
        int w = src.getWidth(), h = src.getHeight();
        while (w / 2 >= targetW) {
            w /= 2;
            h /= 2;
            cur = step(cur, w, h);
        }
        return step(cur, targetW, targetH);
    }

    private static BufferedImage step(BufferedImage s, int w, int h) {
        BufferedImage o = new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = o.createGraphics();
        quality(g);
        g.drawImage(s, 0, 0, o.getWidth(), o.getHeight(), null);
        g.dispose();
        return o;
    }

    static class Round extends JPanel {
        Color fill;
        int arc;
        boolean shadow;

        Round(Color fill, int arc, boolean shadow) {
            this.fill = fill;
            this.arc = arc;
            this.shadow = shadow;
            setOpaque(false);
            pad(0, 0, 0, 0);
        }

        Round pad(int top, int left, int bottom, int right) {
            int s = shadow ? 5 : 0;
            setBorder(BorderFactory.createEmptyBorder(top, left, bottom + s, right + s));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            quality(g);
            int s = shadow ? 5 : 0;
            int w = getWidth() - s, h = getHeight() - s;
            for (int i = s; i > 0; i--) {
                g.setColor(new Color(0, 0, 0, 14));
                g.fillRoundRect(i, i, w, h, arc, arc);
            }
            g.setColor(fill);
            g.fillRoundRect(0, 0, w, h, arc, arc);
            g.dispose();
        }
    }

    static class Btn extends JButton {
        Color bg;
        int arc = 10;
        private boolean hover;

        Btn(String text, Color bg, Color fg, float size) {
            super(text);
            this.bg = bg;
            setFont(f(Font.BOLD, size));
            setForeground(fg);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(HAND);
            setMargin(new Insets(4, 12, 4, 12));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            quality(g);
            g.setColor(hover ? bg.darker() : bg);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    static class Field extends JTextField {
        private final String hint;
        private final Color bg;

        Field(String hint) { this(hint, GRAY); }

        Field(String hint, Color bg) {
            this.hint = hint;
            this.bg = bg;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setFont(f(Font.PLAIN, 12));
            setForeground(TEXT);
            setCaretColor(TEXT);
            setPreferredSize(new Dimension(100, 32));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            quality(g);
            g.setColor(bg);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g.dispose();
            super.paintComponent(g0);
            if (getText().isEmpty()) {
                Graphics2D h = (Graphics2D) g0.create();
                quality(h);
                h.setColor(new Color(0x8A8A8A));
                h.setFont(getFont());
                FontMetrics fm = h.getFontMetrics();
                h.drawString(hint, getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                h.dispose();
            }
        }
    }

    static class Photo extends JComponent {
        BufferedImage img;
        Color color = GRAY;
        String text = "";
        int arc = 10;
        private BufferedImage cache, cacheSrc;
        private int cacheW;

        Photo set(Product p) {
            img = p.photo();
            color = p.color;
            text = p.name;
            repaint();
            return this;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            quality(g);
            int w = getWidth(), h = getHeight();
            g.setClip(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
            if (img != null) {
                double s = Math.max((double) w / img.getWidth(), (double) h / img.getHeight());
                int dw = (int) Math.ceil(img.getWidth() * s), dh = (int) Math.ceil(img.getHeight() * s);
                if (cache == null || cacheSrc != img || cacheW != dw) {
                    cache = scale(img, dw);
                    cacheSrc = img;
                    cacheW = dw;
                }
                g.drawImage(cache, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
            } else {
                g.setPaint(new GradientPaint(0, 0, color.brighter(), w, h, color.darker()));
                g.fillRect(0, 0, w, h);
                String t = text.isEmpty() ? "" : text.substring(0, 1).toUpperCase();
                g.setColor(new Color(255, 255, 255, 210));
                g.setFont(f(Font.BOLD, Math.max(10, h / 2.4f)));
                FontMetrics fm = g.getFontMetrics();
                g.drawString(t, (w - fm.stringWidth(t)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
            }
            g.dispose();
        }
    }

    static class LogoView extends JComponent {
        private BufferedImage cache;
        private int cacheW;

        LogoView(int width) {
            BufferedImage l = image("logo");
            int h = l == null ? width / 3 : width * l.getHeight() / l.getWidth();
            Dimension d = new Dimension(width, h);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            quality(g);
            BufferedImage l = image("logo");
            if (l == null) {
                g.setColor(DARK);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g.setColor(Color.WHITE);
                g.setFont(f(Font.BOLD, getHeight() * 0.4f));
                g.drawString("FARMLINK", 10, (int) (getHeight() * 0.65));
            } else {
                int pw = (int) Math.round(getWidth() * g.getTransform().getScaleX());
                if (cache == null || cacheW != pw) {
                    cache = scale(l, pw);
                    cacheW = pw;
                }
                g.drawImage(cache, 0, 0, getWidth(), getHeight(), null);
            }
            g.dispose();
        }
    }

    static class Glyph extends JComponent {
        private final String kind;
        private final Color color;

        Glyph(String kind, Color color, int size) {
            this.kind = kind;
            this.color = color;
            Dimension d = new Dimension(size, size);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            quality(g);
            double s = Math.min(getWidth(), getHeight()) / 24.0;
            g.scale(s, s);
            g.setColor(color);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (kind) {
                case "grid":
                    for (int i = 0; i < 2; i++)
                        for (int j = 0; j < 2; j++)
                            g.draw(new RoundRectangle2D.Double(3 + i * 11, 3 + j * 11, 7, 7, 2, 2));
                    break;
                case "box": {
                    Path2D p = new Path2D.Double();
                    p.moveTo(12, 2); p.lineTo(21, 7); p.lineTo(21, 17);
                    p.lineTo(12, 22); p.lineTo(3, 17); p.lineTo(3, 7); p.closePath();
                    g.draw(p);
                    g.draw(new Line2D.Double(3, 7, 12, 12));
                    g.draw(new Line2D.Double(21, 7, 12, 12));
                    g.draw(new Line2D.Double(12, 12, 12, 22));
                    break;
                }
                case "cart": {
                    Path2D p = new Path2D.Double();
                    p.moveTo(2, 3); p.lineTo(5, 3); p.lineTo(8, 15);
                    p.lineTo(19, 15); p.lineTo(21, 7); p.lineTo(6, 7);
                    g.draw(p);
                    g.draw(new Ellipse2D.Double(7.5, 18.5, 3, 3));
                    g.draw(new Ellipse2D.Double(16.5, 18.5, 3, 3));
                    break;
                }
                case "user":
                    g.draw(new Ellipse2D.Double(8, 4, 8, 8));
                    g.draw(new Arc2D.Double(4, 14, 16, 16, 0, 180, Arc2D.OPEN));
                    break;
                case "bell":
                    g.draw(new Arc2D.Double(6, 3, 12, 12, 0, 180, Arc2D.OPEN));
                    g.draw(new Line2D.Double(6, 9, 6, 17));
                    g.draw(new Line2D.Double(18, 9, 18, 17));
                    g.draw(new Line2D.Double(3, 17, 21, 17));
                    g.draw(new Arc2D.Double(10, 18, 4, 4, 180, 180, Arc2D.OPEN));
                    break;
                case "gear":
                    g.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f,
                            new float[]{2.2f, 2.2f}, 0));
                    g.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                    g.setStroke(new BasicStroke(2f));
                    g.draw(new Ellipse2D.Double(5.5, 5.5, 13, 13));
                    g.draw(new Ellipse2D.Double(9.5, 9.5, 5, 5));
                    break;
                case "info":
                    g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                    g.setFont(new Font("Arial", Font.BOLD, 15));
                    g.drawString("i", 10, 18);
                    break;
                default:
                    break;
            }
            g.dispose();
        }
    }

    static Round iconButton(String kind, Consumer<Component> action) {
        Round r = new Round(new Color(0xEE, 0xF1, 0xEC), 10, false);
        r.setLayout(new GridBagLayout());
        r.add(new Glyph(kind, DARK, 18));
        r.setPreferredSize(new Dimension(34, 30));
        r.setCursor(HAND);
        r.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { action.accept(r); }
        });
        return r;
    }

    /**
     * The MESSAGES card for the right-hand sidebar. It shows the latest conversation
     * and opens the chat window (ChatDialog) where users can message each other.
     * myRole is "Farmer" or "Buyer".
     */
    static Round messagesCard(Window owner, String myName, String myEmail, String myRole) {
        Round card = new Round(CARD, 12, true).pad(12, 14, 14, 14);
        card.setLayout(new BorderLayout(0, 8));
        card.add(label("MESSAGES", Font.BOLD, 14, DARK), BorderLayout.NORTH);

        JLabel who = label(" ", Font.BOLD, 11, DARK);
        JLabel preview = label(" ", Font.PLAIN, 11, TEXT);
        Round bubble = new Round(GRAY, 8, false).pad(8, 10, 8, 10);
        bubble.setLayout(new GridLayout(2, 1, 0, 3));
        bubble.setPreferredSize(new Dimension(100, 52));
        bubble.setCursor(HAND);
        bubble.add(who);
        bubble.add(preview);
        card.add(bubble, BorderLayout.CENTER);

        Runnable refresh = () -> {
            Store.Msg last = Store.last(myEmail);
            if (last == null) {
                who.setText(myRole.equals("Farmer") ? "No messages yet" : "Message a farmer");
                preview.setText(myRole.equals("Farmer") ? "Buyers will appear here" : "Tap to start chatting");
            } else {
                boolean mine = last.from.equals(myEmail);
                String other = mine ? last.to : last.from;
                who.setText(trunc(UserStore.nameOf(other), 28));
                preview.setText(trunc((mine ? "You: " : "") + last.text, 28));
            }
        };
        refresh.run();

        ChatDialog[] dlg = new ChatDialog[1];
        Runnable open = () -> {
            if (dlg[0] == null || !dlg[0].isDisplayable()) {
                dlg[0] = new ChatDialog(owner, myName, myEmail, myRole, refresh);
            }
            dlg[0].setVisible(true);
            dlg[0].toFront();
        };

        Btn openBtn = new Btn("Open Messages", DARK, Color.WHITE, 11);
        openBtn.addActionListener(e -> open.run());
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        btnRow.setOpaque(false);
        btnRow.add(openBtn);
        card.add(btnRow, BorderLayout.SOUTH);

        bubble.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { open.run(); }
        });

        // keep the preview fresh while the page is open
        Timer t = new Timer(2000, e -> refresh.run());
        t.start();
        owner.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) { t.stop(); }
        });
        return card;
    }
}
