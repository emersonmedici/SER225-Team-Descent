package EnhancedMapTiles;

import Builders.FrameBuilder;
import Engine.ImageLoader;
import GameObject.GameObject;
import GameObject.SpriteSheet;
import Level.Player;
import Scripts.PickupObjectScript;
import Utils.Point;
import java.awt.image.BufferedImage;

public class Flashlight extends CarriableObject {
    private boolean on;

    public Flashlight(Point location) {
        super(location, loadSpriteSheet());
        setInteractScript(new PickupObjectScript());
    }

    private static SpriteSheet loadSpriteSheet() {
        BufferedImage image = ImageLoader.load("Resources/Flashlight.png");
        return new SpriteSheet(image, image.getWidth(), image.getHeight());
    }

    @Override
    protected GameObject loadBottomLayer(SpriteSheet spriteSheet) {
        return new GameObject(x, y, new FrameBuilder(spriteSheet.getSubImage(0, 0))
                .withScale(3).build());
    }

    public boolean isOn() { return on; }

    public void setOn(boolean on) { this.on = on; }

    @Override
    public boolean use(Player player) {
        if (player.isLocked() || player.getCarriedObject() != this) return false;
        on = !on;
        return true;
    }
}
