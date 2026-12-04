import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

class Store {
    static final String[] CATEGORIES = {"Fruits", "Vegetables", "Dairy", "Pantry", "Meat", "Fish"};
    static final String[] UNITS = {"Per kg", "Per unit", "Per dozen", "Per pack"};

    // Starts empty: products only appear after a farmer adds them.
    static final List<Product> products = new ArrayList<>();
    static double totalSales = 0;

    // ---------------- messaging ----------------

    static class Msg {
        final String from, to, text;
        final long time;

        Msg(String from, String to, String text, long time) {
            this.from = from;
            this.to = to;
            this.text = text;
            this.time = time;
        }
    }

    static final List<Msg> messages = new ArrayList<>();
    private static final File MSG_FILE = new File("data/messages.txt");

    static {
        loadMessages();
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\n", "\\n").replace("\t", "\\t");
    }

    private static String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                sb.append(n == 'n' ? '\n' : n == 't' ? '\t' : n);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static void loadMessages() {
        if (!MSG_FILE.exists()) return;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(MSG_FILE), "UTF-8"))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] p = line.split("\t", 4);
                if (p.length < 4) continue;
                try {
                    messages.add(new Msg(p[0], p[1], unescape(p[3]), Long.parseLong(p[2])));
                } catch (NumberFormatException ignored) { }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    static void send(String from, String to, String text) {
        Msg m = new Msg(from.toLowerCase(), to.toLowerCase(), text, System.currentTimeMillis());
        messages.add(m);
        try (PrintWriter w = new PrintWriter(new OutputStreamWriter(new FileOutputStream(MSG_FILE, true), "UTF-8"))) {
            w.println(m.from + "\t" + m.to + "\t" + m.time + "\t" + escape(m.text));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    /** All messages between two people, oldest first. */
    static List<Msg> conversation(String a, String b) {
        List<Msg> out = new ArrayList<>();
        for (Msg m : messages) {
            if ((m.from.equalsIgnoreCase(a) && m.to.equalsIgnoreCase(b))
                    || (m.from.equalsIgnoreCase(b) && m.to.equalsIgnoreCase(a))) out.add(m);
        }
        return out;
    }

    /** The most recent message that involves this person (or null). */
    static Msg last(String me) {
        for (int i = messages.size() - 1; i >= 0; i--) {
            Msg m = messages.get(i);
            if (m.from.equalsIgnoreCase(me) || m.to.equalsIgnoreCase(me)) return m;
        }
        return null;
    }

    /** Emails of everyone this person has exchanged messages with, most recent first. */
    static List<String> partners(String me) {
        List<String> out = new ArrayList<>();
        for (int i = messages.size() - 1; i >= 0; i--) {
            Msg m = messages.get(i);
            String other = m.from.equalsIgnoreCase(me) ? m.to : (m.to.equalsIgnoreCase(me) ? m.from : null);
            if (other != null && !out.contains(other)) out.add(other);
        }
        return out;
    }

    // ---------------- products ----------------

    static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format("%.2f", v);
    }

    static int activeCount() {
        int n = 0;
        for (Product p : products) if (p.active) n++;
        return n;
    }

    static Color colorFor(String cat) {
        switch (cat) {
            case "Fruits": return new Color(0xF2, 0x8C, 0x28);
            case "Vegetables": return new Color(0x5F, 0xA3, 0x4A);
            case "Dairy": return new Color(0xC9, 0xA2, 0x7A);
            case "Pantry": return new Color(0xE0, 0xA2, 0x1A);
            case "Meat": return new Color(0xB5, 0x43, 0x3A);
            case "Fish": return new Color(0x4F, 0x87, 0xB5);
            default: return new Color(0x8D, 0xA5, 0x8A);
        }
    }
}
