package ui;

import javax.swing.*;
import java.awt.*;

import java.awt.image.BufferedImage;
import manager.ImageManager;

public class GamePanel extends JPanel{
    private final BufferedImage backgroundImage;
    private final JLabel levelLabel;
    private final JPanel boardContainer;
    private  PausePanel pauseOverlay;
    private int currentLevel = 1;


    public GamePanel(Runnable onBackToMenu){
        this.backgroundImage = ImageManager.getImage("assets/images/background.jpg");

        setLayout(new OverlayLayout(this));
        setBackground(Color.BLACK);


        pauseOverlay = new PausePanel(
            () -> pauseOverlay.setVisible(false),
            () -> { pauseOverlay.setVisible(false);
                if(onBackToMenu != null) onBackToMenu.run();
            }
        );
        pauseOverlay.setVisible(false);
        pauseOverlay.setAlignmentX(0.5f);
        pauseOverlay.setAlignmentY(0.5f);
        add(pauseOverlay);


        JPanel gameContent = new JPanel(new GridBagLayout());
        gameContent.setOpaque(false);
        gameContent.setAlignmentX(0.5f);
        gameContent.setAlignmentY(0.5f);

        boardContainer = new JPanel(new BorderLayout());
        boardContainer.setPreferredSize(new Dimension(520, 520));
        boardContainer.setBackground(Color.WHITE);
        boardContainer.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 3));

        JLabel placeHolder = new JLabel("SUGURU HEEEERRREEE", SwingConstants.CENTER);
        placeHolder.setFont(new Font("Monospaced", Font.BOLD, 22));
        placeHolder.setForeground(Color.GRAY);
        boardContainer.add(placeHolder, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);

        JPanel levelBox = new JPanel(new BorderLayout());
        levelBox.setBackground(new Color(30, 50, 220));
        levelBox.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        levelBox.setMaximumSize(new Dimension(220, 65));
        levelBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        levelLabel = new JLabel ("<html>LEVEL<br>INDICATOR + " + currentLevel + "</html>");
        levelLabel.setFont(new Font("Monospaced", Font.BOLD, 18));
        levelLabel.setForeground(Color.BLACK);
        levelBox.add(levelLabel, BorderLayout.CENTER);

        JButton pauseButton = createSideButton("PAUSE", new Color(218, 165, 32));
        JButton hintButton = createSideButton("HINT", new Color(218, 165, 32));
        JButton autoSolveButton = createSideButton("AUTO SOLVE", new Color(46, 139, 87));
        JButton clearButton = createSideButton("CLEAR", new Color(180, 90, 40));
        JButton submitButton = createSideButton("SUBMIT", new Color(40, 120, 180));

        pauseButton.addActionListener(e -> {
            pauseOverlay.setLevel(currentLevel);
            pauseOverlay.setVisible(true);
        });
        /*hintButton.addActionListener(e -> {if(onHint != null) onHint.run();});
        autoSolveButton.addActionListener(e -> {if(onAutoSolve !=null) onAutoSolve.run();});
        clearButton.addActionListener(e -> {if(onHint != null) onHint.run();});
        submitButton.addActionListener(e -> {if(onSubmit != null) onSubmit.run();});*/

        rightPanel.add(levelBox);
        rightPanel.add(Box.createVerticalStrut(24));
        rightPanel.add(pauseButton);
        rightPanel.add(Box.createVerticalStrut(15));
        rightPanel.add(hintButton);
        rightPanel.add(Box.createVerticalStrut(15));
        rightPanel.add(autoSolveButton);
        rightPanel.add(Box.createVerticalStrut(15));
        rightPanel.add(clearButton);
        rightPanel.add(Box.createVerticalStrut(15));
        rightPanel.add(submitButton);
        rightPanel.add(Box.createVerticalStrut(15));


        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 40, 20, 50);
        gameContent.add(boardContainer, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(20, 10, 20, 40);
        gameContent.add(rightPanel, gbc);

        add(gameContent);
    }

    private JButton createSideButton(String text, Color bg){
        JButton button = new JButton(text);
        button.setFont(new Font("SanSerif", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBackground(bg);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(200, 48));
        button.setPreferredSize(new Dimension(200, 48));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        return button;
    }

    public void setLevel(int level){
        this.currentLevel = level;
        levelLabel.setText("<html>LEVEL<br>INDICATOR" + currentLevel + "</html>");
    }

    @Override 
    protected void paintComponent(Graphics g){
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
