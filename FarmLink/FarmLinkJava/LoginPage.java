import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.swing.*;

public class LoginPage extends JFrame {

    static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(style, size));
        l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    static <T extends JComponent> T full(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    static JLabel link(String text, Runnable action) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.PLAIN, 14));
        l.setForeground(Theme.GREEN);
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { action.run(); }
        });
        return l;
    }

    static JPanel footer(String question, String linkText, Runnable action) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        p.setOpaque(false);
        p.add(label(question, Font.PLAIN, 14, Theme.TEXT));
        p.add(link(linkText, action));
        return full(p);
    }

    static JLabel messageLabel() {
        JLabel l = label(" ", Font.PLAIN, 13, Theme.ERROR);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return full(l);
    }

    private final UserStore store = new UserStore();
    private final CardLayout cards = new CardLayout();
    private final JPanel host = new JPanel(cards);

    private final JTextField loginEmail = new JTextField();
    private final JPasswordField loginPass = new JPasswordField();
    private final JLabel loginMsg = messageLabel();
    private final RoundButton loginBtn = new RoundButton("Log in");

    private final JTextField signName = new JTextField();
    private final JTextField signEmail = new JTextField();
    private final JPasswordField signPass = new JPasswordField();
    private final JPasswordField signConfirm = new JPasswordField();
    private final JLabel signMsg = messageLabel();
    private final RoundButton signBtn = new RoundButton("Sign up");

    private final JTextField forgotEmail = new JTextField();
    private final JPasswordField forgotPass = new JPasswordField();
    private final JPasswordField forgotConfirm = new JPasswordField();
    private final JLabel forgotMsg = messageLabel();
    private final RoundButton forgotBtn = new RoundButton("Reset Password");

    private final JLabel welcomeTitle = label("Welcome!", Font.PLAIN, 28, Theme.TEXT);
    private final JLabel welcomeRole = label(" ", Font.PLAIN, 16, Theme.MUTED);

    public LoginPage() {
        super("FarmLink");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        GlassPanel glass = new GlassPanel();
        BackgroundPanel background = new BackgroundPanel(glass);
        glass.bg = background;

        host.setOpaque(false);
        host.add(buildLogin(), "login");
        host.add(buildSignup(), "signup");
        host.add(buildForgot(), "forgot");
        host.add(buildWelcome(), "welcome");
        glass.add(host, BorderLayout.CENTER);

        setContentPane(background);
        background.setPreferredSize(new Dimension(1280, 720));
        pack();
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        show("login");
    }

    private void show(String name) {
        loginMsg.setText(" ");
        signMsg.setText(" ");
        forgotMsg.setText(" ");
        if (name.equals("forgot")) {
            forgotPass.setText("");
            forgotConfirm.setText("");
        }
        cards.show(host, name);
        if (name.equals("login")) getRootPane().setDefaultButton(loginBtn);
        else if (name.equals("signup")) getRootPane().setDefaultButton(signBtn);
        else if (name.equals("forgot")) getRootPane().setDefaultButton(forgotBtn);
        else getRootPane().setDefaultButton(null);
    }

    private JPanel buildLogin() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel title = label("Log in to your account", Font.PLAIN, 22, Theme.TEXT);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(full(title));
        p.add(Box.createVerticalStrut(36));

        p.add(label("Email Address", Font.PLAIN, 14, Theme.TEXT));
        p.add(Box.createVerticalStrut(6));
        p.add(new RoundedBox(loginEmail));
        p.add(Box.createVerticalStrut(18));

        p.add(label("Password", Font.PLAIN, 14, Theme.TEXT));
        p.add(Box.createVerticalStrut(6));
        p.add(new PasswordBox(loginPass));
        p.add(Box.createVerticalStrut(8));

        JPanel forgotRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        forgotRow.setOpaque(false);
        JLabel forgot = link("Forgot Password?", () -> {
            forgotEmail.setText(loginEmail.getText().trim());
            show("forgot");
        });
        forgot.setForeground(Theme.TEXT);
        forgotRow.add(forgot);
        p.add(full(forgotRow));
        p.add(Box.createVerticalStrut(18));

        p.add(loginMsg);
        p.add(Box.createVerticalStrut(8));
        loginBtn.addActionListener(e -> doLogin());
        p.add(loginBtn);

        p.add(Box.createVerticalGlue());
        p.add(footer("Don\u2019t have an account?", "Sign up", () -> show("signup")));
        return p;
    }

    private JPanel buildSignup() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel title = label("Create an account", Font.PLAIN, 22, Theme.TEXT);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(full(title));
        p.add(Box.createVerticalStrut(26));

        p.add(label("Full name", Font.PLAIN, 14, Theme.TEXT));
        p.add(Box.createVerticalStrut(5));
        p.add(new RoundedBox(signName));
        p.add(Box.createVerticalStrut(12));

        p.add(label("Email Address", Font.PLAIN, 14, Theme.TEXT));
        p.add(Box.createVerticalStrut(5));
        p.add(new RoundedBox(signEmail));
        p.add(Box.createVerticalStrut(3));
        p.add(label("   *Farmer must end in @farmer.com\n" , Font.PLAIN, 12, Theme.MUTED));
        p.add(label("   *Buyer must end in @consumer.com" , Font.PLAIN, 12, Theme.MUTED));
        p.add(Box.createVerticalStrut(9));

        p.add(label("Password", Font.PLAIN, 14, Theme.TEXT));
        p.add(Box.createVerticalStrut(5));
        p.add(new PasswordBox(signPass));
        p.add(Box.createVerticalStrut(12));

        p.add(label("Confirm Password", Font.PLAIN, 14, Theme.TEXT));
        p.add(Box.createVerticalStrut(5));
        p.add(new PasswordBox(signConfirm));
        p.add(Box.createVerticalStrut(10));

        p.add(signMsg);
        p.add(Box.createVerticalStrut(6));
        signBtn.addActionListener(e -> doSignup());
        p.add(signBtn);

        p.add(Box.createVerticalGlue());
        p.add(footer("Already have an account?", "Log in", () -> show("login")));
        return p;
    }

    private JPanel buildForgot() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel title = label("Reset your password", Font.PLAIN, 22, Theme.TEXT);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(full(title));
        p.add(Box.createVerticalStrut(8));
        JLabel hint = label("Enter your email and choose a new password.", Font.PLAIN, 12, Theme.MUTED);
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(full(hint));
        p.add(Box.createVerticalStrut(24));

        p.add(label("Email Address", Font.PLAIN, 14, Theme.TEXT));
        p.add(Box.createVerticalStrut(6));
        p.add(new RoundedBox(forgotEmail));
        p.add(Box.createVerticalStrut(14));

        p.add(label("New Password", Font.PLAIN, 14, Theme.TEXT));
        p.add(Box.createVerticalStrut(6));
        p.add(new PasswordBox(forgotPass));
        p.add(Box.createVerticalStrut(14));

        p.add(label("Confirm New Password", Font.PLAIN, 14, Theme.TEXT));
        p.add(Box.createVerticalStrut(6));
        p.add(new PasswordBox(forgotConfirm));
        p.add(Box.createVerticalStrut(12));

        p.add(forgotMsg);
        p.add(Box.createVerticalStrut(8));
        forgotBtn.addActionListener(e -> doForgot());
        p.add(forgotBtn);

        p.add(Box.createVerticalGlue());
        p.add(footer("Remember your password?", "Log in", () -> show("login")));
        return p;
    }

    private JPanel buildWelcome() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        p.add(Box.createVerticalGlue());
        welcomeTitle.setHorizontalAlignment(SwingConstants.CENTER);
        welcomeRole.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(full(welcomeTitle));
        p.add(Box.createVerticalStrut(12));
        p.add(full(welcomeRole));
        p.add(Box.createVerticalStrut(36));
        RoundButton out = new RoundButton("Log out");
        out.addActionListener(e -> {
            loginPass.setText("");
            show("login");
        });
        p.add(out);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private void doLogin() {
        String email = loginEmail.getText().trim();
        String pass = new String(loginPass.getPassword());

        if (email.isEmpty() || pass.isEmpty()) {
            error(loginMsg, "Please enter your email and password.");
            return;
        }
        if (UserStore.roleOf(email) == null) {
            error(loginMsg, "Use your @farmer.com or @consumer.com email.");
            return;
        }
        String[] user = store.login(email, pass);
        if (user == null) {
            error(loginMsg, "Wrong email or password.");
            return;
        }
        loginEmail.setText("");
        loginPass.setText("");
        // keep the same window size / full screen state for the logo screen and the next page
        Rectangle bounds = getBounds();
        int state = getExtendedState();
        dispose();
        // The page is built behind the logo animation, so there is no empty gap afterwards.
        LogoSplash.play(bounds, state,
                () -> user[1].equals("Farmer")
                        ? new FarmerPage(user[0], user[2])
                        : new ConsumerPage(user[0], user[2]),
                page -> {
                    if (page instanceof FarmerPage) ((FarmerPage) page).offerTour();
                    else ((ConsumerPage) page).offerTour();
                });
    }

    private void doSignup() {
        String name = signName.getText().trim();
        String email = signEmail.getText().trim();
        String pass = new String(signPass.getPassword());
        String confirm = new String(signConfirm.getPassword());

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            error(signMsg, "Please fill in all the fields.");
            return;
        }
        String role = UserStore.roleOf(email);
        if (role == null) {
            error(signMsg, "Email must end with @farmer.com or @consumer.com.");
            return;
        }
        if (pass.length() < 6) {
            error(signMsg, "Password must be at least 6 characters.");
            return;
        }
        if (!pass.equals(confirm)) {
            error(signMsg, "Passwords do not match.");
            return;
        }
        if (store.exists(email)) {
            error(signMsg, "That email is already registered.");
            return;
        }
        store.add(name, email, pass);
        FarmLinkNoticeDialog.show(this, "ACCOUNT CREATED", 
                "Your " + role.toLowerCase() + " account has been created successfully.",
                "You can now log in using your registered email address.");
        loginEmail.setText(email);
        signName.setText("");
        signEmail.setText("");
        signPass.setText("");
        signConfirm.setText("");
        show("login");
    }

    private void doForgot() {
        String email = forgotEmail.getText().trim();
        String pass = new String(forgotPass.getPassword());
        String confirm = new String(forgotConfirm.getPassword());

        if (email.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            error(forgotMsg, "Please fill in all the fields.");
            return;
        }
        if (UserStore.roleOf(email) == null) {
            error(forgotMsg, "Use your @farmer.com or @consumer.com email.");
            return;
        }
        if (!store.exists(email)) {
            error(forgotMsg, "No account found with that email.");
            return;
        }
        if (pass.length() < 6) {
            error(forgotMsg, "Password must be at least 6 characters.");
            return;
        }
        if (!pass.equals(confirm)) {
            error(forgotMsg, "Passwords do not match.");
            return;
        }
        if (!store.resetPassword(email, pass)) {
            error(forgotMsg, "Could not reset the password. Please try again.");
            return;
        }
        FarmLinkNoticeDialog.show(this, "PASSWORD RESET",
                "Your password has been changed successfully.",
                "You can now log in using your new password.");
        loginEmail.setText(email);
        loginPass.setText("");
        forgotEmail.setText("");
        forgotPass.setText("");
        forgotConfirm.setText("");
        show("login");
    }

    private static void error(JLabel l, String msg) {
        l.setForeground(Theme.ERROR);
        l.setText(msg);
    }
}
