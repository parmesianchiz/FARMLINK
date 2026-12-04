import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.swing.*;

/** A FarmLink-themed "letter" that shows a note (contact list, privacy, terms, FAQ...). */
class InfoNoteDialog extends JDialog {
    static void show(Window owner, String title, String note) {
        new InfoNoteDialog(owner, title, note).setVisible(true);
    }

    private InfoNoteDialog(Window owner, String title, String note) {
        super(owner, "FarmLink - " + title, Dialog.ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Ui.PAGE);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        Ui.Round banner = new Ui.Round(Ui.BANNER, 13, false).pad(14, 18, 14, 18);
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));
        banner.add(Ui.label(title.toUpperCase(), Font.BOLD, 18, Color.WHITE));
        banner.add(Box.createVerticalStrut(3));
        banner.add(Ui.label("FarmLink  |  Connecting Farmers and Buyers", Font.PLAIN, 11,
                new Color(0xE5, 0xED, 0xE2)));
        root.add(banner, BorderLayout.NORTH);

        Ui.Round paper = new Ui.Round(Ui.CARD, 12, false).pad(14, 16, 14, 16);
        paper.setLayout(new BorderLayout());
        JTextArea text = new JTextArea(note);
        text.setFont(Ui.f(Font.PLAIN, 12));
        text.setForeground(Ui.TEXT);
        text.setOpaque(false);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setBorder(BorderFactory.createEmptyBorder());
        text.setCaretPosition(0);
        JScrollPane sp = new JScrollPane(text);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(14);
        paper.add(sp, BorderLayout.CENTER);
        root.add(paper, BorderLayout.CENTER);

        Ui.Btn ok = new Ui.Btn("Close", Ui.DARK, Color.WHITE, 12);
        ok.setPreferredSize(new Dimension(90, 32));
        ok.addActionListener(e -> dispose());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        actions.setOpaque(false);
        actions.add(ok);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        setSize(460, 460);
        setMinimumSize(new Dimension(380, 340));
        setLocationRelativeTo(owner);
    }
}
