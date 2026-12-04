package ui;

import javax.swing.*;


import java.awt.*;

import java.awt.image.BufferedImage;
import java.util.prefs.Preferences;

import manager.SoundManager;
import manager.ImageManager;
import manager.SuguruGenerator;
import java.awt.event.MouseEvent;
import java.awt.event.MouseAdapter;



public class GamePanel extends JPanel{
    private final BufferedImage backgroundImage;
    private final JLabel levelLabel;
    private final JPanel boardContainer;
    private final JLabel statusLabel;
    private final SuguruBoardPanel boardPanel;
    private  PausePanel pauseOverlay;
    private WinPanel winOverlay;

    private final Preferences prefs = Preferences.userNodeForPackage(GamePanel.class);
    private int currentLevel = prefs.getInt("savedLevel", 1);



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

        statusLabel = new JLabel("Select a cell and press keys 1-5", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        statusLabel.setForeground(Color.LIGHT_GRAY);
        statusLabel.setOpaque(true);
        statusLabel.setBackground(new Color(15, 20, 28, 220));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        boardPanel = new SuguruBoardPanel(
        SuguruGenerator.generateForLevel(currentLevel),
            result -> {
                    statusLabel.setText(result.message);
                if (result.allowed) {
                    statusLabel.setForeground(new Color(80, 255, 120));
                } else {
                    SoundManager.playSFX("error.wav");
                    statusLabel.setForeground(new Color(255, 85, 85));  
                }
            }
        );

        winOverlay = new WinPanel(
            () -> {
                winOverlay.setVisible(false);
                boardPanel.setPuzzle(SuguruGenerator.generateForLevel(currentLevel));
                statusLabel.setForeground(Color.LIGHT_GRAY);
                statusLabel.setText("Level " + currentLevel);
            },
             () -> {
                winOverlay.setVisible(false);
                boardPanel.setPuzzle(SuguruGenerator.generateForLevel(currentLevel));
                statusLabel.setForeground(Color.LIGHT_GRAY);
                statusLabel.setText("Level " + currentLevel + " — Select a cell and press keys 1-5");
                if (onBackToMenu != null) onBackToMenu.run();
            }
        );

        winOverlay.setVisible(false);
        winOverlay.setAlignmentX(0.5f);
        winOverlay.setAlignmentY(0.5f);
        add(winOverlay);


        JPanel gameContent = new JPanel(new GridBagLayout());
        gameContent.setOpaque(false);
        gameContent.setAlignmentX(0.5f);
        gameContent.setAlignmentY(0.5f);

        boardContainer = new JPanel(new BorderLayout());
        boardContainer.setPreferredSize(new Dimension(520, 520));
        boardContainer.setBackground(Color.WHITE);
        boardContainer.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 3));

        
        boardContainer.add(boardPanel, BorderLayout.CENTER);

        JPanel messageBoardArea = new JPanel(new BorderLayout(0, 10));
        messageBoardArea.setOpaque(false);
        messageBoardArea.add(boardContainer, BorderLayout.CENTER);
        messageBoardArea.add(statusLabel, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);

        JPanel levelBox = new JPanel(new BorderLayout());
        levelBox.setBackground(new Color(30, 50, 220));
        levelBox.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        levelBox.setMaximumSize(new Dimension(220, 65));
        levelBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        levelLabel = new JLabel ("<html>LEVEL " + currentLevel + "</html>");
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
        hintButton.addActionListener(e -> boardPanel.useHint());
        autoSolveButton.addActionListener(e -> boardPanel.solveFromCurrentState());
        clearButton.addActionListener(e -> boardPanel.clearSelectedCell());
        submitButton.addActionListener(e -> {
            if (boardPanel.submitBoard()){
                SoundManager.playSFX("submitCorrect.wav");

                int clearedLevel = currentLevel;
                    if (clearedLevel >= 9) {
                        SoundManager.playSFX("complete.wav");
                        winOverlay.setFinalWin(true);
                        winOverlay.setVisible(true);
                        resetProgress(); 
                    } else {
                        setLevel(currentLevel + 1);
                        winOverlay.setFinalWin(false);
                        winOverlay.setLevel(clearedLevel);
                        winOverlay.setVisible(true);
                    }
            }
        });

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
        gameContent.add(messageBoardArea, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(20, 10, 20, 40);
        gameContent.add(rightPanel, gbc);

        add(gameContent);
    }

    public void resetProgress() {
        setLevel(1);
        boardPanel.setPuzzle(SuguruGenerator.generateForLevel(1));
        statusLabel.setForeground(Color.LIGHT_GRAY);
        statusLabel.setText("Level 1 — Select a cell and press keys 1-5");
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

    public void setLevel(int level){
        this.currentLevel = level;
        prefs.putInt("savedLevel", level);
        levelLabel.setText("<html>LEVEL " + currentLevel + "</html>");
        pauseOverlay.setLevel(level);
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
