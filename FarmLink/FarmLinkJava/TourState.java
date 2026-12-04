import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.HashSet;
import java.util.Set;
import javax.swing.*;

/** Remembers which accounts have already seen the first-time tutorial. */
final class TourState {
    private static final File FILE = new File("data/tour_seen.txt");

    private TourState() { }

    static boolean isFirstVisit(String email) {
        return !load().contains(email.toLowerCase());
    }

    static void markSeen(String email) {
        Set<String> seen = load();
        seen.add(email.toLowerCase());
        try (PrintWriter w = new PrintWriter(new OutputStreamWriter(new FileOutputStream(FILE), "UTF-8"))) {
            for (String e : seen) w.println(e);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private static Set<String> load() {
        Set<String> out = new HashSet<>();
        if (!FILE.exists()) return out;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(FILE), "UTF-8"))) {
            String line;
            while ((line = r.readLine()) != null) {
                if (!line.trim().isEmpty()) out.add(line.trim());
            }
        } catch (IOException ignored) { }
        return out;
    }
}
