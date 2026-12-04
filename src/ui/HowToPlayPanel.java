package ui;

import javax.swing.*;
import java.awt.*;

import manager.ImageManager;
import manager.SoundManager;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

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
        
        JPanel textPanel = new JPanel(new BorderLayout(0, 20));
        textPanel.setBackground(new Color(18, 22, 28, 235));
        textPanel.setPreferredSize(new Dimension(760, 580));
        textPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY, 2),
            BorderFactory.createEmptyBorder(30, 45, 30, 45)

        ));

        JPanel contentBox = new JPanel();
        contentBox.setLayout(new BoxLayout(contentBox, BoxLayout.Y_AXIS));
        contentBox.setOpaque(false);

        contentBox.add(createSectionHeader("OBJECTIVE"));
        contentBox.add(createBodyText(
            "Fill every empty cell on the board with the correct number to solve the puzzle " +
            "and advance through progressively larger grids."
        ));
        contentBox.add(Box.createVerticalStrut(16));

        contentBox.add(createSectionHeader("THE TWO RULES OF SUGURU"));
        contentBox.add(createBodyText(
            "1. CLUSTER RULE: Each outlined cluster of N cells must contain the numbers " +
            "1 through N with no duplicate numbers inside the same cluster.\n\n" +
            "2. ADJACENCY RULE: No two identical numbers may touch each other horizontally, " +
            "vertically, or diagonally even if they belong to different clusters."
        ));
        contentBox.add(Box.createVerticalStrut(16));

        contentBox.add(createSectionHeader("CONTROLS & BUTTONS"));
        contentBox.add(createBodyText(
            "• Click any empty cell  and press number keys 1–5 to place a digit.\n" +
            "• Press Backspace / Delete or click CLEAR to erase a player entered cell.\n" +
            "• Use HINT for one valid clue, AUTO SOLVE to solve from your current board, " +
            "and SUBMIT to verify your completed grid."
        ));

        textPanel.add(contentBox, BorderLayout.CENTER);

        // 3. Bottom Main Menu Button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setOpaque(false);

        JButton btnMainMenu = new JButton("MAIN MENU");
            btnMainMenu.setPreferredSize(new Dimension(220, 46));
            btnMainMenu.setFont(new Font("SansSerif", Font.BOLD, 16));
            btnMainMenu.setForeground(Color.WHITE);
            btnMainMenu.setBackground(new Color(45, 55, 72));
            btnMainMenu.setFocusPainted(false);
            btnMainMenu.setCursor(new Cursor(Cursor.HAND_CURSOR));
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

            bottomPanel.add(btnMainMenu);
            textPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(textPanel);
        
    }

    private JLabel createSectionHeader(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Monospaced", Font.BOLD, 18));
        label.setForeground(new Color(218, 165, 32)); // Gold accent
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextArea createBodyText(String text) {
        JTextArea area = new JTextArea(text);
        area.setFont(new Font("SansSerif", Font.PLAIN, 15));
        area.setForeground(new Color(235, 240, 245));
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        area.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        return area;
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
