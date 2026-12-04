package ui;

import manager.ImageManager;
import manager.SoundManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseAdapter;



public class CreditsPanel extends JPanel {
    private Image backgroundImage;

    public CreditsPanel(Runnable onBack) {

        this.backgroundImage = ImageManager.getImage("assets/images/background.jpg");
        setLayout(new GridBagLayout());
        setBackground(Color.BLACK);

        // Centered Dark Card matching HowToPlayPanel, PausePanel, & WinPanel
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(18, 22, 28, 235));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(218, 165, 32), 2),
            BorderFactory.createEmptyBorder(40, 70, 40, 70)
        ));

        JLabel titleLabel = new JLabel("CREDITS");
        titleLabel.setFont(new Font("Monospaced", Font.BOLD, 34));
        titleLabel.setForeground(new Color(0, 210, 210));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel roleLabel = new JLabel("DESIGNED & DEVELOPED BY");
        roleLabel.setFont(new Font("Monospaced", Font.BOLD, 15));
        roleLabel.setForeground(Color.LIGHT_GRAY);
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel authorLabel = new JLabel("Sydric Wyn E. Macaso");
        authorLabel.setFont(new Font("Monospaced", Font.BOLD, 24));
        authorLabel.setForeground(new Color(218, 165, 32));
        authorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel courseLabel = new JLabel("CMSC 122 — Data Structures and Algorithms");
        courseLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        courseLabel.setForeground(new Color(230, 235, 240));
        courseLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel techLabel = new JLabel("Built with Java & Java Swing");
        techLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        techLabel.setForeground(new Color(230, 235, 240));
        techLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                
        JLabel audioLabel = new JLabel("Audio & SFX: Pixabay.com");
        audioLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        audioLabel.setForeground(new Color(200, 210, 220));
        audioLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnMainMenu = new JButton("MAIN MENU");
        btnMainMenu.setPreferredSize(new Dimension(220, 46));
        btnMainMenu.setMaximumSize(new Dimension(220, 46));
        btnMainMenu.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnMainMenu.setForeground(Color.WHITE);
        btnMainMenu.setBackground(new Color(45, 55, 72));
        btnMainMenu.setFocusPainted(false);
        btnMainMenu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMainMenu.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnMainMenu.addActionListener(e -> {
            if (onBack != null) onBack.run();
        });
                    btnMainMenu.addActionListener(e -> {
                if (onBack != null) onBack.run();
     
           });
                   btnMainMenu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btnMainMenu.isEnabled()) {
                    SoundManager.playSFX("click.wav");
                }
            }
        });
        
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(28));
        card.add(roleLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(authorLabel);
        card.add(Box.createVerticalStrut(22));
        card.add(courseLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(techLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(audioLabel);     
        card.add(Box.createVerticalStrut(34));
        card.add(btnMainMenu);

        add(card);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
