package ui;

import javax.swing.*;

import java.awt.*;

import manager.ImageManager;
import manager.SoundManager;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainMenuPanel extends JPanel{
    private Image backgroundImage;

    public MainMenuPanel(){
        this(() -> System.out.println("Play Clicked"),
            () -> System.out.println("How to Play Clicked"),
            () -> System.out.println("Credits Clicked"),
            () -> System.exit(0));
    }

    public MainMenuPanel(Runnable onPlay, Runnable onHowToPlay, Runnable onCredits, Runnable onExit){
        this.backgroundImage = ImageManager.getImage("assets/images/menu.jpg");
        setLayout(new GridBagLayout());
        setBackground(Color.BLACK);
        
        JPanel Buttons = new JPanel();
        Buttons.setLayout(new GridLayout(4, 1, 0, 15));
        Buttons.setOpaque(false);

        JButton playButton = createMenuButton("Play", new Color(46, 139, 87));
        JButton howToPlayButton = createMenuButton("How To Play", new Color(0, 140, 145));
        JButton creditsButton = createMenuButton("Credits", new Color(195, 145, 25));
        JButton exitButton = createMenuButton("Exit", new Color(160, 50, 50));

        playButton.addActionListener(e -> {if (onPlay != null) onPlay.run();});
        howToPlayButton.addActionListener(e -> {if (onHowToPlay != null) onHowToPlay.run();});
        creditsButton.addActionListener(e -> {if (onCredits != null) onCredits.run();});
        exitButton.addActionListener(e -> {if (onExit != null) onExit.run(); });

        Buttons.add(playButton);
        Buttons.add(howToPlayButton);
        Buttons.add(creditsButton);
        Buttons.add(exitButton);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(120, 0, 0, 0);
        add(Buttons, gbc);
    }

    private JButton createMenuButton(String Text, Color bg){
        JButton button = new JButton(Text);
        button.setPreferredSize(new Dimension(220, 50));
        button.setFont(new Font("SansSerif", Font.BOLD, 18));
        button.setBackground(bg);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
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

