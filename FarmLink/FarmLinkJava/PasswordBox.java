import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.swing.*;

class PasswordBox extends RoundedBox {
    PasswordBox(JPasswordField field) {
        super(field);
        field.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 8));

        JButton eye = new JButton("\uD83D\uDC41");
        eye.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 16));
        eye.setFocusPainted(false);
        eye.setBorderPainted(false);
        eye.setContentAreaFilled(false);
        eye.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        eye.setMargin(new Insets(0, 4, 0, 10));

        char hidden = field.getEchoChar();
        eye.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                field.setEchoChar((char) 0);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                field.setEchoChar(hidden);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                field.setEchoChar(hidden);
            }
        });
        add(eye, BorderLayout.EAST);
    }
}
