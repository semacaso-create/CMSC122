package ui;

import javax.swing.*;
import java.awt.*;

public class MainPanel extends JPanel{
    private final CardLayout cardLayout = new CardLayout();
    //private final JPanel mainContainer;

    public  MainPanel(){
        setLayout(cardLayout);
        setBackground(Color.BLACK);

        GamePanel gamePanel = new GamePanel(() -> showScreen("MENU"));
        HowToPlayPanel howToPlayPanel = new HowToPlayPanel(() -> showScreen("MENU"));
        CreditsPanel creditsPanel = new CreditsPanel(() ->  showScreen("MENU"));
     
        MainMenuPanel menuPanel = new MainMenuPanel(
            () -> showScreen("PLAY"),
            () -> showScreen("HOW_TO_PLAY"),
            () -> showScreen("CREDITS"),
            () -> {
                gamePanel.resetProgress();
                System.exit(0);
            }
        );

        add(menuPanel, "MENU");
        add(gamePanel, "PLAY");
        add(howToPlayPanel, "HOW_TO_PLAY");
        add(creditsPanel, "CREDITS");
        showScreen("MENU");
    }

    public void showScreen(String ScreenName){
        cardLayout.show(this, ScreenName);
    }
}
