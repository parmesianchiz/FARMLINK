import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

class ConsumerPage extends JFrame implements TourHost {

    private final String userName;
    private final String userEmail;
    private final JPanel cells = new JPanel(new GridLayout(0, 5, 12, 12));
    private final SearchBox search = new SearchBox();
    private final Drop catBtn = new Drop("Category");
    private final Drop priceBtn = new Drop("Price Range");
    private final JPopupMenu suggest = new JPopupMenu();
    private final List<Product> cart = new ArrayList<>();
    // Filled in once the buyer actually places orders, e.g. "Order #01 - Out for Delivery".
    private final List<String> myOrders = new ArrayList<>();
    private String category = "All";
    private int minPrice = 0, maxPrice = 300;
    private boolean quiet = false;

    // pieces the guided tutorial points at
    private Ui.Round cartIcon, userIcon, bellIcon, infoIcon, gearIcon, ordersCard, messagesBox;
    private JScrollPane gridScroll;

    public ConsumerPage(String userName, String userEmail) {
        super("FarmLink - Marketplace");
        this.userName = userName;
        this.userEmail = userEmail;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.PAGE);
        root.add(buildMain(), BorderLayout.CENTER);
        root.add(buildSidebar(), BorderLayout.EAST);
        root.setPreferredSize(new Dimension(1280, 720));
        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);
        apply();
    }

    void offerTour() {
        // Waits 1.5 seconds after the page shows, then pops up. The language popup has a Skip button.
        Timer wait = new Timer(1500, e -> {
            if (!isDisplayable()) return;
            Boolean tl = TourLanguageDialog.ask(this);
            if (tl != null) startTour(tl);
        });
        wait.setRepeats(false);
        wait.start();
    }

    @Override
    public void startTour(boolean tagalog) {
        List<TourStep> s = new ArrayList<>();
        s.add(new TourStep(null, "Search Products",
                "Type a product name here. Suggestions appear as you type. Click one to choose it.",
                "Maghanap ng Produkto",
                "I-type dito ang pangalan ng produkto. Lalabas ang mga suhestiyon habang nagta-type ka. I-click ang isa para piliin ito.",
                search));
        s.add(new TourStep(null, "Category Filter",
                "Click Category to show only one kind of product, such as Fruits, Vegetables or Dairy.",
                "Filter ng Kategorya",
                "I-click ang Category para ipakita lang ang isang uri ng produkto, tulad ng Fruits, Vegetables, o Dairy.",
                catBtn));
        s.add(new TourStep(null, "Price Range",
                "Click Price Range and move the Min and Max sliders to set how much you want to spend.",
                "Saklaw ng Presyo",
                "I-click ang Price Range at galawin ang Min at Max na slider para itakda ang gusto mong halaga.",
                priceBtn));
        s.add(new TourStep(null, "Product Cards",
                "Products posted by farmers appear here. Click ADD TO CART on a card to put it in your cart.",
                "Mga Product Card",
                "Dito lalabas ang mga produktong inilagay ng mga magsasaka. I-click ang ADD TO CART sa card para ilagay ito sa iyong cart.",
                gridScroll));
        s.add(new TourStep(null, "Your Cart",
                "Click the cart icon to see the products you added and the total price.",
                "Ang Iyong Cart",
                "I-click ang icon ng cart para makita ang mga produktong idinagdag mo at ang kabuuang presyo.",
                cartIcon));
        s.add(new TourStep(null, "My Orders",
                "Your orders will be listed here with their progress. Click View All to see them all.",
                "Aking mga Order",
                "Dito ililista ang iyong mga order kasama ang progress nito. I-click ang View All para makita ang lahat.",
                ordersCard));
        s.add(new TourStep(null, "Message Farmers",
                "Click Open Messages, choose a farmer from the list, type your message and press Send.",
                "Mag-message sa mga Magsasaka",
                "I-click ang Open Messages, pumili ng magsasaka sa listahan, i-type ang mensahe, at pindutin ang Send.",
                messagesBox));
        s.add(new TourStep(null, "Your Account Menu",
                "Click the person icon to see your name and to Log out.",
                "Menu ng Account",
                "I-click ang icon ng tao para makita ang iyong pangalan at para mag-Log out.",
                userIcon));
        s.add(new TourStep(null, "Notifications",
                "The bell shows your notifications. When there is nothing new, it tells you that you are all caught up.",
                "Mga Notification",
                "Ipinapakita ng kampana ang iyong mga notification. Kapag walang bago, makikita mong napapanahon ka na.",
                bellIcon));
        s.add(new TourStep(null, "How to Use",
                "The i button opens the guide with step-by-step instructions in English or Tagalog. You can start this tutorial again from there.",
                "Paano Gamitin",
                "Ang button na i ay nagbubukas ng gabay na may mga hakbang sa English o Tagalog. Dito mo rin maaaring simulan ulit ang tutorial na ito.",
                infoIcon));
        s.add(new TourStep(null, "Settings",
                "The gear opens Settings, where you can see your account details, find help links, and learn about FarmLink.",
                "Settings",
                "Ang gear ay nagbubukas ng Settings kung saan makikita mo ang detalye ng iyong account, mga link ng tulong, at impormasyon tungkol sa FarmLink.",
                gearIcon));
        new TourOverlay(this, s, tagalog, null).start();
    }

    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout(0, 10));
        main.setOpaque(false);
        main.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 14));

        JPanel head = new JPanel(new BorderLayout(0, 12));
        head.setOpaque(false);
        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoRow.setOpaque(false);
        logoRow.add(new Ui.LogoView(140));
        head.add(logoRow, BorderLayout.NORTH);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(Ui.label("Marketplace", Font.BOLD, 28, Ui.DARK), BorderLayout.WEST);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);
        filters.add(search);
        filters.add(catBtn);
        filters.add(priceBtn);
        bar.add(filters, BorderLayout.EAST);
        head.add(bar, BorderLayout.SOUTH);
        main.add(head, BorderLayout.NORTH);

        GridHost host = new GridHost();
        host.setLayout(new BorderLayout());
        host.setOpaque(false);
        cells.setOpaque(false);
        host.add(cells, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(host, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        gridScroll = sp;
        main.add(sp, BorderLayout.CENTER);

        suggest.setFocusable(false);
        Ui.onChange(search, () -> {
            if (quiet) return;
            apply();
            showSuggestions();
        });
        catBtn.addActionListener(e -> categoryMenu());
        priceBtn.addActionListener(e -> priceMenu());
        return main;
    }

    private void showNotifications(Component anchor) {
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createEmptyBorder());
        popup.setBackground(Ui.CARD);
        Ui.Round panel = new Ui.Round(Ui.CARD, 12, true).pad(13, 15, 13, 15);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(260, 112));
        JLabel title = Ui.label("NOTIFICATIONS", Font.BOLD, 13, Ui.DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(10));
        Ui.Round message = new Ui.Round(new Color(0xD8, 0xE1, 0xD4), 8, false).pad(10, 11, 10, 11);
        message.setLayout(new BorderLayout(0, 4));
        message.add(Ui.label("You're all caught up", Font.BOLD, 12, Ui.DARK), BorderLayout.NORTH);
        message.add(Ui.label("No new notifications right now.", Font.PLAIN, 11, Ui.TEXT), BorderLayout.CENTER);
        message.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(message);
        popup.add(panel);
        popup.show(anchor, 0, anchor.getHeight() + 5);
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new GridBagLayout());
        side.setBackground(Ui.SAGE);
        side.setPreferredSize(new Dimension(290, 0));
        side.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel icons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        icons.setOpaque(false);
        cartIcon = Ui.iconButton("cart", c -> showCart());
        userIcon = Ui.iconButton("user", this::userMenu);
        bellIcon = Ui.iconButton("bell", this::showNotifications);
        infoIcon = Ui.iconButton("info", c ->
                new HowToUseDialog(this, "Buyer").setVisible(true));
        gearIcon = Ui.iconButton("gear", c ->
                new SettingsDialog(this, userName, userEmail, "Buyer", 0).setVisible(true));
        icons.add(cartIcon);
        icons.add(userIcon);
        icons.add(bellIcon);
        icons.add(infoIcon);
        icons.add(gearIcon);
        side.add(icons, Ui.row(0, 0));

        Ui.Round orders = new Ui.Round(Ui.CARD, 12, true).pad(12, 12, 12, 12);
        orders.setLayout(new BorderLayout(0, 8));
        orders.add(Ui.label("MY ORDERS", Font.BOLD, 14, Ui.DARK), BorderLayout.NORTH);
        JPanel list = new JPanel(new GridLayout(0, 1, 0, 6));
        list.setOpaque(false);
        if (myOrders.isEmpty()) {
            list.add(Ui.label("No orders yet.", Font.PLAIN, 12, Ui.TEXT));
        } else {
            for (int i = 0; i < Math.min(3, myOrders.size()); i++) {
                list.add(new OrderRow(myOrders.get(i), 0.25 + 0.25 * i));
            }
        }
        orders.add(list, BorderLayout.CENTER);
        Ui.Btn all = new Ui.Btn("View All", Ui.DARK, Color.WHITE, 11);
        all.addActionListener(e -> JOptionPane.showMessageDialog(this,
                myOrders.isEmpty() ? "You have no orders yet." : String.join("\n", myOrders),
                "My Orders", JOptionPane.INFORMATION_MESSAGE));
        JPanel allRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        allRow.setOpaque(false);
        allRow.add(all);
        orders.add(allRow, BorderLayout.SOUTH);
        ordersCard = orders;
        side.add(orders, Ui.row(1, 0));

        messagesBox = Ui.messagesCard(this, userName, userEmail, "Buyer");
        side.add(messagesBox, Ui.row(2, 0));

        side.add(new JPanel() {{ setOpaque(false); }}, Ui.row(3, 1));
        return side;
    }

    private void apply() {
        String q = search.getText().trim().toLowerCase();
        cells.removeAll();
        int count = 0;
        for (Product p : Store.products) {
            if (!p.active) continue;
            if (!q.isEmpty() && !p.name.toLowerCase().contains(q)) continue;
            if (!category.equals("All") && !p.category.equals(category)) continue;
            if (p.price < minPrice || p.price > maxPrice) continue;
            cells.add(card(p));
            count++;
        }
        if (count == 0) {
            cells.add(Ui.label(Store.products.isEmpty() ? "No products available yet." : "No products found.",
                    Font.PLAIN, 13, Ui.TEXT));
        }
        cells.revalidate();
        cells.repaint();
    }

    private Ui.Round card(Product p) {
        Ui.Round c = new Ui.Round(Color.WHITE, 8, true).pad(6, 6, 6, 6);
        c.setLayout(new BorderLayout(0, 5));
        c.setPreferredSize(new Dimension(150, 196));
        Ui.Photo ph = new Ui.Photo().set(p);
        ph.arc = 6;
        ph.setPreferredSize(new Dimension(100, 94));
        c.add(ph, BorderLayout.NORTH);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(Ui.label(p.name, Font.BOLD, 11, Ui.DARK));
        info.add(Ui.label(p.longPrice(), Font.PLAIN, 10, Ui.TEXT));
        c.add(info, BorderLayout.CENTER);

        Ui.Btn add = new Ui.Btn("ADD TO CART", Ui.GOLD, Ui.DARK, 9);
        add.arc = 6;
        add.setPreferredSize(new Dimension(100, 24));
        add.addActionListener(e -> {
            cart.add(p);
            add.setText("ADDED");
            Timer t = new Timer(900, ev -> add.setText("ADD TO CART"));
            t.setRepeats(false);
            t.start();
        });
        c.add(add, BorderLayout.SOUTH);
        return c;
    }

    private void showSuggestions() {
        suggest.setVisible(false);
        suggest.removeAll();
        String q = search.getText().trim().toLowerCase();
        if (q.isEmpty()) return;
        int n = 0;
        for (Product p : Store.products) {
            if (!p.active || !p.name.toLowerCase().contains(q)) continue;
            suggest.add(suggestionRow(p));
            if (++n == 4) break;
        }
        if (n > 0) suggest.show(search, 0, search.getHeight() + 2);
    }

    private JPanel suggestionRow(Product p) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 10));
        Ui.Photo ph = new Ui.Photo().set(p);
        ph.arc = 4;
        ph.setPreferredSize(new Dimension(34, 28));
        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(Ui.label(p.name, Font.BOLD, 11, Ui.DARK));
        text.add(Ui.label(p.longPrice(), Font.PLAIN, 10, Ui.TEXT));
        row.add(ph, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        row.setPreferredSize(new Dimension(search.getWidth(), 40));
        row.setCursor(Ui.HAND);
        row.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                quiet = true;
                search.setText(p.name);
                quiet = false;
                suggest.setVisible(false);
                apply();
            }
        });
        return row;
    }

    private void categoryMenu() {
        JPopupMenu m = new JPopupMenu();
        List<String> names = new ArrayList<>();
        names.add("All");
        for (String c : Store.CATEGORIES) names.add(c);
        for (String name : names) {
            JMenuItem it = new JMenuItem(name);
            it.addActionListener(e -> {
                category = name;
                catBtn.setText(name.equals("All") ? "Category" : name);
                apply();
            });
            m.add(it);
        }
        m.show(catBtn, 0, catBtn.getHeight());
    }

    private void priceMenu() {
        JPopupMenu m = new JPopupMenu();
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 4));
        p.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JLabel lbl = Ui.label("P" + minPrice + " - P" + maxPrice, Font.BOLD, 11, Ui.DARK);
        JSlider lo = new JSlider(0, 300, minPrice);
        JSlider hi = new JSlider(0, 300, maxPrice);
        javax.swing.event.ChangeListener cl = e -> {
            minPrice = Math.min(lo.getValue(), hi.getValue());
            maxPrice = Math.max(lo.getValue(), hi.getValue());
            lbl.setText("P" + minPrice + " - P" + maxPrice);
            apply();
        };
        lo.addChangeListener(cl);
        hi.addChangeListener(cl);
        p.add(lbl);
        p.add(Ui.label("Min", Font.PLAIN, 10, Ui.TEXT));
        p.add(lo);
        p.add(Ui.label("Max", Font.PLAIN, 10, Ui.TEXT));
        p.add(hi);
        m.add(p);
        m.show(priceBtn, 0, priceBtn.getHeight());
    }

    private void showCart() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty.", "Cart", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder();
        double total = 0;
        for (Product p : cart) {
            sb.append(p.name).append("  -  ").append(p.longPrice()).append("\n");
            total += p.price;
        }
        sb.append("\nTotal: P").append(String.format("%.2f", total));
        JOptionPane.showMessageDialog(this, sb.toString(), "Your Cart", JOptionPane.INFORMATION_MESSAGE);
    }

    private void userMenu(Component invoker) {
        JPopupMenu m = new JPopupMenu();
        JMenuItem who = new JMenuItem(userName + " (Buyer)");
        who.setEnabled(false);
        m.add(who);
        JMenuItem out = new JMenuItem("Log out");
        out.addActionListener(e -> {
            dispose();
            new LoginPage().setVisible(true);
        });
        m.add(out);
        m.show(invoker, 0, invoker.getHeight());
    }

    private static class GridHost extends JPanel implements Scrollable {
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private static class Drop extends Ui.Btn {
        Drop(String text) {
            super(text, Color.WHITE, Ui.DARK, 11);
            setPreferredSize(new Dimension(100, 28));
            setMargin(new Insets(0, 6, 0, 20));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            Ui.quality(g);
            g.setColor(Ui.DARK);
            g.setStroke(new BasicStroke(1.6f));
            int x = getWidth() - 16, y = getHeight() / 2 - 2;
            g.drawLine(x, y, x + 4, y + 4);
            g.drawLine(x + 4, y + 4, x + 8, y);
            g.dispose();
        }
    }

    private static class SearchBox extends JTextField {
        SearchBox() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 34, 0, 10));
            setFont(Ui.f(Font.BOLD, 12));
            setForeground(Ui.DARK);
            setCaretColor(Ui.DARK);
            setPreferredSize(new Dimension(230, 30));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Ui.quality(g);
            int h = getHeight();
            g.setColor(Ui.GOLD);
            g.fillRoundRect(0, 0, getWidth(), h, 12, 12);
            g.setColor(Ui.DARK);
            g.setStroke(new BasicStroke(2f));
            g.drawOval(11, h / 2 - 7, 9, 9);
            g.drawLine(19, h / 2 + 1, 23, h / 2 + 5);
            g.dispose();
            super.paintComponent(g0);
            if (getText().isEmpty()) {
                Graphics2D t = (Graphics2D) g0.create();
                Ui.quality(t);
                t.setColor(Ui.DARK);
                t.setFont(getFont());
                FontMetrics fm = t.getFontMetrics();
                t.drawString("Search product", 34, (h + fm.getAscent() - fm.getDescent()) / 2);
                t.dispose();
            }
        }
    }

    private static class OrderRow extends JPanel {
        private final String text;
        private final double fraction;

        OrderRow(String text, double fraction) {
            this.text = text;
            this.fraction = fraction;
            setOpaque(false);
            setPreferredSize(new Dimension(100, 38));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Ui.quality(g);
            int w = getWidth(), h = getHeight();
            g.setColor(new Color(0xD9, 0xDE, 0xD7));
            g.fillRoundRect(0, 0, w, h, 8, 8);
            g.setColor(Ui.TEXT);
            g.setFont(Ui.f(Font.BOLD, 10));
            g.drawString(text, 8, 16);
            g.setColor(new Color(0xB8, 0xC2, 0xB5));
            g.fillRoundRect(8, 23, w - 16, 5, 5, 5);
            g.setColor(Ui.DARK);
            g.fillRoundRect(8, 23, (int) ((w - 16) * fraction), 5, 5, 5);
            g.dispose();
        }
    }
}
