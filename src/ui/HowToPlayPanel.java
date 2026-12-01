package ui;

import javax.swing.*;
import java.awt.*;

import manager.ImageManager;


public class HowToPlayPanel extends JPanel{
    private Image backgroundImage;

    public HowToPlayPanel(Runnable onBack){
        this.backgroundImage = ImageManager.getImage("assets/images/background.jpg");

        setLayout(new BorderLayout(20, 20));
        setBackground(Color.BLACK);
        setBorder(BorderFactory.createEmptyBorder(40, 80, 40, 80));

        JLabel titleLabel = new JLabel("HOW TO PLAY - SUGURU", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Monospaced", Font.BOLD, 36));
        titleLabel.setForeground(Color.PINK);
        add(titleLabel, BorderLayout.NORTH);



        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setOpaque(false);

        JButton backButton = new JButton("Main Menu");
        backButton.setPreferredSize(new Dimension(220, 40));
        backButton.setFont(new Font("Monospaced", Font.BOLD, 18));
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> {if (onBack != null) onBack.run(); });

        bottomPanel.add(backButton);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    @Override 
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        if(backgroundImage != null){
            Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );
        g2.setRenderingHint(
            RenderingHints.KEY_RENDERING,
            RenderingHints.VALUE_RENDER_QUALITY
        );
        g2.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
