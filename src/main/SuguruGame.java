package main;

import manager.ImageManager;
import ui.MainPanel;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class SuguruGame extends JFrame {
    public SuguruGame() {
        setTitle("Suguru - CMSC 122");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);

        BufferedImage icon = ImageManager.getImage("assets/images/gameIcon.jpg");
        if (icon != null) {
            setIconImage(icon);
            if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
                Taskbar.getTaskbar().setIconImage(icon);
            }
        }

        setSize(1280, 760);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.BLACK);

        add(new MainPanel());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SuguruGame().setVisible(true));
    }
}
