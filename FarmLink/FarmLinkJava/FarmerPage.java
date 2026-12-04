import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

class FarmerPage extends JFrame implements TourHost {

    private static final int PAGE_SIZE = 6;
    private static final Color ROW = new Color(0x5E, 0x7E, 0x59);
    private static final Color ROW2 = new Color(0x68, 0x87, 0x62);
    private static final Color HEAD = new Color(0x4A, 0x6A, 0x47);
    private static final Color TABLE_BOX = new Color(0x8E, 0xA6, 0x8A);

    private final String farmerName;
    private final String farmerEmail;
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);

    private final JLabel salesValue = new JLabel();
    private final JLabel activeValue = new JLabel();
    private final JLabel pendingValue = new JLabel();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Thumbnail", "Product name", "Category", "Price", "Stock", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final Ui.Field search = new Ui.Field("Search product", Color.WHITE);
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Status", "Active", "Draft"});
    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JLabel pageLabel = new JLabel("1", SwingConstants.CENTER);
    private int page = 0;
    private List<Product> shown = new ArrayList<>();

    private final List<String> orderList = new ArrayList<>();
    private final JLabel orderText1 = Ui.label(" ", Font.PLAIN, 11, Ui.TEXT);
    private final JLabel orderText2 = Ui.label(" ", Font.PLAIN, 11, Ui.TEXT);

    private final Ui.Field nameField = new Ui.Field("Enter Product Name...");
    private final JComboBox<String> catBox = new JComboBox<>();
    private final JTextArea descArea = new JTextArea(3, 20) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                g.setColor(new Color(0x8A8A8A));
                g.setFont(getFont());
                g.drawString("Add a description of your farming methods, products history, and storage advice...",
                        2, g.getFontMetrics().getAscent() + 2);
            }
        }
    };
    private final Slot[] slots = new Slot[4];
    private final Ui.Field priceField = new Ui.Field("Number");
    private final JComboBox<String> unitBox = new JComboBox<>(Store.UNITS);
    private final Ui.Field stockField = new Ui.Field("Quantity");
    private final Ui.Field dateField = new Ui.Field("MM/DD/YYYY");
    private final JLabel pvTitle = new JLabel();
    private final JLabel pvBy = new JLabel();
    private final JLabel pvDesc = new JLabel();
    private final JLabel pvPrice = new JLabel();
    private final Ui.Photo pvPhoto = new Ui.Photo();

    // pieces the guided tutorial points at
    private final List<Component> navIcons = new ArrayList<>();
    private Ui.Round bannerCard, ordersCard, messagesBox, addPreviewCard;
    private Ui.Round userIcon, bellIcon, infoIcon, gearIcon;
    private Ui.Btn addProductBtn, editBtn;
    private JPanel filtersRow, addBasicRow, addImagesRow, addPricingRow, addButtonsRow;
    private JScrollPane tableScroll;

    public FarmerPage(String farmerName, String farmerEmail) {
        super("FarmLink - Farmer");
        this.farmerName = farmerName;
        this.farmerEmail = farmerEmail;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        body.add(buildDashboard(), "dash");
        body.add(buildAddPage(), "add");
        setContentPane(body);
        body.setPreferredSize(new Dimension(1280, 720));
        pack();
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);
        resetForm();
        refresh();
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
        Runnable dash = () -> cards.show(body, "dash");
        Runnable add = () -> cards.show(body, "add");
        List<TourStep> s = new ArrayList<>();
        s.add(new TourStep(dash, "Your Dashboard",
                "This is your quick analytics. Total sales, Active listing and Pending orders update as you work.",
                "Ang Iyong Dashboard",
                "Dito makikita ang mabilis na buod: Total sales, Active listing, at Pending orders. Nag-a-update ang mga ito habang ginagamit mo ang app.",
                bannerCard));
        s.add(new TourStep(dash, "Menu Icons",
                "These icons take you around. The squares go back to the dashboard, the box opens the Add Product page, and the cart is for orders (coming soon).",
                "Mga Icon sa Menu",
                "Ang mga icon na ito ang magdadala sa iyo sa iba't ibang pahina. Ang mga parisukat ay pabalik sa dashboard, ang kahon ay para sa Add Product, at ang cart ay para sa mga order (malapit na).",
                navIcons.toArray(new Component[0])));
        s.add(new TourStep(dash, "Add Product",
                "Click this button to list a new product. You will fill in its details, then publish it or save it as a draft.",
                "Magdagdag ng Produkto",
                "I-click ito para maglista ng bagong produkto. Ilalagay mo ang mga detalye nito, tapos i-publish o i-save bilang draft.",
                addProductBtn));
        s.add(new TourStep(dash, "Search and Filters",
                "Type a product name to search. Use the Status filter (Active or Draft) and the Category filter to narrow the list.",
                "Search at mga Filter",
                "I-type ang pangalan ng produkto para maghanap. Gamitin ang Status (Active o Draft) at Category para paliitin ang listahan.",
                filtersRow));
        s.add(new TourStep(dash, "Your Products",
                "All your listings appear here with their photo, category, price, stock and status. Click a row to select it. Use the arrows under the table to change pages.",
                "Ang Iyong mga Produkto",
                "Lahat ng iyong listing ay lalabas dito kasama ang larawan, kategorya, presyo, stock, at status. I-click ang isang row para piliin ito. Gamitin ang mga arrow sa ilalim ng table para lumipat ng pahina.",
                tableScroll));
        s.add(new TourStep(dash, "Edit a Product",
                "Select a product in the table, then click Edit to change its price or stock, or to switch it between Active and Draft.",
                "I-edit ang Produkto",
                "Pumili ng produkto sa table, tapos i-click ang Edit para baguhin ang presyo o stock, o para gawin itong Active o Draft.",
                editBtn));
        s.add(new TourStep(dash, "Active Orders",
                "Your current orders are listed here. Click Mark as Ready when an order is prepared. It removes the first order from the list.",
                "Active Orders",
                "Nakalista dito ang iyong mga kasalukuyang order. I-click ang Mark as Ready kapag handa na ang order. Aalisin nito ang unang order sa listahan.",
                ordersCard));
        s.add(new TourStep(dash, "Messages",
                "Click Open Messages to chat with buyers. Buyers who write to you appear in the list. Select one to read and reply.",
                "Mga Mensahe",
                "I-click ang Open Messages para makipag-chat sa mga buyer. Lalabas sa listahan ang mga buyer na nag-message sa iyo. Pumili ng isa para magbasa at sumagot.",
                messagesBox));
        s.add(new TourStep(dash, "Your Account Menu",
                "Click the person icon to see your name and to Log out.",
                "Menu ng Account",
                "I-click ang icon ng tao para makita ang iyong pangalan at para mag-Log out.",
                userIcon));
        s.add(new TourStep(dash, "Notifications",
                "The bell shows your notifications. When there is nothing new, it tells you that you are all caught up.",
                "Mga Notification",
                "Ipinapakita ng kampana ang iyong mga notification. Kapag walang bago, makikita mong napapanahon ka na.",
                bellIcon));
        s.add(new TourStep(dash, "How to Use",
                "The i button opens the guide with step-by-step instructions in English or Tagalog. You can start this tutorial again from there.",
                "Paano Gamitin",
                "Ang button na i ay nagbubukas ng gabay na may mga hakbang sa English o Tagalog. Dito mo rin maaaring simulan ulit ang tutorial na ito.",
                infoIcon));
        s.add(new TourStep(dash, "Settings",
                "The gear opens Settings, where you can see your account details, find help links, and learn about FarmLink.",
                "Settings",
                "Ang gear ay nagbubukas ng Settings kung saan makikita mo ang detalye ng iyong account, mga link ng tulong, at impormasyon tungkol sa FarmLink.",
                gearIcon));
        s.add(new TourStep(add, "Basic Info and Category",
                "On the Add Product page, type the product name and choose its category.",
                "Pangalan at Kategorya",
                "Sa Add Product page, i-type ang pangalan ng produkto at piliin ang kategorya.",
                addBasicRow));
        s.add(new TourStep(add, "Product Photos",
                "Click a box or drag an image into it to add a photo. The first, bigger box is the main photo.",
                "Mga Larawan",
                "I-click ang isang box o i-drag ang larawan dito para maglagay ng litrato. Ang una at mas malaking box ang pangunahing larawan.",
                addImagesRow));
        s.add(new TourStep(add, "Details and Pricing",
                "Enter the price, choose the unit (per kg, per unit, per dozen or per pack), the stock quantity and the date.",
                "Detalye at Presyo",
                "Ilagay ang presyo, piliin ang unit (per kg, per unit, per dozen, o per pack), ang dami ng stock, at ang petsa.",
                addPricingRow));
        s.add(new TourStep(add, "Publish or Save as Draft",
                "PUBLISH LISTING shows the product in the marketplace right away. SAVE AS DRAFT keeps it hidden until you are ready.",
                "I-publish o I-save bilang Draft",
                "Ang PUBLISH LISTING ay agad na magpapakita ng produkto sa marketplace. Ang SAVE AS DRAFT ay itatago ito hanggang handa ka na.",
                addButtonsRow));
        s.add(new TourStep(add, "Live Preview",
                "This card shows how your product will look to buyers while you type.",
                "Live Preview",
                "Ipinapakita ng card na ito kung paano makikita ng mga buyer ang iyong produkto habang nagta-type ka.",
                addPreviewCard));
        new TourOverlay(this, s, tagalog, dash).start();
    }

    private JPanel buildDashboard() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.PAGE);

        JPanel strip = new JPanel();
        strip.setOpaque(false);
        strip.setLayout(new BoxLayout(strip, BoxLayout.Y_AXIS));
        strip.setBorder(BorderFactory.createEmptyBorder(84, 16, 0, 8));
        strip.add(nav("grid", () -> cards.show(body, "dash")));
        strip.add(Box.createVerticalStrut(16));
        strip.add(nav("box", this::openAdd));
        strip.add(Box.createVerticalStrut(16));
        strip.add(nav("cart", () -> JOptionPane.showMessageDialog(this, "Orders page is coming soon.")));
        root.add(strip, BorderLayout.WEST);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(14, 4, 16, 16));
        JPanel north = new JPanel();
        north.setOpaque(false);
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoRow.setOpaque(false);
        logoRow.add(new Ui.LogoView(140));
        north.add(logoRow);
        north.add(Box.createVerticalStrut(6));
        north.add(buildBanner());
        center.add(north, BorderLayout.NORTH);
        center.add(buildInventory(), BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);
        root.add(buildSidebar(), BorderLayout.EAST);
        return root;
    }

    private Ui.Glyph nav(String kind, Runnable action) {
        Ui.Glyph g = new Ui.Glyph(kind, Ui.DARK, 26);
        navIcons.add(g);
        g.setCursor(Ui.HAND);
        g.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { action.run(); }
        });
        return g;
    }

    private Ui.Round buildBanner() {
        Ui.Round banner = new Ui.Round(Ui.BANNER, 18, true).pad(12, 18, 16, 18);
        banner.setLayout(new BorderLayout(0, 8));
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Ui.label("WELCOME, " + farmerName.toUpperCase() + "!", Font.BOLD, 26, Color.WHITE));
        text.add(Ui.label("  Quick Analytics", Font.PLAIN, 12, Color.WHITE));
        banner.add(text, BorderLayout.NORTH);
        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        stats.add(stat("Total sales", salesValue));
        stats.add(stat("Active listing", activeValue));
        stats.add(stat("Pending orders", pendingValue));
        banner.add(stats, BorderLayout.CENTER);
        bannerCard = banner;
        return banner;
    }

    private Ui.Round stat(String caption, JLabel value) {
        Ui.Round c = new Ui.Round(Color.WHITE, 10, false);
        c.setLayout(new BorderLayout());
        c.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 12));
        c.setPreferredSize(new Dimension(100, 68));
        value.setFont(Ui.f(Font.BOLD, 20));
        value.setForeground(Ui.DARK);
        value.setHorizontalAlignment(SwingConstants.RIGHT);
        c.add(Ui.label(caption, Font.PLAIN, 11, Ui.TEXT), BorderLayout.NORTH);
        c.add(value, BorderLayout.SOUTH);
        return c;
    }

    private JPanel buildInventory() {
        JPanel inv = new JPanel(new BorderLayout(0, 8));
        inv.setOpaque(false);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Ui.label("Active listing and inventory", Font.BOLD, 14, Ui.DARK), BorderLayout.WEST);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        Ui.Btn add = new Ui.Btn("+  Add Product", Ui.ORANGE, Ui.TEXT, 12);
        add.addActionListener(e -> openAdd());
        Ui.Btn edit = new Ui.Btn("Edit", new Color(0x5F, 0x7D, 0x5A), Color.WHITE, 12);
        edit.addActionListener(e -> editSelected());
        btns.add(add);
        btns.add(edit);
        addProductBtn = add;
        editBtn = edit;
        head.add(btns, BorderLayout.EAST);
        inv.add(head, BorderLayout.NORTH);

        Ui.Round box = new Ui.Round(TABLE_BOX, 16, true).pad(10, 12, 8, 12);
        box.setLayout(new BorderLayout(0, 8));

        categoryBox.addItem("Category");
        for (String c : Store.CATEGORIES) categoryBox.addItem(c);
        JPanel filters = new JPanel(new BorderLayout(8, 0));
        filters.setOpaque(false);
        JPanel combos = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        combos.setOpaque(false);
        statusBox.setBackground(Color.WHITE);
        categoryBox.setBackground(Color.WHITE);
        combos.add(statusBox);
        combos.add(categoryBox);
        filters.add(search, BorderLayout.CENTER);
        filters.add(combos, BorderLayout.EAST);
        filtersRow = filters;
        search.setPreferredSize(new Dimension(100, 30));
        box.add(filters, BorderLayout.NORTH);

        setupTable();
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(null);
        sp.getViewport().setBackground(ROW);
        tableScroll = sp;
        box.add(sp, BorderLayout.CENTER);

        JPanel pager = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        pager.setOpaque(false);
        Ui.Btn prev = new Ui.Btn("<", Ui.GOLD, Ui.DARK, 12);
        Ui.Btn next = new Ui.Btn(">", Ui.GOLD, Ui.DARK, 12);
        prev.setPreferredSize(new Dimension(40, 22));
        next.setPreferredSize(new Dimension(40, 22));
        prev.addActionListener(e -> { if (page > 0) { page--; refresh(); } });
        next.addActionListener(e -> { page++; refresh(); });
        Ui.Round cur = new Ui.Round(Color.WHITE, 6, false);
        cur.setLayout(new BorderLayout());
        cur.setPreferredSize(new Dimension(30, 22));
        pageLabel.setFont(Ui.f(Font.BOLD, 12));
        pageLabel.setForeground(Ui.DARK);
        cur.add(pageLabel);
        pager.add(prev);
        pager.add(cur);
        pager.add(next);
        box.add(pager, BorderLayout.SOUTH);
        inv.add(box, BorderLayout.CENTER);

        Ui.onChange(search, () -> { page = 0; refresh(); });
        statusBox.addActionListener(e -> { page = 0; refresh(); });
        categoryBox.addActionListener(e -> { page = 0; refresh(); });
        return inv;
    }

    private static Color rowColor(int row, boolean selected) {
        return selected ? new Color(0x86, 0xA8, 0x81) : (row % 2 == 0 ? ROW : ROW2);
    }

    private void setupTable() {
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(ROW);
        table.setFillsViewportHeight(true);
        table.setFocusable(false);

        JTableHeader hd = table.getTableHeader();
        hd.setReorderingAllowed(false);
        hd.setResizingAllowed(false);
        hd.setPreferredSize(new Dimension(100, 28));
        hd.setDefaultRenderer((tb, val, sel, foc, row, col) -> {
            JLabel l = new JLabel(String.valueOf(val), SwingConstants.CENTER);
            l.setOpaque(true);
            l.setBackground(HEAD);
            l.setForeground(Color.WHITE);
            l.setFont(Ui.f(Font.BOLD, 12));
            return l;
        });

        TableCellRenderer plain = (tb, val, sel, foc, row, col) -> {
            JLabel l = new JLabel(String.valueOf(val), SwingConstants.CENTER);
            l.setOpaque(true);
            l.setBackground(rowColor(row, sel));
            l.setForeground(Color.WHITE);
            l.setFont(Ui.f(Font.BOLD, 12));
            return l;
        };
        TableCellRenderer thumb = (tb, val, sel, foc, row, col) -> {
            JPanel w = new JPanel(new GridBagLayout());
            w.setBackground(rowColor(row, sel));
            Ui.Photo p = new Ui.Photo().set((Product) val);
            p.arc = 6;
            p.setPreferredSize(new Dimension(34, 24));
            w.add(p);
            return w;
        };
        TableCellRenderer pill = (tb, val, sel, foc, row, col) -> {
            String txt = String.valueOf(val);
            JPanel w = new JPanel(new GridBagLayout());
            w.setBackground(rowColor(row, sel));
            Color bg = new Color(0xA9, 0xB8, 0xA5);
            Color fg = new Color(0x55, 0x66, 0x52);
            if (txt.equals("Active")) { bg = new Color(0x8F, 0xBF, 0x88); fg = Color.WHITE; }
            if (txt.equals("Draft")) { bg = new Color(0xC9, 0xC9, 0xC9); fg = new Color(0x55, 0x55, 0x55); }
            Ui.Round p = new Ui.Round(bg, 8, false);
            p.setLayout(new GridBagLayout());
            p.setPreferredSize(new Dimension(64, 22));
            p.add(Ui.label(txt, Font.BOLD, 11, fg));
            w.add(p);
            return w;
        };
        table.getColumnModel().getColumn(0).setCellRenderer(thumb);
        table.getColumnModel().getColumn(1).setCellRenderer(plain);
        table.getColumnModel().getColumn(2).setCellRenderer(pill);
        table.getColumnModel().getColumn(3).setCellRenderer(plain);
        table.getColumnModel().getColumn(4).setCellRenderer(plain);
        table.getColumnModel().getColumn(5).setCellRenderer(pill);
        int[] widths = {80, 180, 100, 90, 60, 90};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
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
        userIcon = Ui.iconButton("user", this::userMenu);
        bellIcon = Ui.iconButton("bell", this::showNotifications);
        infoIcon = Ui.iconButton("info", c ->
                new HowToUseDialog(this, "Farmer").setVisible(true));
        gearIcon = Ui.iconButton("gear", c ->
                new SettingsDialog(this, farmerName, farmerEmail, "Farmer", 0).setVisible(true));
        icons.add(userIcon);
        icons.add(bellIcon);
        icons.add(infoIcon);
        icons.add(gearIcon);
        side.add(icons, Ui.row(0, 0));

        Ui.Round orders = new Ui.Round(Ui.CARD, 12, true).pad(12, 14, 12, 14);
        orders.setLayout(new BoxLayout(orders, BoxLayout.Y_AXIS));
        JLabel t1 = Ui.label("ACTIVE ORDERS", Font.BOLD, 14, Ui.DARK);
        t1.setAlignmentX(Component.LEFT_ALIGNMENT);
        orders.add(t1);
        orders.add(Box.createVerticalStrut(8));
        orders.add(orderBar(orderText1));
        orders.add(Box.createVerticalStrut(6));
        orders.add(orderBar(orderText2));
        orders.add(Box.createVerticalStrut(10));
        Ui.Btn ready = new Ui.Btn("Mark as Ready", Ui.DARK, Color.WHITE, 12);
        ready.addActionListener(e -> {
            if (!orderList.isEmpty()) orderList.remove(0);
            refresh();
        });
        JPanel rb = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        rb.setOpaque(false);
        rb.add(ready);
        rb.setAlignmentX(Component.LEFT_ALIGNMENT);
        rb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        orders.add(rb);
        ordersCard = orders;
        side.add(orders, Ui.row(1, 0));

        messagesBox = Ui.messagesCard(this, farmerName, farmerEmail, "Farmer");
        side.add(messagesBox, Ui.row(2, 0));

        side.add(new JPanel() {{ setOpaque(false); }}, Ui.row(3, 1));
        return side;
    }

    private Ui.Round orderBar(JLabel text) {
        Ui.Round b = new Ui.Round(Ui.GRAY, 6, false);
        b.setLayout(new BorderLayout());
        b.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        b.add(text);
        b.setPreferredSize(new Dimension(100, 26));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        return b;
    }

    private void userMenu(Component invoker) {
        JPopupMenu m = new JPopupMenu();
        JMenuItem who = new JMenuItem(farmerName + " (Farmer)");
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

    private void refresh() {
        String q = search.getText().trim().toLowerCase();
        String st = (String) statusBox.getSelectedItem();
        String cat = (String) categoryBox.getSelectedItem();
        List<Product> all = new ArrayList<>();
        for (Product p : Store.products) {
            if (!q.isEmpty() && !p.name.toLowerCase().contains(q)) continue;
            if ("Active".equals(st) && !p.active) continue;
            if ("Draft".equals(st) && p.active) continue;
            if (cat != null && !cat.equals("Category") && !p.category.equals(cat)) continue;
            all.add(p);
        }
        int pages = Math.max(1, (all.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, pages - 1));
        shown = all.subList(page * PAGE_SIZE, Math.min(all.size(), (page + 1) * PAGE_SIZE));
        model.setRowCount(0);
        for (Product p : shown) {
            model.addRow(new Object[]{p, p.name, p.category, p.shortPrice(), p.stock, p.active ? "Active" : "Draft"});
        }
        pageLabel.setText(String.valueOf(page + 1));
        salesValue.setText("P " + String.format("%,.2f", Store.totalSales));
        activeValue.setText(String.valueOf(Store.activeCount()));
        pendingValue.setText(String.format("%02d", orderList.size()));
        orderText1.setText(orderList.size() > 0 ? orderList.get(0) : "No active orders yet");
        orderText2.setText(orderList.size() > 1 ? orderList.get(1) : " ");
    }

    private void editSelected() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= shown.size()) {
            JOptionPane.showMessageDialog(this, "Click a product in the table first, then press Edit.");
            return;
        }
        Product p = shown.get(r);
        JTextField price = new JTextField(Store.fmt(p.price));
        JTextField stock = new JTextField(String.valueOf(p.stock));
        JCheckBox live = new JCheckBox("Active (visible in the marketplace)", p.active);
        Object[] msg = {"Price:", price, "Stock:", stock, live};
        if (JOptionPane.showConfirmDialog(this, msg, "Edit " + p.name,
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                p.price = Double.parseDouble(price.getText().trim());
                p.stock = Integer.parseInt(stock.getText().trim());
                p.active = live.isSelected();
                refresh();
            } catch (NumberFormatException ex) {
                warn("Please enter numbers only.");
            }
        }
    }

    private void openAdd() {
        cards.show(body, "add");
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "FarmLink", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel buildAddPage() {
        JPanel root = new JPanel(new BorderLayout(16, 0));
        root.setBackground(Ui.PAGE);
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));

        JPanel left = new JPanel(new BorderLayout(0, 10));
        left.setOpaque(false);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(new Ui.LogoView(140), BorderLayout.WEST);
        JLabel back = Ui.label("<  Back to dashboard", Font.BOLD, 12, Ui.DARK);
        back.setCursor(Ui.HAND);
        back.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { cards.show(body, "dash"); }
        });
        top.add(back, BorderLayout.EAST);
        left.add(top, BorderLayout.NORTH);

        Ui.Round form = new Ui.Round(Ui.FORM, 24, true).pad(14, 24, 16, 24);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(rowOf(Ui.label("Add New Product Listing", Font.BOLD, 20, Ui.DARK)));
        form.add(Box.createVerticalStrut(10));

        catBox.addItem("Select Category...");
        for (String c : Store.CATEGORIES) catBox.addItem(c);
        catBox.setBackground(Ui.GRAY);
        nameField.setPreferredSize(new Dimension(100, 34));
        catBox.setPreferredSize(new Dimension(100, 34));
        JPanel r1 = new JPanel(new GridLayout(1, 2, 16, 0));
        r1.setOpaque(false);
        r1.add(labeled("Basic Info", nameField, 13));
        r1.add(labeled("Category", catBox, 13));
        addBasicRow = rowOf(r1);
        form.add(addBasicRow);
        form.add(Box.createVerticalStrut(10));

        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setOpaque(false);
        descArea.setFont(Ui.f(Font.PLAIN, 12));
        Ui.Round descBox = new Ui.Round(Ui.GRAY, 12, false);
        descBox.setLayout(new BorderLayout());
        descBox.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        descBox.add(descArea);
        descBox.setPreferredSize(new Dimension(100, 76));
        form.add(rowOf(labeled("Product Description", descBox, 13)));
        form.add(Box.createVerticalStrut(10));

        JPanel imgs = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        imgs.setOpaque(false);
        for (int i = 0; i < slots.length; i++) {
            slots[i] = new Slot(i == 0);
            imgs.add(slots[i]);
        }
        addImagesRow = rowOf(labeled("Images", imgs, 13));
        form.add(addImagesRow);
        form.add(Box.createVerticalStrut(10));

        unitBox.setBackground(Ui.GRAY);
        unitBox.setPreferredSize(new Dimension(100, 32));
        JPanel r2 = new JPanel(new GridLayout(1, 4, 10, 0));
        r2.setOpaque(false);
        r2.add(labeled("Price", priceField, 11));
        r2.add(labeled("Unit of Measure", unitBox, 11));
        r2.add(labeled("Stock Quantity Available", stockField, 11));
        r2.add(labeled("Date", dateField, 11));
        addPricingRow = rowOf(labeled("Details & Pricing", r2, 13));
        form.add(addPricingRow);
        form.add(Box.createVerticalGlue());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        Ui.Btn publish = new Ui.Btn("PUBLISH LISTING", Ui.DARK, Color.WHITE, 11);
        publish.setPreferredSize(new Dimension(140, 34));
        publish.addActionListener(e -> publish(true));
        Ui.Btn draft = new Ui.Btn("SAVE AS DRAFT", new Color(0xC9, 0xA2, 0x4A), Color.WHITE, 11);
        draft.setPreferredSize(new Dimension(140, 34));
        draft.addActionListener(e -> publish(false));
        buttons.add(publish);
        buttons.add(draft);
        addButtonsRow = rowOf(buttons);
        form.add(addButtonsRow);
        left.add(form, BorderLayout.CENTER);
        root.add(left, BorderLayout.CENTER);

        Ui.Round preview = new Ui.Round(new Color(0xF1, 0xF1, 0xF1), 14, true).pad(18, 16, 18, 16);
        preview.setLayout(new BoxLayout(preview, BoxLayout.Y_AXIS));
        preview.setPreferredSize(new Dimension(300, 0));
        pvPhoto.setPreferredSize(new Dimension(260, 170));
        pvPhoto.setMaximumSize(new Dimension(260, 170));
        pvPhoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        pvTitle.setFont(Ui.f(Font.BOLD, 17));
        pvTitle.setForeground(Ui.DARK);
        pvBy.setFont(Ui.f(Font.PLAIN, 11));
        pvBy.setForeground(Ui.TEXT);
        pvDesc.setFont(Ui.f(Font.PLAIN, 12));
        pvDesc.setForeground(Ui.TEXT);
        pvPrice.setFont(Ui.f(Font.BOLD, 20));
        pvPrice.setForeground(Ui.DARK);
        for (JLabel l : new JLabel[]{pvTitle, pvBy, pvDesc, pvPrice}) {
            l.setAlignmentX(Component.CENTER_ALIGNMENT);
            l.setHorizontalAlignment(SwingConstants.CENTER);
        }
        preview.add(pvTitle);
        preview.add(Box.createVerticalStrut(8));
        preview.add(pvPhoto);
        preview.add(Box.createVerticalStrut(8));
        preview.add(pvBy);
        preview.add(Box.createVerticalStrut(8));
        preview.add(pvDesc);
        preview.add(Box.createVerticalStrut(10));
        preview.add(pvPrice);
        preview.add(Box.createVerticalGlue());
        addPreviewCard = preview;
        root.add(preview, BorderLayout.EAST);

        Ui.onChange(nameField, this::updatePreview);
        Ui.onChange(descArea, this::updatePreview);
        Ui.onChange(priceField, this::updatePreview);
        catBox.addActionListener(e -> updatePreview());
        unitBox.addActionListener(e -> updatePreview());
        return root;
    }

    private JPanel labeled(String caption, JComponent comp, float size) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = Ui.label(caption, Font.BOLD, size, Ui.DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(4));
        p.add(comp);
        return p;
    }

    private <T extends JComponent> T rowOf(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    private static String html(String s, int width) {
        return "<html><div style='text-align:center;width:" + width + "px'>" + Ui.esc(s) + "</div></html>";
    }

    private void updatePreview() {
        String name = nameField.getText().trim();
        String cat = catBox.getSelectedIndex() > 0 ? (String) catBox.getSelectedItem() : "";
        pvTitle.setText(html(name.isEmpty() ? "PRODUCT NAME" : name.toUpperCase(), 250));
        pvPhoto.img = slots[0] == null ? null : slots[0].img;
        pvPhoto.color = cat.isEmpty() ? new Color(0xC8, 0xC8, 0xC8) : Store.colorFor(cat);
        pvPhoto.text = name;
        pvPhoto.repaint();
        pvBy.setText("Produced by: " + farmerName);
        String d = descArea.getText().trim();
        pvDesc.setText(html(d.isEmpty() ? "[Product Description]" : d, 240));
        String unit = unitBox.getSelectedItem() == null ? "" : unitBox.getSelectedItem().toString().toLowerCase();
        double price = 0;
        try { price = Double.parseDouble(priceField.getText().trim()); } catch (NumberFormatException ignored) { }
        pvPrice.setText("P" + String.format("%.2f", price) + " / " + unit);
    }

    private void resetForm() {
        nameField.setText("");
        descArea.setText("");
        priceField.setText("");
        stockField.setText("");
        catBox.setSelectedIndex(0);
        unitBox.setSelectedIndex(0);
        dateField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
        for (Slot s : slots) {
            s.img = null;
            s.repaint();
        }
        updatePreview();
    }

    private void publish(boolean live) {
        String name = nameField.getText().trim();
        if (name.isEmpty()) { warn("Please enter a product name."); return; }
        if (catBox.getSelectedIndex() == 0) { warn("Please select a category."); return; }
        double price;
        int stock;
        try {
            price = Double.parseDouble(priceField.getText().trim());
            if (price <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            warn("Please enter a valid price (numbers only).");
            return;
        }
        try {
            stock = Integer.parseInt(stockField.getText().trim());
            if (stock < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            warn("Please enter a valid stock quantity (whole number).");
            return;
        }
        String category = (String) catBox.getSelectedItem();
        String unit = ((String) unitBox.getSelectedItem()).substring(4);
        Product p = new Product(name, category, price, unit, stock, live, null, Store.colorFor(category));
        p.description = descArea.getText().trim();
        p.date = dateField.getText().trim();
        p.image = slots[0].img;
        Store.products.add(0, p);
        JOptionPane.showMessageDialog(this,
                live ? "Your listing is now live in the marketplace." : "Saved as draft.",
                "FarmLink", JOptionPane.INFORMATION_MESSAGE);
        resetForm();
        page = 0;
        refresh();
        cards.show(body, "dash");
    }

    private class Slot extends JComponent {
        BufferedImage img;
        private final boolean big;

        Slot(boolean big) {
            this.big = big;
            Dimension d = new Dimension(big ? 104 : 84, 84);
            setPreferredSize(d);
            setCursor(Ui.HAND);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) { choose(); }
            });
            setTransferHandler(new TransferHandler() {
                @Override
                public boolean canImport(TransferSupport s) {
                    return s.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
                }

                @Override
                @SuppressWarnings("unchecked")
                public boolean importData(TransferSupport s) {
                    try {
                        List<File> files = (List<File>) s.getTransferable()
                                .getTransferData(DataFlavor.javaFileListFlavor);
                        load(files.get(0));
                        return true;
                    } catch (Exception ex) {
                        return false;
                    }
                }
            });
        }

        void load(File f) {
            try {
                BufferedImage b = ImageIO.read(f);
                if (b != null) {
                    img = b;
                    repaint();
                    updatePreview();
                }
            } catch (Exception ignored) { }
        }

        void choose() {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("Images", "png", "jpg", "jpeg", "gif"));
            if (fc.showOpenDialog(FarmerPage.this) == JFileChooser.APPROVE_OPTION) load(fc.getSelectedFile());
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Ui.quality(g);
            int w = getWidth(), h = getHeight();
            g.setColor(Ui.GRAY);
            g.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
            if (img != null) {
                g.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w - 1, h - 1, 14, 14));
                double s = Math.max((double) w / img.getWidth(), (double) h / img.getHeight());
                int dw = (int) Math.ceil(img.getWidth() * s), dh = (int) Math.ceil(img.getHeight() * s);
                g.drawImage(Ui.scale(img, dw), (w - dw) / 2, (h - dh) / 2, dw, dh, null);
            } else if (big) {
                g.setColor(new Color(0x6F, 0x8F, 0x86));
                g.setStroke(new BasicStroke(3f));
                int cx = w / 2, cy = 30;
                g.drawRoundRect(cx - 20, cy - 14, 40, 30, 8, 8);
                g.drawOval(cx - 9, cy - 8, 18, 18);
                g.setFont(Ui.f(Font.PLAIN, 8));
                FontMetrics fm = g.getFontMetrics();
                String a = "Drag & Drop or", b = "Click to Upload";
                g.drawString(a, (w - fm.stringWidth(a)) / 2, 66);
                g.drawString(b, (w - fm.stringWidth(b)) / 2, 76);
            } else {
                g.setColor(new Color(0x55, 0x55, 0x55));
                g.setStroke(new BasicStroke(2f));
                g.drawLine(w / 2 - 7, h / 2, w / 2 + 7, h / 2);
                g.drawLine(w / 2, h / 2 - 7, w / 2, h / 2 + 7);
            }
            g.dispose();
        }
    }
}
