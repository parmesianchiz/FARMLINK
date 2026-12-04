import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.swing.*;

/** Small popup that asks which language the tutorial should use. */
class TourLanguageDialog extends JDialog {
    private Boolean tagalog = null; // null = cancelled

    /** Returns TRUE for Tagalog, FALSE for English, null if the popup was closed. */
    static Boolean ask(Window owner) {
        TourLanguageDialog d = new TourLanguageDialog(owner);
        d.setVisible(true);
        return d.tagalog;
    }

    private TourLanguageDialog(Window owner) {
        super(owner, "FarmLink - Tutorial", Dialog.ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Ui.PAGE);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        Ui.Round banner = new Ui.Round(Ui.BANNER, 13, false).pad(14, 17, 14, 17);
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));
        banner.add(Ui.label("TUTORIAL", Font.BOLD, 18, Color.WHITE));
        banner.add(Box.createVerticalStrut(4));
        banner.add(Ui.label("Choose your language / Piliin ang wika", Font.PLAIN, 11,
                new Color(0xE5, 0xED, 0xE2)));
        root.add(banner, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        Ui.Btn en = new Ui.Btn("English", Ui.DARK, Color.WHITE, 14);
        Ui.Btn tl = new Ui.Btn("Tagalog", Ui.GOLD, Ui.DARK, 14);
        en.setPreferredSize(new Dimension(100, 46));
        tl.setPreferredSize(new Dimension(100, 46));
        en.addActionListener(e -> { tagalog = false; dispose(); });
        tl.addActionListener(e -> { tagalog = true; dispose(); });
        buttons.add(en);
        buttons.add(tl);
        root.add(buttons, BorderLayout.CENTER);

        JLabel skip = Ui.label("Skip for now / Laktawan muna", Font.PLAIN, 11, new Color(0x6B, 0x7F, 0x68));
        skip.setHorizontalAlignment(SwingConstants.CENTER);
        skip.setCursor(Ui.HAND);
        skip.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { dispose(); }
        });
        root.add(skip, BorderLayout.SOUTH);

        setContentPane(root);
        setSize(380, 250);
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}
