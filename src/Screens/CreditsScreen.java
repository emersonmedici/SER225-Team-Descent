package Screens;

import Engine.*;
import Game.GameState;
import Game.ScreenCoordinator;
import Level.Map;
import Maps.CreditsMap;
import Maps.TitleScreenMap;
import SpriteFont.SpriteFont;

import java.awt.*;

// This class is for the credits screen
public class CreditsScreen extends Screen {
    protected ScreenCoordinator screenCoordinator;
    protected Map background;
    protected KeyLocker keyLocker = new KeyLocker();
    protected SpriteFont creditsLabel;
    protected SpriteFont createdByLabel;
    protected SpriteFont returnInstructionsLabel;

    public CreditsScreen(ScreenCoordinator screenCoordinator) {
        this.screenCoordinator = screenCoordinator;
    }

    @Override
    public void initialize() {
        // setup graphics on screen (background map, spritefont text)
        background = new CreditsMap();
        background.setAdjustCamera(false);
        background.getCamera().setLocation(190, 1390);  
        creditsLabel = new SpriteFont("DESCENSION", 15, 7, "Arial", 60, new Color(175, 0, 0));
        createdByLabel = new SpriteFont("CREATED BY:\nAlex Thimineur\nRich Zheng\nSantiago Mora-Parmalee\nJesika Dragoj\nPatrick Wood\nEmerson Medici", 15, 90, "Arial", 20, new Color(150, 0, 0));
        returnInstructionsLabel = new SpriteFont("PRESS SPACE TO RETURN TO THE MENU", 380, 532, "Arial", 20, new Color(255, 255, 255));
        keyLocker.lockKey(Key.SPACE);
    }

    public void update() {
        background.update(null);

        if (Keyboard.isKeyUp(Key.SPACE)) {
            keyLocker.unlockKey(Key.SPACE);
        }

        // if space is pressed, go back to main menu
        if (!keyLocker.isKeyLocked(Key.SPACE) && Keyboard.isKeyDown(Key.SPACE)) {
            screenCoordinator.setGameState(GameState.MENU);
        }
    }

    public void draw(GraphicsHandler graphicsHandler) {
        background.drawBackdrop(graphicsHandler);
        //background.draw(graphicsHandler);
        creditsLabel.draw(graphicsHandler);
        createdByLabel.drawWithParsedNewLines(graphicsHandler, 6);
        returnInstructionsLabel.draw(graphicsHandler);
    }
}
