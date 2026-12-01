package main;

import javax.swing.*;

import ui.MainPanel;

import java.awt.*;

    public class SuguruGame extends JFrame {

        public SuguruGame() {
            setTitle("SUGURU - Mainframe");
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setSize(1280, 760);
            setMinimumSize(new Dimension(980, 640));
            setLocationRelativeTo(null);
            getContentPane().setBackground(Color.BLACK);

            add(new MainPanel());
        }
        public static void main(String[] args) {
            SwingUtilities.invokeLater(() -> new SuguruGame().setVisible(true));
        }
    }