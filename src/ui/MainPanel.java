package ui;

import javax.swing.*;

import manager.SoundManager;

import java.awt.*;

public class MainPanel extends JPanel{
    private final CardLayout cardLayout = new CardLayout();

    public  MainPanel(){
        setLayout(cardLayout);
        setBackground(Color.BLACK);

        GamePanel gamePanel = new GamePanel(() -> {
            SoundManager.stopBGM();
            showScreen("MENU");
        });
        HowToPlayPanel howToPlayPanel = new HowToPlayPanel(() -> showScreen("MENU"));
        CreditsPanel creditsPanel = new CreditsPanel(() ->  showScreen("MENU"));
     
        MainMenuPanel menuPanel = new MainMenuPanel(
            () -> {
                SoundManager.playBGM("bgm.wav");
                showScreen("GAME");
            },
            () -> showScreen("HOW_TO_PLAY"),
            () -> showScreen("CREDITS"),
            () -> {
            SoundManager.stopBGM();
            gamePanel.resetProgress();
            System.exit(0);
            }
        );

        add(menuPanel, "MENU");
        add(gamePanel, "GAME");
        add(howToPlayPanel, "HOW_TO_PLAY");
        add(creditsPanel, "CREDITS");
        showScreen("MENU");
    }

    public void showScreen(String ScreenName){
        cardLayout.show(this, ScreenName);
    }
}
