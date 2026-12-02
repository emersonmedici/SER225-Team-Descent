package NPCs;

import java.util.HashMap;

import Builders.FrameBuilder;
import Engine.GraphicsHandler;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.ImageEffect;
import GameObject.SpriteSheet;
import Level.NPC;
import Level.Player;
import Utils.Direction;
import Utils.Point;

public class Car extends NPC {
    private int totalAmountMoved = 0;
    private Direction direction = Direction.LEFT;
    private float speed = 1.5f;

    private int maxDistance = 120;   
    private int delayFrames = 0;     
    
    public Car(int id, Point location) {
        super(id, location.x, location.y, new SpriteSheet(ImageLoader.load("Resources/car2.png"), 64, 64), "WALK_RIGHT");
    }

        // for the credits: custom speed and distance, with a pause before driving off
    public Car(int id, Point location, float speed, int maxDistance, int delayFrames) {
        super(id, location.x, location.y, new SpriteSheet(ImageLoader.load("Resources/car2.png"), 64, 64), "WALK_RIGHT");
        this.speed = speed;
        this.maxDistance = maxDistance;
        this.delayFrames = delayFrames;
    }

    
    // this code makes the bug npc walk back and forth (left to right)
    @Override
public void performAction(Player player) {
    if (direction == Direction.RIGHT) {
        currentAnimationName = "WALK_RIGHT";
    } else {
        currentAnimationName = "WALK_LEFT";
    }

    if (delayFrames > 0) {
        delayFrames--;
        return;
    }

    if (totalAmountMoved < maxDistance) {
        float amountMoved = moveXHandleCollision(speed * direction.getVelocityX());
        totalAmountMoved += Math.abs(amountMoved);
    }
}
    


    @Override
    public HashMap<String, Frame[]> loadAnimations(SpriteSheet spriteSheet) {
        return new HashMap<String, Frame[]>() {{
            put("STAND_LEFT", new Frame[] {
                new FrameBuilder(spriteSheet.getSprite(0, 6))
                    .withScale(3)
                    .withBounds(25, 20, 30, 20)
                    .build()
            });
            put("STAND_RIGHT", new Frame[] {
                new FrameBuilder(spriteSheet.getSprite(0, 6))
                    .withScale(3)
                    .withBounds(25, 20, 30, 20)
                    .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                    .build()
           });
           put("WALK_LEFT", new Frame[] {
                new FrameBuilder(spriteSheet.getSprite(0, 6), 8)
                        .withScale(3)
                        .withBounds(25, 20, 30,20)
                        .build(),
                new FrameBuilder(spriteSheet.getSprite(0, 6), 8)
                        .withScale(3)
                        .withBounds(25, 20, 30, 20)
                        .build()
            });
            put("WALK_RIGHT", new Frame[] {
                new FrameBuilder(spriteSheet.getSprite(0, 6), 8)
                        .withScale(3)
                        .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                        .withBounds(25, 20, 30, 20)
                        .build(),
                new FrameBuilder(spriteSheet.getSprite(0, 6), 8)
                        .withScale(3)
                        .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                        .withBounds(25, 20, 30, 20)
                        .build()
            });
        }};
    }

    @Override
    public void draw(GraphicsHandler graphicsHandler) {
        super.draw(graphicsHandler);
    }
}
