import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.regex.Pattern;
import javax.swing.*;

/** Stores accounts in users.properties and has the email/role helpers. */
class UserStore {
    static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@(farmer|consumer)\\.com$", Pattern.CASE_INSENSITIVE);

    static String roleOf(String email) {
        String e = email.toLowerCase();
        if (!EMAIL.matcher(e).matches()) return null;
        return e.endsWith("@farmer.com") ? "Farmer" : "Buyer";
    }

    /** Returns {name, email} for every registered user with the given role ("Farmer" or "Buyer"). */
    static List<String[]> usersWithRole(String role) {
        List<String[]> out = new ArrayList<>();
        File f = new File("data/users.properties");
        Properties pr = new Properties();
        if (f.exists()) {
            try (InputStream in = new FileInputStream(f)) {
                pr.load(in);
            } catch (IOException ignored) { }
        }
        for (String key : pr.stringPropertyNames()) {
            String[] p = pr.getProperty(key).split("\\|", 4);
            if (p.length == 4 && p[2].equals(role)) out.add(new String[]{p[3], key});
        }
        out.sort((a, b) -> a[0].compareToIgnoreCase(b[0]));
        return out;
    }

    static String nameOf(String email) {
        for (String role : new String[]{"Farmer", "Buyer"}) {
            for (String[] u : usersWithRole(role)) {
                if (u[1].equalsIgnoreCase(email)) return u[0];
            }
        }
        return email;
    }

    private final File file = new File("data/users.properties");
    private final Properties props = new Properties();

    UserStore() {
        if (file.exists()) {
            try (InputStream in = new FileInputStream(file)) {
                props.load(in);
            } catch (IOException ignored) { }
        }
    }

    boolean exists(String email) {
        return props.containsKey(email.toLowerCase());
    }

    void add(String name, String email, String password) {
        String salt = Long.toHexString(new SecureRandom().nextLong());
        String value = salt + "|" + hash(salt, password) + "|" + roleOf(email) + "|" + name.replace("|", " ");
        props.setProperty(email.toLowerCase(), value);
        save();
    }

    private void save() {
        try (OutputStream out = new FileOutputStream(file)) {
            props.store(out, "FarmLink users");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    /** Replaces the password (new salt + hash), keeping the role and name. */
    boolean resetPassword(String email, String newPassword) {
        String key = email.toLowerCase();
        String v = props.getProperty(key);
        if (v == null) return false;
        String[] p = v.split("\\|", 4);
        if (p.length < 4) return false;
        String salt = Long.toHexString(new SecureRandom().nextLong());
        props.setProperty(key, salt + "|" + hash(salt, newPassword) + "|" + p[2] + "|" + p[3]);
        save();
        return true;
    }

    /** Returns {name, role, email} or null when the login is wrong. */
    String[] login(String email, String password) {
        String v = props.getProperty(email.toLowerCase());
        if (v == null) return null;
        String[] p = v.split("\\|", 4);
        if (p.length < 4 || !hash(p[0], password).equals(p[1])) return null;
        return new String[]{p[3], p[2], email.toLowerCase()};
    }

    private static String hash(String salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest((salt + password).getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
