package EnhancedMapTiles;

import Builders.FrameBuilder;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.GameObject;
import GameObject.SpriteSheet;
import Level.EnhancedMapTile;
import Level.TileType;
import Utils.Point;

public class BlockedWallTile extends EnhancedMapTile {
    public BlockedWallTile(Point location) {
        super(
            location.x,
            location.y,
            new SpriteSheet(ImageLoader.load("Resources/UnlockWallY.png"), 16, 16),
            TileType.NOT_PASSABLE 
    );
    }

    // Same wall (opens with minigame 1), but with a different image
    public BlockedWallTile(Point location, String imageName) {
        super(
            location.x,
            location.y,
            new SpriteSheet(ImageLoader.load(imageName), 16, 16),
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

    // it's a wall, so the flashlight stops here (Map.refreshLightBlockers reads this)
    @Override
    public boolean blocksLight() {
        return true;
    }
}
