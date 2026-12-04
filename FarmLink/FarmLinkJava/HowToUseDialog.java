import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.swing.*;

/** The "i" button: a step-by-step guide for the Farmer or Buyer page, in English or Tagalog. */
class HowToUseDialog extends JDialog {

    private static final String[][] FARMER_EN = {
        {"Open Your Dashboard", "After you log in, your dashboard opens. At the top you see Total sales, Active listing and Pending orders. Below them is your product inventory."},
        {"Add a Product", "Click + Add Product (or the box icon on the left). Fill in the product name, category, description, price, unit, stock quantity and date. To add a photo, click the upload box or drag an image into it. A live preview appears on the right."},
        {"Publish or Save as Draft", "Choose PUBLISH LISTING to show the product in the marketplace, or SAVE AS DRAFT to keep it hidden for now."},
        {"Manage Your Inventory", "Use the search bar and the Status and Category filters to find a product. Select a product in the table and click Edit to change its price or stock, or to switch it between Active and Draft. Use the arrows at the bottom to change pages."},
        {"Talk to Buyers", "Click Open Messages in the right panel. Buyers who write to you appear in the list. Select one to read the conversation and reply."},
        {"Check Active Orders", "The Active Orders panel shows your current order list. Click Mark as Ready to remove the first order from the list."},
        {"Account and Notifications", "At the top of the right panel, the person icon shows your name and the Log out option, the bell shows notifications, and the gear opens Settings."}
    };

    private static final String[][] FARMER_TL = {
        {"Buksan ang Dashboard", "Pagkatapos mong mag-log in, bubukas ang iyong dashboard. Nasa itaas ang Total sales, Active listing, at Pending orders. Nasa ibaba naman ang listahan ng iyong mga produkto."},
        {"Magdagdag ng Produkto", "I-click ang + Add Product (o ang icon na kahon sa kaliwa). Ilagay ang pangalan ng produkto, kategorya, paglalarawan, presyo, unit, dami ng stock, at petsa. Para maglagay ng larawan, i-click ang upload box o i-drag ang larawan dito. Makikita mo ang preview sa kanan."},
        {"I-publish o I-save bilang Draft", "Piliin ang PUBLISH LISTING para lumabas ang produkto sa marketplace, o SAVE AS DRAFT para itago muna ito."},
        {"Pamahalaan ang Inventory", "Gamitin ang search bar at ang mga filter na Status at Category para mahanap ang produkto. Pumili ng produkto sa table at i-click ang Edit para baguhin ang presyo o stock, o para gawin itong Active o Draft. Gamitin ang mga arrow sa ibaba para lumipat ng pahina."},
        {"Makipag-usap sa mga Buyer", "I-click ang Open Messages sa kanang panel. Lalabas sa listahan ang mga buyer na nag-message sa iyo. Pumili ng isa para basahin ang usapan at sumagot."},
        {"Tingnan ang Active Orders", "Ipinapakita ng Active Orders panel ang kasalukuyang listahan ng iyong mga order. I-click ang Mark as Ready para alisin ang unang order sa listahan."},
        {"Account at Notifications", "Sa itaas ng kanang panel, ang icon ng tao ay nagpapakita ng iyong pangalan at ng Log out, ang kampana ay para sa mga notification, at ang gear ay para sa Settings."}
    };

    private static final String[][] BUYER_EN = {
        {"Explore the Marketplace", "After you log in, the Marketplace shows the products posted by registered farmers."},
        {"Search for Products", "Use the search bar to find a product by name. Suggestions appear as you type. Click one to choose it."},
        {"Use the Filters", "Use Category and Price Range to narrow down the products you see."},
        {"Add Products to Your Cart", "Click ADD TO CART on a product you want. It is added to your shopping cart."},
        {"Review Your Cart", "Click the cart icon at the top of the right panel to see your selected products and the total price."},
        {"Message the Farmers", "Click Open Messages, choose a farmer from the list, type your message and press Send."},
        {"Orders and Account", "The MY ORDERS panel lists your orders. The person icon shows your name and the Log out option, the bell shows notifications, and the gear opens Settings."}
    };

    private static final String[][] BUYER_TL = {
        {"Tingnan ang Marketplace", "Pagkatapos mong mag-log in, makikita sa Marketplace ang mga produktong inilagay ng mga rehistradong magsasaka."},
        {"Maghanap ng Produkto", "Gamitin ang search bar para hanapin ang produkto ayon sa pangalan. Lalabas ang mga suhestiyon habang nagta-type ka. I-click ang isa para piliin ito."},
        {"Gumamit ng mga Filter", "Gamitin ang Category at Price Range para paliitin ang mga produktong ipinapakita."},
        {"Idagdag sa Cart", "I-click ang ADD TO CART sa produktong gusto mo. Madaragdag ito sa iyong shopping cart."},
        {"Tingnan ang Iyong Cart", "I-click ang icon ng cart sa itaas ng kanang panel para makita ang mga napili mong produkto at ang kabuuang presyo."},
        {"Makipag-usap sa mga Magsasaka", "I-click ang Open Messages, pumili ng magsasaka sa listahan, i-type ang iyong mensahe, at pindutin ang Send."},
        {"Mga Order at Account", "Ipinapakita ng MY ORDERS panel ang iyong mga order. Ang icon ng tao ay nagpapakita ng iyong pangalan at ng Log out, ang kampana ay para sa mga notification, at ang gear ay para sa Settings."}
    };

    private final boolean farmer;
    private boolean tagalog = false;
    private final JLabel title = Ui.label(" ", Font.BOLD, 21, Color.WHITE);
    private final JLabel subtitle = Ui.label(" ", Font.PLAIN, 12, new Color(0xE5, 0xED, 0xE2));
    private final JLabel langLabel = Ui.label(" ", Font.BOLD, 12, Ui.DARK);
    private final Ui.Btn englishBtn = new Ui.Btn("English", Ui.DARK, Color.WHITE, 12);
    private final Ui.Btn tagalogBtn = new Ui.Btn("Tagalog", Ui.CARD, Ui.DARK, 12);
    private final Ui.Btn tourBtn = new Ui.Btn("Start Tutorial", Ui.GOLD, Ui.DARK, 12);
    private final JPanel content = new JPanel();
    private final JScrollPane scroll;

    HowToUseDialog(Window owner, String role) {
        super(owner, "FarmLink - How to Use", Dialog.ModalityType.APPLICATION_MODAL);
        this.farmer = role.equals("Farmer");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Ui.PAGE);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        Ui.Round header = new Ui.Round(Ui.BANNER, 14, false).pad(15, 20, 15, 18);
        header.setLayout(new BorderLayout(12, 0));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(4));
        heading.add(subtitle);
        header.add(heading, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        Ui.Round panel = new Ui.Round(Ui.CARD, 13, false).pad(16, 18, 16, 18);
        panel.setLayout(new BorderLayout(0, 12));
        JPanel langRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        langRow.setOpaque(false);
        langRow.add(langLabel);
        langRow.add(englishBtn);
        langRow.add(tagalogBtn);
        englishBtn.setPreferredSize(new Dimension(90, 28));
        tagalogBtn.setPreferredSize(new Dimension(90, 28));
        englishBtn.addActionListener(e -> { tagalog = false; render(); });
        tagalogBtn.addActionListener(e -> { tagalog = true; render(); });

        // Start Tutorial now sits at the bottom middle and asks for the language first.
        tourBtn.setPreferredSize(new Dimension(200, 34));
        tourBtn.addActionListener(e -> {
            Boolean tl = TourLanguageDialog.ask(this);
            if (tl == null) return;              // popup was closed
            Window host = getOwner();
            dispose();
            if (host instanceof TourHost) {
                SwingUtilities.invokeLater(() -> ((TourHost) host).startTour(tl));
            }
        });
        panel.add(langRow, BorderLayout.NORTH);  // language toggle for the written guide stays on top

        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(15);
        panel.add(scroll, BorderLayout.CENTER);

        JPanel tourRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        tourRow.setOpaque(false);
        tourRow.add(tourBtn);
        panel.add(tourRow, BorderLayout.SOUTH);
        root.add(panel, BorderLayout.CENTER);

        JLabel footer = Ui.label("FarmLink  |  Connecting Farmers and Buyers", Font.PLAIN, 10, Ui.DARK);
        footer.setHorizontalAlignment(SwingConstants.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        setSize(760, 590);
        setMinimumSize(new Dimension(650, 500));
        setLocationRelativeTo(owner);
        render();
    }

    private void styleLang(Ui.Btn b, boolean selected) {
        b.bg = selected ? Ui.DARK : Ui.CARD;
        b.setForeground(selected ? Color.WHITE : Ui.DARK);
        b.repaint();
    }

    private void render() {
        String[][] steps = farmer ? (tagalog ? FARMER_TL : FARMER_EN) : (tagalog ? BUYER_TL : BUYER_EN);
        title.setText(tagalog ? "PAANO GAMITIN" : "HOW TO USE");
        if (farmer) {
            subtitle.setText(tagalog ? "Gabay para sa Farmer Page: pamahalaan ang iyong mga produkto at makipag-usap sa mga buyer."
                    : "Farmer's guide: manage your products and talk to buyers.");
        } else {
            subtitle.setText(tagalog ? "Gabay para sa Buyer Page: maghanap ng produkto at makipag-usap sa mga magsasaka."
                    : "Buyer's guide: find products and talk to farmers.");
        }
        langLabel.setText(tagalog ? "Wika:" : "Language:");
        tourBtn.setText(tagalog ? "Simulan ang Tutorial" : "Start Tutorial");
        styleLang(englishBtn, !tagalog);
        styleLang(tagalogBtn, tagalog);

        content.removeAll();
        for (int i = 0; i < steps.length; i++) {
            content.add(step(String.format("%02d", i + 1), steps[i][0], steps[i][1]));
        }
        if (!farmer) {
            Ui.Round note = new Ui.Round(new Color(0xF1, 0xE3, 0xC3), 10, false).pad(11, 13, 11, 13);
            note.setLayout(new BorderLayout());
            String text = tagalog
                    ? "<html><div style='width:480px'><b>Kasalukuyang limitasyon:</b> Maaari kang magdagdag ng produkto sa cart at tingnan ang kabuuang presyo. Hindi pa available ang checkout at paglalagay ng order.</div></html>"
                    : "<html><div style='width:480px'><b>Current limitation:</b> You can add products to your cart and review the total. Checkout and order placement are not yet available.</div></html>";
            note.add(Ui.label(text, Font.PLAIN, 11, Ui.TEXT), BorderLayout.CENTER);
            note.setAlignmentX(Component.LEFT_ALIGNMENT);
            note.setMaximumSize(new Dimension(Integer.MAX_VALUE, note.getPreferredSize().height));
            content.add(note);
        }
        content.revalidate();
        content.repaint();
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
    }

    private JPanel step(String number, String title, String description) {
        Ui.Round card = new Ui.Round(new Color(0xD8, 0xE1, 0xD4), 10, false).pad(10, 12, 10, 12);
        card.setLayout(new BorderLayout(11, 0));
        Ui.Round badge = new Ui.Round(Ui.DARK, 9, false);
        badge.setLayout(new GridBagLayout());
        badge.setPreferredSize(new Dimension(36, 36));
        badge.add(Ui.label(number, Font.BOLD, 11, Color.WHITE));
        JPanel badgeHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeHolder.setOpaque(false);
        badgeHolder.add(badge);
        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.add(Ui.label(title, Font.BOLD, 12, Ui.DARK));
        details.add(Box.createVerticalStrut(4));
        details.add(Ui.label("<html><div style='width:480px'>" + description + "</div></html>",
                Font.PLAIN, 11, Ui.TEXT));
        card.add(badgeHolder, BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 9, 0));
        wrapper.add(card, BorderLayout.CENTER);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, wrapper.getPreferredSize().height));
        return wrapper;
    }
}
