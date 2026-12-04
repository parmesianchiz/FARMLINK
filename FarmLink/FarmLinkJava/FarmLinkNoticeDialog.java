import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.swing.*;

/** A FarmLink-themed confirmation dialog used after successful account creation. */
class FarmLinkNoticeDialog extends JDialog {
    static void show(Window owner, String title, String message, String detail) {
        FarmLinkNoticeDialog dialog = new FarmLinkNoticeDialog(owner, title, message, detail);
        dialog.setVisible(true);
    }

    private FarmLinkNoticeDialog(Window owner, String title, String message, String detail) {
        super(owner, "FarmLink", Dialog.ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Ui.PAGE);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        Ui.Round banner = new Ui.Round(Ui.BANNER, 13, false).pad(15, 17, 15, 17);
        banner.setLayout(new BorderLayout(12, 0));
        JLabel mark = Ui.label("✓", Font.BOLD, 25, Color.WHITE);
        mark.setHorizontalAlignment(SwingConstants.CENTER);
        Ui.Round markBox = new Ui.Round(new Color(0x2D, 0x6B, 0x43), 10, false);
        markBox.setLayout(new GridBagLayout());
        markBox.setPreferredSize(new Dimension(44, 44));
        markBox.add(mark);
        banner.add(markBox, BorderLayout.WEST);
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(Ui.label(title, Font.BOLD, 18, Color.WHITE));
        heading.add(Box.createVerticalStrut(4));
        heading.add(Ui.label("Welcome to FarmLink.", Font.PLAIN, 11, new Color(0xE5, 0xED, 0xE2)));
        banner.add(heading, BorderLayout.CENTER);
        root.add(banner, BorderLayout.NORTH);

        Ui.Round body = new Ui.Round(Ui.CARD, 11, false).pad(16, 17, 16, 17);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        JLabel messageLabel = Ui.label(message, Font.BOLD, 14, Ui.DARK);
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(messageLabel);
        body.add(Box.createVerticalStrut(7));

        // JTextArea wraps the supporting message instead of clipping it like a JLabel.
        JTextArea detailText = new JTextArea(detail);
        detailText.setFont(Ui.f(Font.PLAIN, 12));
        detailText.setForeground(Ui.TEXT);
        detailText.setOpaque(false);
        detailText.setEditable(false);
        detailText.setFocusable(false);
        detailText.setLineWrap(true);
        detailText.setWrapStyleWord(true);
        detailText.setBorder(BorderFactory.createEmptyBorder());
        detailText.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailText.setRows(2);
        detailText.setColumns(32);
        body.add(detailText);
        root.add(body, BorderLayout.CENTER);

        Ui.Btn button = new Ui.Btn("Continue to Login", Ui.DARK, Color.WHITE, 12);
        button.addActionListener(e -> dispose());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(button);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        setSize(440, 250);
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}
