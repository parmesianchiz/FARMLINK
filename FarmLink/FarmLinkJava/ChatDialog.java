import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

class ChatDialog extends JDialog {

    private final String myName, myEmail, myRole;
    private final Runnable onChange;

    private final DefaultListModel<String[]> contactModel = new DefaultListModel<>();
    private final JList<String[]> contactList = new JList<>(contactModel);
    private final Ui.Field contactSearch = new Ui.Field("Search", Color.WHITE);
    private final JLabel emptyHint = Ui.label(" ", Font.PLAIN, 11, new Color(0x55, 0x55, 0x55));

    private final JLabel header = Ui.label("Select a conversation", Font.BOLD, 15, Ui.DARK);
    private final JPanel thread = new JPanel();
    private final JScrollPane threadScroll;
    private final Ui.Field input = new Ui.Field("Type a message...", Color.WHITE);
    private final Ui.Btn send = new Ui.Btn("Send", Ui.DARK, Color.WHITE, 12);

    private String current = null;
    private String currentName = "";
    private boolean loading = false;
    private int seenCount = -1;
    private final Timer poll;

    ChatDialog(Window owner, String myName, String myEmail, String myRole, Runnable onChange) {
        super(owner, "FarmLink - Messages", Dialog.ModalityType.MODELESS);
        this.myName = myName;
        this.myEmail = myEmail;
        this.myRole = myRole;
        this.onChange = onChange;
        // show who is logged in (this also makes use of myName)
        setTitle("FarmLink - Messages (" + this.myName + ")");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.PAGE);

        // ---- left: contacts ----
        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setBackground(Ui.CARD);
        left.setPreferredSize(new Dimension(240, 0));
        left.setBorder(BorderFactory.createEmptyBorder(14, 12, 12, 12));
        left.add(Ui.label(myRole.equals("Farmer") ? "BUYERS" : "FARMERS", Font.BOLD, 14, Ui.DARK),
                BorderLayout.NORTH);

        JPanel leftBody = new JPanel(new BorderLayout(0, 8));
        leftBody.setOpaque(false);
        contactSearch.setPreferredSize(new Dimension(100, 30));
        leftBody.add(contactSearch, BorderLayout.NORTH);

        contactList.setBackground(Ui.CARD);
        contactList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        contactList.setFixedCellHeight(48);
        contactList.setCellRenderer((list, val, idx, sel, foc) -> {
            JPanel p = new JPanel(new GridLayout(2, 1, 0, 1));
            p.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            p.setBackground(sel ? Ui.FORM : Ui.CARD);
            p.add(Ui.label(Ui.trunc(val[0], 24), Font.BOLD, 12, Ui.DARK));
            p.add(Ui.label(Ui.trunc(val[2], 28), Font.PLAIN, 11, new Color(0x55, 0x55, 0x55)));
            return p;
        });
        JScrollPane cs = new JScrollPane(contactList);
        cs.setBorder(null);
        cs.getViewport().setBackground(Ui.CARD);
        leftBody.add(cs, BorderLayout.CENTER);
        leftBody.add(emptyHint, BorderLayout.SOUTH);
        left.add(leftBody, BorderLayout.CENTER);
        root.add(left, BorderLayout.WEST);

        // ---- right: conversation ----
        JPanel right = new JPanel(new BorderLayout(0, 8));
        right.setOpaque(false);
        right.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        right.add(header, BorderLayout.NORTH);

        thread.setLayout(new BoxLayout(thread, BoxLayout.Y_AXIS));
        thread.setOpaque(false);
        thread.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
        JPanel host = new JPanel(new BorderLayout());
        host.setBackground(Ui.PAGE);
        host.add(thread, BorderLayout.NORTH);
        threadScroll = new JScrollPane(host, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        threadScroll.setBorder(BorderFactory.createLineBorder(new Color(0xE0, 0xE4, 0xDE)));
        threadScroll.getViewport().setBackground(Ui.PAGE);
        threadScroll.getVerticalScrollBar().setUnitIncrement(16);
        right.add(threadScroll, BorderLayout.CENTER);

        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setOpaque(false);
        input.setPreferredSize(new Dimension(100, 36));
        send.setPreferredSize(new Dimension(80, 36));
        bar.add(input, BorderLayout.CENTER);
        bar.add(send, BorderLayout.EAST);
        right.add(bar, BorderLayout.SOUTH);
        root.add(right, BorderLayout.CENTER);

        setContentPane(root);
        setSize(780, 500);
        setMinimumSize(new Dimension(620, 380));
        setLocationRelativeTo(owner);

        // ---- behaviour ----
        contactList.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || loading) return;
            String[] c = contactList.getSelectedValue();
            if (c == null) return;
            current = c[1];
            currentName = c[0];
            showThread();
            input.requestFocusInWindow();
        });
        Ui.onChange(contactSearch, this::loadContacts);
        send.addActionListener(e -> sendMessage());
        input.addActionListener(e -> sendMessage());

        poll = new Timer(1500, e -> {
            if (Store.messages.size() != seenCount) refreshAll();
        });
        poll.start();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                poll.stop();
                onChange.run();
            }
        });

        refreshAll();
    }

    private void refreshAll() {
        seenCount = Store.messages.size();
        loadContacts();
        showThread();
        onChange.run();
    }

    private void loadContacts() {
        String keep = current;
        String q = contactSearch.getText().trim().toLowerCase();
        String otherRole = myRole.equals("Farmer") ? "Buyer" : "Farmer";
        List<String[]> pool = UserStore.usersWithRole(otherRole);

        List<String[]> src = new ArrayList<>();
        if (myRole.equals("Farmer")) {
            // farmers see only the buyers who have written to them (most recent first)
            for (String email : Store.partners(myEmail)) {
                String[] found = null;
                for (String[] u : pool) if (u[1].equalsIgnoreCase(email)) { found = u; break; }
                src.add(found != null ? found : new String[]{email, email});
            }
        } else {
            // buyers can message any registered farmer
            src.addAll(pool);
        }

        loading = true;
        contactModel.clear();
        int select = -1;
        for (String[] u : src) {
            if (!q.isEmpty() && !u[0].toLowerCase().contains(q) && !u[1].toLowerCase().contains(q)) continue;
            List<Store.Msg> conv = Store.conversation(myEmail, u[1]);
            String last = conv.isEmpty() ? " " : (conv.get(conv.size() - 1).from.equals(myEmail) ? "You: " : "")
                    + conv.get(conv.size() - 1).text;
            contactModel.addElement(new String[]{u[0], u[1], last});
            if (u[1].equalsIgnoreCase(keep)) select = contactModel.size() - 1;
        }
        if (select >= 0) contactList.setSelectedIndex(select);
        loading = false;

        if (contactModel.isEmpty()) {
            emptyHint.setText(myRole.equals("Farmer")
                    ? "<html>No messages yet. Buyers who write to you will show up here.</html>"
                    : "<html>No farmers have signed up yet.</html>");
        } else {
            emptyHint.setText(" ");
        }
    }

    private void showThread() {
        thread.removeAll();
        if (current == null) {
            header.setText("Select a conversation");
        } else {
            header.setText(currentName);
            List<Store.Msg> conv = Store.conversation(myEmail, current);
            if (conv.isEmpty()) {
                JLabel hi = Ui.label("No messages yet - say hello to " + currentName + "!",
                        Font.PLAIN, 12, new Color(0x55, 0x55, 0x55));
                hi.setAlignmentX(Component.CENTER_ALIGNMENT);
                thread.add(hi);
            }
            for (Store.Msg m : conv) {
                thread.add(bubbleRow(m));
                thread.add(Box.createVerticalStrut(8));
            }
        }
        input.setEnabled(current != null);
        send.setEnabled(current != null);
        thread.revalidate();
        thread.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar b = threadScroll.getVerticalScrollBar();
            b.setValue(b.getMaximum());
        });
    }

    private JPanel bubbleRow(Store.Msg m) {
        boolean mine = m.from.equals(myEmail);
        Ui.Round bubble = new Ui.Round(mine ? Ui.DARK : new Color(0xE6, 0xEA, 0xE3), 16, false).pad(8, 12, 8, 12);
        bubble.setLayout(new BorderLayout());

        String body = Ui.esc(m.text).replace("\n", "<br>");
        JLabel text = new JLabel("<html>" + body + "</html>");
        text.setFont(Ui.f(Font.PLAIN, 13));
        text.setForeground(mine ? Color.WHITE : Ui.TEXT);
        if (text.getPreferredSize().width > 280) {
            text.setText("<html><div style='width:280px'>" + body + "</div></html>");
        }
        bubble.add(text);

        String when = java.time.LocalDateTime
                .ofInstant(java.time.Instant.ofEpochMilli(m.time), java.time.ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("MMM d, h:mm a"));
        JLabel time = Ui.label(when, Font.PLAIN, 10, new Color(0x77, 0x77, 0x77));

        float ax = mine ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT;
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        bubble.setAlignmentX(ax);
        time.setAlignmentX(ax);
        col.add(bubble);
        col.add(time);

        JPanel row = new JPanel(new FlowLayout(mine ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.add(col);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private void sendMessage() {
        String t = input.getText().trim();
        if (t.isEmpty()) return;
        if (current == null) {
            JOptionPane.showMessageDialog(this, "Pick someone from the list first.");
            return;
        }
        Store.send(myEmail, current, t);
        input.setText("");
        refreshAll();
    }
}
