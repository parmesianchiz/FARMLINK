import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

class SettingsDialog extends JDialog {

    private static final String APP_VERSION = "FarmLink v1.0";

    private static final String NOTE_WEBSITE =
            "FarmLink is an online agricultural marketplace that connects local farmers directly with buyers.\n\n"
            + "For Farmers:\n"
            + "  - Publish your products and manage your inventory.\n"
            + "  - Chat with buyers who are interested in your harvest.\n\n"
            + "For Buyers:\n"
            + "  - Browse fresh products from registered farmers.\n"
            + "  - Search, filter by category or price, and add items to your cart.\n\n"
            + "Our goal is to make fresh, locally grown produce easier to find and sell.";

    private static final String NOTE_FAQ =
            "Q: How do I become a Farmer or a Buyer?\n"
            + "A: Sign up with an @farmer.com email to be a Farmer, or an @consumer.com email to be a Buyer.\n\n"
            + "Q: I forgot my password. What should I do?\n"
            + "A: Click \"Forgot Password?\" on the login page, enter your email, and choose a new password.\n\n"
            + "Q: Why can't buyers see my product?\n"
            + "A: Make sure it is set to Active. Products saved as Draft stay hidden from the marketplace.\n\n"
            + "Q: How do I talk to a farmer or a buyer?\n"
            + "A: Click Open Messages on the right panel, pick a name from the list, and press Send.\n\n"
            + "Q: Can I place an order?\n"
            + "A: Not yet. You can add products to your cart and see the total. Checkout is coming soon.";

    private static final String NOTE_CONTACT =
            "Contact:\n\n"
            + "Alaisa Mae Carandang\n"
            + "Cellphone: 0917 555 0142\n"
            + "Email: alaisa.carandang@example.com\n\n"
            + "Eden Rose Valdez\n"
            + "Cellphone: 0918 555 0173\n"
            + "Email: eden.valdez@example.com\n\n"
            + "McHero Pelaez\n"
            + "Cellphone: 0927 555 0189\n"
            + "Email: mchero.pelaez@example.com\n\n"
            + "Timothy John Magboo\n"
            + "Cellphone: 0995 555 0126\n"
            + "Email: timothy.magboo@example.com";

    private static final String NOTE_PRIVACY =
            "Your privacy matters to us.\n\n"
            + "What we keep:\n"
            + "  - Your full name, email address and account type.\n"
            + "  - Your password, stored in a scrambled (hashed) form and never as plain text.\n"
            + "  - The messages you send to other FarmLink users.\n\n"
            + "How we use it:\n"
            + "  - To let you log in and use your account.\n"
            + "  - To show your name to people you chat with.\n"
            + "  - To show your name as the producer of products you publish.\n\n"
            + "We do not sell your information to anyone.";

    private static final String NOTE_TERMS =
            "By using FarmLink, you agree to the following:\n\n"
            + "1. Use your own account and keep your password safe.\n"
            + "2. Farmers must post accurate product names, prices and stock.\n"
            + "3. Be respectful when messaging other users.\n"
            + "4. Do not post false, harmful or illegal listings.\n"
            + "5. FarmLink may remove listings or accounts that break these rules.\n\n"
            + "These terms may be updated as FarmLink grows.";

    private final String userName;
    private final String userEmail;
    private final String role;
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pages = new JPanel(pageLayout);
    private final java.util.List<Ui.Round> navItems = new ArrayList<>();

    SettingsDialog(Window owner, String userName, String userEmail,
                   String role, int selectedTab) {
        super(owner, "FarmLink - Settings", Dialog.ModalityType.APPLICATION_MODAL);
        this.userName = userName;
        this.userEmail = userEmail;
        this.role = role;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Ui.PAGE);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        Ui.Round header = new Ui.Round(Ui.BANNER, 14, false).pad(15, 20, 15, 18);
        header.setLayout(new BorderLayout(12, 0));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(Ui.label("SETTINGS", Font.BOLD, 21, Color.WHITE));
        heading.add(Box.createVerticalStrut(4));
        heading.add(Ui.label("Manage your account, get help and view information about FarmLink.",
                Font.PLAIN, 12, new Color(0xE5, 0xED, 0xE2)));
        header.add(heading, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        Ui.Round navigation = new Ui.Round(Ui.SAGE, 13, false).pad(12, 9, 12, 9);
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));
        navigation.setPreferredSize(new Dimension(150, 0));
        navigation.add(Ui.label("MENU", Font.BOLD, 10, Ui.DARK));
        navigation.add(Box.createVerticalStrut(12));
        addNav(navigation, "Account", "01", 0);
        addNav(navigation, "About", "02", 1);
        addNav(navigation, "Help & Links", "03", 2);
        navigation.add(Box.createVerticalGlue());

        pages.setOpaque(false);
        pages.add(buildAccount(), "0");
        pages.add(buildAbout(), "1");
        pages.add(buildHelp(), "2");
        body.add(navigation, BorderLayout.WEST);
        body.add(pages, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        JLabel footer = Ui.label("FarmLink  |  Connecting Farmers and Buyers",
                Font.PLAIN, 10, Ui.DARK);
        footer.setHorizontalAlignment(SwingConstants.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        setSize(760, 590);
        setMinimumSize(new Dimension(650, 500));
        setLocationRelativeTo(owner);
        showPage(Math.max(0, Math.min(selectedTab, 2)));
    }

    private void addNav(JPanel nav, String title, String number, int index) {
        Ui.Round item = new Ui.Round(Ui.CARD, 9, false).pad(10, 9, 10, 9);
        item.setLayout(new BorderLayout(8, 0));
        item.add(Ui.label(number, Font.BOLD, 10, Ui.DARK), BorderLayout.WEST);
        item.add(Ui.label(title, Font.BOLD, 12, Ui.DARK), BorderLayout.CENTER);
        item.setCursor(Ui.HAND);
        item.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { showPage(index); }
        });
        navItems.add(item);
        nav.add(item);
        nav.add(Box.createVerticalStrut(8));
    }

    private void showPage(int index) {
        pageLayout.show(pages, String.valueOf(index));
        for (int i = 0; i < navItems.size(); i++) {
            navItems.get(i).setBackground(i == index ? Ui.FORM : Ui.CARD);
            navItems.get(i).repaint();
        }
    }

    private JPanel pagePanel(String title, String subtitle) {
        Ui.Round panel = new Ui.Round(Ui.CARD, 13, false).pad(20, 20, 18, 20);
        panel.setLayout(new BorderLayout(0, 14));
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(Ui.label(title, Font.BOLD, 18, Ui.DARK));
        top.add(Box.createVerticalStrut(5));
        top.add(Ui.label(subtitle, Font.PLAIN, 11, Ui.TEXT));
        panel.add(top, BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildAccount() {
        JPanel panel = pagePanel("Account Information", "Your registered FarmLink account details.");
        JPanel content = new JPanel(new GridLayout(0, 1, 0, 12));
        content.setOpaque(false);
        content.add(accountCard("FULL NAME", userName));
        content.add(accountCard("EMAIL ADDRESS", userEmail));
        content.add(accountCard("ACCOUNT TYPE", role));

        Ui.Round note = new Ui.Round(new Color(0xD8, 0xE1, 0xD4), 10, false).pad(12, 14, 12, 14);
        note.setLayout(new BorderLayout());
        note.add(Ui.label("<html>Your account type is based on your registered email address.<br>"
                + "Farmer accounts use @farmer.com, while Buyer accounts use @consumer.com.</html>",
                Font.PLAIN, 11, Ui.TEXT), BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setOpaque(false);
        wrapper.add(content, BorderLayout.NORTH);
        wrapper.add(note, BorderLayout.CENTER);
        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    private JPanel accountCard(String title, String value) {
        Ui.Round card = new Ui.Round(new Color(0xD8, 0xE1, 0xD4), 10, false).pad(12, 14, 12, 14);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(Ui.label(title, Font.BOLD, 10, new Color(0x4A, 0x6A, 0x47)));
        card.add(Box.createVerticalStrut(6));
        card.add(Ui.label(value == null || value.isEmpty() ? "Not available" : value,
                Font.BOLD, 14, Ui.DARK));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        return card;
    }

    private JPanel buildAbout() {
        JPanel panel = pagePanel("About FarmLink", "A simple platform that brings farmers and buyers together.");
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        Ui.Round intro = new Ui.Round(new Color(0xD8, 0xE1, 0xD4), 10, false).pad(14, 15, 14, 15);
        intro.setLayout(new BorderLayout());
        intro.add(Ui.label("<html>FarmLink connects farmers and buyers through an online agricultural marketplace. "
                + "Farmers can showcase available products, while buyers can discover and review products that meet their needs.</html>",
                Font.PLAIN, 12, Ui.TEXT), BorderLayout.CENTER);
        addFullWidth(content, intro, 0);
        addFullWidth(content, Box.createVerticalStrut(16), 0);

        JLabel featuresTitle = Ui.label("MAIN FEATURES", Font.BOLD, 11, Ui.DARK);
        addFullWidth(content, featuresTitle, 0);
        addFullWidth(content, Box.createVerticalStrut(8), 0);
        addFullWidth(content, feature("Product Listings", "Farmers can publish products and manage inventory."), 0);
        addFullWidth(content, feature("Marketplace", "Buyers can browse, search, and filter available products."), 0);
        addFullWidth(content, feature("Shopping Cart", "Buyers can collect products and review their total price."), 0);
        addFullWidth(content, feature("Messaging", "Farmers and buyers can communicate through messages."), 0);
        addFullWidth(content, Box.createVerticalStrut(12), 0);
        JLabel footer = Ui.label("FarmLink  |  Application Information", Font.PLAIN, 10, Ui.DARK);
        addFullWidth(content, footer, 0);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(15);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // BorderLayout wrappers make each row use the full width of the content area.
    private void addFullWidth(JPanel parent, Component component, int gap) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(component, BorderLayout.CENTER);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        parent.add(row);
        if (gap > 0) parent.add(Box.createVerticalStrut(gap));
    }

    private JPanel feature(String title, String description) {
        Ui.Round row = new Ui.Round(new Color(0xD8, 0xE1, 0xD4), 9, false).pad(9, 12, 9, 12);
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.add(Ui.label(title, Font.BOLD, 12, Ui.DARK));
        row.add(Box.createVerticalStrut(3));
        row.add(Ui.label(description, Font.PLAIN, 10, Ui.TEXT));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        return row;
    }

    // ---------------- Help & Links (connected to the website) ----------------

    private JPanel buildHelp() {
        JPanel panel = pagePanel("Help & Links", "Get support and learn more on the FarmLink website.");
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        addFullWidth(content, Ui.label("HELP", Font.BOLD, 11, Ui.DARK), 8);
        addFullWidth(content, linkRow("About FarmLink", "What FarmLink is all about.",
                "About FarmLink", NOTE_WEBSITE), 8);
        addFullWidth(content, linkRow("Help Center / FAQ", "Answers to common questions.",
                "Help Center / FAQ", NOTE_FAQ), 8);
        addFullWidth(content, linkRow("Contact Support", "Reach the FarmLink team.",
                "Contact Support", NOTE_CONTACT), 8);
        addFullWidth(content, Box.createVerticalStrut(6), 0);

        addFullWidth(content, Ui.label("LEGAL", Font.BOLD, 11, Ui.DARK), 8);
        addFullWidth(content, linkRow("Privacy Policy", "How your data is handled.",
                "Privacy Policy", NOTE_PRIVACY), 8);
        addFullWidth(content, linkRow("Terms of Service", "Rules for using FarmLink.",
                "Terms of Service", NOTE_TERMS), 8);
        addFullWidth(content, Box.createVerticalStrut(6), 0);

        addFullWidth(content, Ui.label("TUTORIAL", Font.BOLD, 11, Ui.DARK), 8);
        addFullWidth(content, tutorialRow(), 8);
        addFullWidth(content, Box.createVerticalStrut(6), 0);

        addFullWidth(content, Ui.label(APP_VERSION, Font.PLAIN, 10, Ui.DARK), 0);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(15);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel linkRow(String title, String desc, String noteTitle, String note) {
        Ui.Round row = new Ui.Round(new Color(0xD8, 0xE1, 0xD4), 10, false).pad(10, 14, 10, 14);
        row.setLayout(new BorderLayout(10, 0));
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.add(Ui.label(title, Font.BOLD, 12, Ui.DARK));
        text.add(Ui.label(desc, Font.PLAIN, 10, Ui.TEXT));
        row.add(text, BorderLayout.CENTER);
        Ui.Btn open = new Ui.Btn("Open", Ui.DARK, Color.WHITE, 11);
        open.setPreferredSize(new Dimension(70, 28));
        open.addActionListener(e -> InfoNoteDialog.show(this, noteTitle, note));
        JPanel btnHolder = new JPanel(new GridBagLayout());
        btnHolder.setOpaque(false);
        btnHolder.add(open);
        row.add(btnHolder, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        return row;
    }

    /** Lets the user replay the guided tutorial from Settings (asks for the language first). */
    private JPanel tutorialRow() {
        Ui.Round row = new Ui.Round(new Color(0xD8, 0xE1, 0xD4), 10, false).pad(10, 14, 10, 14);
        row.setLayout(new BorderLayout(10, 0));
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.add(Ui.label("Replay Tutorial", Font.BOLD, 12, Ui.DARK));
        text.add(Ui.label("Walk through the buttons again, step by step.", Font.PLAIN, 10, Ui.TEXT));
        row.add(text, BorderLayout.CENTER);
        Ui.Btn play = new Ui.Btn("Start", Ui.GOLD, Ui.DARK, 11);
        play.setPreferredSize(new Dimension(70, 28));
        play.addActionListener(e -> {
            Boolean tl = TourLanguageDialog.ask(this);
            if (tl == null) return;
            Window host = getOwner();
            dispose();
            if (host instanceof TourHost) {
                SwingUtilities.invokeLater(() -> ((TourHost) host).startTour(tl));
            }
        });
        JPanel btnHolder = new JPanel(new GridBagLayout());
        btnHolder.setOpaque(false);
        btnHolder.add(play);
        row.add(btnHolder, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        return row;
    }

}
