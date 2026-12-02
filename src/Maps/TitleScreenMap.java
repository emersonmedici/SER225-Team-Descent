package Maps;

import Engine.GraphicsHandler;
import Engine.ImageLoader;
import Engine.ScreenManager;
import GameObject.ImageEffect;
import GameObject.Sprite;
import Level.Map;
import Tilesets.CommonTileset;
import Tilesets.Level1Tileset;
import Tilesets.SimpleTileSheet;
import Utils.Colors;
import Utils.Point;

// Represents the map that is used as a background for the main menu and credits menu screen
public class TitleScreenMap extends Map {

    private Sprite cat;
    // only on the death screen
    private Sprite dangerEntity;
    private static final int DANGER_ENTITY_SCALE = 5;

    public TitleScreenMap() {
        this(false);
    }

    // isDeathScreen = true: the player's dead body lies where the player usually stands,
    // and a bigger danger entity stands in the bottom left corner (used by the death screen)
    public TitleScreenMap(boolean isDeathScreen) {
        super("title_screen_map.txt", new Level1Tileset());
        // Player.png frames are 32x32 now, with the character 4 pixels (x3 = 12) further in, so shift back by 12 more
        Point catLocation = getMapTile(8, 5).getLocation().subtractX(6 + 12).subtractY(7 + 12);

        if (isDeathScreen) {
            // The dead body: third row of Player.png (each frame is 32x32 with a 1 pixel gap, so row 2 starts at y 66).
            // Its bottom is at y 30 instead of the standing player's feet at y 27, so it moves up 3 pixels (x3)
            cat = new Sprite(ImageLoader.loadSubImage("Player.png", Colors.MAGENTA, 0, 2 * 33, 32, 32));
            cat.setScale(3);
            cat.setLocation(catLocation.x, catLocation.y + (27 - 30) * 3);

            // The danger entity's first frame (46x32), a bit bigger than in the game (x4 instead of x3).
            // Its body starts at x 14 and its feet are at y 31, so this puts it 20 pixels in from the bottom left corner
            dangerEntity = new Sprite(ImageLoader.loadSubImage("DangerEntity.png", Colors.MAGENTA, 0, 0, 46, 32));
            dangerEntity.setScale(DANGER_ENTITY_SCALE);
            dangerEntity.setLocation(20 - 14 * DANGER_ENTITY_SCALE, ScreenManager.getScreenHeight() - 20 - 32 * DANGER_ENTITY_SCALE);
        } else {
            cat = new Sprite(ImageLoader.loadSubImage("Player.png", Colors.MAGENTA, 0, 0, 32, 32));
            cat.setScale(3);
            cat.setImageEffect(ImageEffect.FLIP_HORIZONTAL);
            cat.setLocation(catLocation.x, catLocation.y);
        }
    }

    @Override
    public void draw(GraphicsHandler graphicsHandler) {
        super.draw(graphicsHandler);
        cat.draw(graphicsHandler);
        if (dangerEntity != null) {
            dangerEntity.draw(graphicsHandler);
        }
    }
}
