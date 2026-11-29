package Screens;

import Engine.*;
import Level.Map;
import Maps.TitleScreenMap;
import SpriteFont.SpriteFont;

import java.awt.*;

// Shown after the death jumpscare: the main menu's background, but with the danger entity standing
// where the player usually is. Up/down picks RESTART or QUIT, space chooses.
public class DeathScreen extends Screen {
    private static final int RESTART = 0;
    private static final int QUIT = 1;

    // fades in from black, since the jumpscare ends on a black screen
    private static final int FADE_IN_FRAMES = 40;

    // same colours as the main menu
    private static final Color HOVERED_COLOR = new Color(175, 0, 0);
    private static final Color NOT_HOVERED_COLOR = new Color(110, 0, 0);

    protected PlayLevelScreen playLevelScreen;
    protected SpriteFont title;
    protected SpriteFont restart;
    protected SpriteFont quit;
    protected Map background;
    protected int currentMenuItemHovered = RESTART;
    protected int keyPressTimer;
    protected int pointerLocationX, pointerLocationY;
    protected int fadeInFramesLeft;
    protected KeyLocker keyLocker = new KeyLocker();

    public DeathScreen(PlayLevelScreen playLevelScreen) {
        this.playLevelScreen = playLevelScreen;
        // built once, so showing it after a death doesn't stall while the map loads
        background = new TitleScreenMap(true);
        background.setAdjustCamera(false);
    }

    // called each time the player dies, right before this screen is shown
    @Override
    public void initialize() {
        // same font, sizes, outline and spots as the main menu (MenuScreen)
        title = new SpriteFont("YOU DIED", 80, 60, "Arial", 50, new Color(150, 0, 0));
        title.setOutlineColor(Color.black);
        title.setOutlineThickness(3);
        restart = new SpriteFont("RESTART", 170, 123, "Arial", 30, HOVERED_COLOR);
        restart.setOutlineColor(Color.black);
        restart.setOutlineThickness(3);
        quit = new SpriteFont("QUIT", 170, 173, "Arial", 30, NOT_HOVERED_COLOR);
        quit.setOutlineColor(Color.black);
        quit.setOutlineThickness(3);

        currentMenuItemHovered = RESTART;
        keyPressTimer = 0;
        fadeInFramesLeft = FADE_IN_FRAMES;
        // space has to be let go and pressed again, so a held key can't pick something by accident
        keyLocker.lockKey(Key.SPACE);
    }

    @Override
    public void update() {
        // play the background's tile animations, like the main menu does
        background.update(null);

        if (fadeInFramesLeft > 0) {
            fadeInFramesLeft--;
        }

        // up/down moves between the two choices (wrapping around)
        if (Keyboard.isKeyDown(Key.DOWN) && keyPressTimer == 0) {
            keyPressTimer = 14;
            currentMenuItemHovered = (currentMenuItemHovered + 1) % 2;
        } else if (Keyboard.isKeyDown(Key.UP) && keyPressTimer == 0) {
            keyPressTimer = 14;
            currentMenuItemHovered = (currentMenuItemHovered + 1) % 2;
        } else if (keyPressTimer > 0) {
            keyPressTimer--;
        }

        if (currentMenuItemHovered == RESTART) {
            restart.setColor(HOVERED_COLOR);
            quit.setColor(NOT_HOVERED_COLOR);
            pointerLocationX = 140;
            pointerLocationY = 130;
        } else {
            restart.setColor(NOT_HOVERED_COLOR);
            quit.setColor(HOVERED_COLOR);
            pointerLocationX = 140;
            pointerLocationY = 180;
        }

        if (Keyboard.isKeyUp(Key.SPACE)) {
            keyLocker.unlockKey(Key.SPACE);
        }
        // no choosing until the fade-in is done
        if (fadeInFramesLeft == 0 && !keyLocker.isKeyLocked(Key.SPACE) && Keyboard.isKeyDown(Key.SPACE)) {
            keyLocker.lockKey(Key.SPACE);
            if (currentMenuItemHovered == RESTART) {
                playLevelScreen.restartAfterDeath();
            } else {
                // closes the whole game
                System.exit(0);
            }
        }
    }

    @Override
    public void draw(GraphicsHandler graphicsHandler) {
        background.draw(graphicsHandler);
        title.draw(graphicsHandler);
        restart.draw(graphicsHandler);
        quit.draw(graphicsHandler);
        graphicsHandler.drawFilledRectangleWithBorder(pointerLocationX, pointerLocationY, 20, 20, new Color(100, 100, 100), Color.black, 2);

        if (fadeInFramesLeft > 0) {
            int alpha = Math.round(255f * fadeInFramesLeft / FADE_IN_FRAMES);
            graphicsHandler.drawFilledRectangle(0, 0, ScreenManager.getScreenWidth(), ScreenManager.getScreenHeight(), new Color(0, 0, 0, alpha));
        }
    }
}
