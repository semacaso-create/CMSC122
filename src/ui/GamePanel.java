package ui;

import javax.swing.*;

import manager.ImageManager;

import java.awt.*;
import java.awt.image.BufferedImage;

public class GamePanel extends JPanel{
    private final BufferedImage backgroundImage;
    private final JLabel levelLabel;
    private final JPanel boardContainer;
    private int currentLevel = 1;

    public GamePanel(){
        this(() -> {}, 
        () -> {},
        () -> {},
        () -> {},
        () -> {});
    }

    public GamePanel(
        Runnable onPause,
        Runnable onHint,
        Runnable onAutoSolve,
        Runnable onClear,
        Runnable onSubmit
    ){
        this.backgroundImage = ImageManager.getImage("assets/images/background.jpg");

        setLayout(new GridBagLayout());
        setBackground(Color.BLACK);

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

        JButton pauseButton = createSideButton("PAUSE");
        JButton hintButton = createSideButton("HINT");
        JButton autoSolveButton = createSideButton("AUTO SOLVE");
        JButton clearButton = createSideButton("CLEAR");
        JButton submitButton = createSideButton("SUBMIT");

        pauseButton.addActionListener(e -> {if(onPause != null) onPause.run();});
        hintButton.addActionListener(e -> {if(onHint != null) onHint.run();});
        autoSolveButton.addActionListener(e -> {if(onAutoSolve !=null) onAutoSolve.run();});
        clearButton.addActionListener(e -> {if(onHint != null) onHint.run();});
        submitButton.addActionListener(e -> {if(onSubmit != null) onSubmit.run();});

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
        add(boardContainer, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(20, 10, 20, 40);
        add(rightPanel, gbc);
    }

    private JButton createSideButton(String text){
        JButton button = new JButton(text);
        button.setFont(new Font("SanSerif", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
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
