package EnhancedMapTiles.ArtTiles;

import java.awt.image.BufferedImage;

import Builders.FrameBuilder;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.GameObject;
import GameObject.SpriteSheet;
import Level.EnhancedMapTile;
import Level.TileType;
import Utils.Point;

public class HeartMonitor extends EnhancedMapTile {

    // location is the top-left corner of the image (the map centres it on a tile)
    public HeartMonitor(Point location, Point image) {
        super(location.x, location.y, loadImage(location, image), null, TileType.NOT_PASSABLE);
    }

    // Built before super() runs, so it can't rely on any fields
    // image is (x = column, y = row) in the sprite sheet
    private static GameObject loadImage(Point location, Point image) {
        SpriteSheet spriteSheet = new SpriteSheet(ImageLoader.load("Resources/HeartMonitor.png"), 32, 32);
        BufferedImage subImage = spriteSheet.getSubImage((int)image.y, (int)image.x);
        Frame frame = new FrameBuilder(subImage)
            .withBounds(ArtTileBounds.fitToImage(subImage))
            .withScale(3)
            .build();

        return new GameObject(location.x, location.y, frame);
    }
}
