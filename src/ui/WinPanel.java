package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;

public class WinPanel extends JPanel{
    private final JLabel levelLabel;

    public WinPanel(Runnable onNextLevel, Runnable onMainMenu){
        setOpaque(false);
        setLayout(new GridBagLayout());

        addMouseListener(new MouseAdapter(){});
        
        JPanel winPanel = new JPanel();
        winPanel.setLayout(new BoxLayout(winPanel, BoxLayout.Y_AXIS));
        winPanel.setBackground(new Color(20, 28, 24));
        winPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY, 2),
            BorderFactory.createEmptyBorder(30, 55, 30, 55)
        ));

        JLabel titleLabel = new JLabel("LEVEL COMPLETE!!!");
        titleLabel.setFont(new Font("Monospaced", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        levelLabel = new JLabel("LEVEL 1 CLEARED");
        levelLabel.setFont(new Font("Monospaced", Font.BOLD, 20));
        levelLabel.setForeground(Color.WHITE);
        levelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton nextLevelButton = createButton("NEXT LEVEL", new Color(40, 140, 80));
        JButton mainMenuButton = createButton("MAIN MENU", new Color(160, 50, 50));

        nextLevelButton.addActionListener(e -> {if ( onNextLevel != null) onNextLevel.run();});
        mainMenuButton.addActionListener(e -> {if(onMainMenu != null) onMainMenu.run();});

        winPanel.add(titleLabel);
        winPanel.add(Box.createVerticalStrut(8));
        winPanel.add(levelLabel);
        winPanel.add(Box.createVerticalStrut(28));
        winPanel.add(nextLevelButton);
        winPanel.add(Box.createVerticalStrut(14));
        winPanel.add(mainMenuButton);

        add(winPanel);
    }

    public void setLevel(int level){
        levelLabel.setText("LEVEL " + level + " CLEARED");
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

        return button;
    }
}
