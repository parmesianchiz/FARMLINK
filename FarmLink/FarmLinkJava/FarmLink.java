import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.swing.*;

import javax.swing.SwingUtilities;

/** Starts the FarmLink app. The login window is in LoginPage.java. */
public class FarmLink {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginPage().setVisible(true));
    }
}
