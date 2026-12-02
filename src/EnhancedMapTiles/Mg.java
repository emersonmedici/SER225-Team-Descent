package EnhancedMapTiles;

import Builders.FrameBuilder;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.GameObject;
import GameObject.SpriteSheet;
import Level.EnhancedMapTile;
import Level.TileType;
import Utils.Point;

public class Mg extends EnhancedMapTile {
    public Mg(Point location) {
        super(
            location.x,
            location.y,
            new SpriteSheet(ImageLoader.load("Resources/Mg1.png"), 16, 16),
            TileType.NOT_PASSABLE 
    );
    }

    public Mg(Point location, int k) {
        super(
            location.x,
            location.y,
            new SpriteSheet(ImageLoader.load("Resources/Mg2.png"), 16, 16),
            TileType.NOT_PASSABLE 
    );
    }

    public Mg(Point location, String k) {
        super(
            location.x,
            location.y,
            new SpriteSheet(ImageLoader.load("Resources/Panel1.png"), 12, 9),
            TileType.NOT_PASSABLE 
    );
    }

    @Override
    protected GameObject loadBottomLayer(SpriteSheet spriteSheet) {
        Frame frame = new FrameBuilder(spriteSheet.getSubImage(0, 0))
            .withScale(3)
            .build();

        return new GameObject(x, y, frame);
    }
}
