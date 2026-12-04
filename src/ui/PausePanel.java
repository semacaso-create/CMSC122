package ui;

import javax.swing.*;
import manager.SoundManager;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PausePanel extends JPanel{
    private final JLabel levelLabel;

    public PausePanel(Runnable onResume, Runnable onMainMenu){
        setOpaque(false);
        setLayout(new GridBagLayout());
        
        addMouseListener(new MouseAdapter() {});

        //small pause panel
        JPanel pausePanel = new JPanel();
        pausePanel.setLayout(new BoxLayout(pausePanel, BoxLayout.Y_AXIS));
        pausePanel.setBackground(new Color(20, 24, 28));
        pausePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(218, 165, 32), 2),
            BorderFactory.createEmptyBorder(30, 55, 30, 55)
        ));

        JLabel Title = new JLabel("PAUSED");
        Title.setFont(new Font("Monospaced", Font.BOLD, 34));
        Title.setForeground(Color.WHITE);
        Title.setAlignmentX(Component.CENTER_ALIGNMENT);

        levelLabel = new JLabel("LEVEL 1");
        levelLabel.setFont(new Font("Monospaced", Font.BOLD, 20));
        levelLabel.setForeground(new Color(218, 165, 82));
        levelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton resumeButton = createButton("RESUME", new Color(40, 140, 80));
        JButton mainMenuButton = createButton("Main Menu", new Color(160, 50, 50));

        resumeButton.addActionListener(e -> {if (onResume != null) onResume.run();});
        mainMenuButton.addActionListener(e -> {if (onMainMenu != null) onMainMenu.run();});

        pausePanel.add(Title);
        pausePanel.add(Box.createVerticalStrut(8));
        pausePanel.add(levelLabel);
        pausePanel.add(Box.createVerticalStrut(28));
        pausePanel.add(resumeButton);
        pausePanel.add(Box.createVerticalStrut(14));
        pausePanel.add(mainMenuButton);

        add(pausePanel);
    }
    
    public void setLevel(int level){
        levelLabel.setText("Level " + level);
    }

    private JButton createButton(String text, Color bg){
        JButton button = new JButton(text);
        button.setFont(new Font("Sanserif", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(bg);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(210, 46));
        button.setPreferredSize(new Dimension(210, 46));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
                button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    SoundManager.playSFX("click.wav");
                }
            }
        });

        return button;
    }

    @Override 
    protected void paintComponent(Graphics g){
        g.setColor(new Color(0, 0, 0, 175));
        g.fillRect(0, 0, getWidth(), getHeight());
        super.paintComponent(g);
    }
}
