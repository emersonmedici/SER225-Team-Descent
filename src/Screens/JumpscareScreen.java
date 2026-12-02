package Screens;

import Engine.GraphicsHandler;
import Engine.ImageLoader;
import Engine.Screen;
import Engine.ScreenManager;
import GameObject.SpriteSheet;
import Sound.SoundEffect;
import Sound.SoundManager;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.Random;

// Plays when the player dies: the dead body in the frozen level, a fade to black,
// 2 to 10 seconds of black, then the monster that killed them
// lunges at the screen with a scream (jumpscare.wav), jitters and flickers, and fades out.
// Everything is sized from the screen's width/height, so it fills the screen at any window size.
public class JumpscareScreen extends Screen {

    private boolean showBody = true;  //used in final cutscene

    // Which monster killed the player
    public enum Monster {
        // image, frame size in the sheet, and where its face is in the frame (in sprite pixels) so the lunge zooms onto it
        // outlined versions of each monster's sprite, made from the jumpscare pictures
        DANGER("Resources/JumpscareDanger.png", 46, 32, 23.5f, 10f, 12f),
        VENT("Resources/JumpscareVent.png", 32, 32, 5.5f, 15f, 13f);

        private final String imageName;
        private final int frameWidth;
        private final int frameHeight;
        private final float faceX;
        private final float faceY;
        private final float faceHeight;

        Monster(String imageName, int frameWidth, int frameHeight, float faceX, float faceY, float faceHeight) {
            this.imageName = imageName;
            this.frameWidth = frameWidth;
            this.frameHeight = frameHeight;
            this.faceX = faceX;
            this.faceY = faceY;
            this.faceHeight = faceHeight;
        }
    }

    // Timeline, in frames (the game runs at 60 frames a second)
    private static final int BODY_FRAMES = 90;        // the frozen level with the player's dead body, about 1.5 seconds
    private static final int BODY_FADE_FRAMES = 40;   // then the level fades to black
    private static final int BODY_END = BODY_FRAMES + BODY_FADE_FRAMES;
    private static final int MIN_BLACK_FRAMES = 2 * 60;   // then a black screen: a random wait of
    private static final int MAX_BLACK_FRAMES = 10 * 60;  // 2 to 10 seconds, so the player never knows when it's coming
    private static final int LUNGE_FRAMES = 10;  // the monster rushes from full body to its face
    private static final int HOLD_FRAMES = 50;   // face fills the screen, shaking and flickering
    private static final int FADE_FRAMES = 20;   // fade back to black
    private static final int BLACK_HOLD_FRAMES = 2 * 60;  // stays black for 2 seconds before the level fades back in

    // Worked out in start(), because the black wait is different every time
    private int scareStart;
    private int fadeStart;
    private int blackHoldStart;
    private int totalFrames;

    // The jitter: the picture jumps to a new random spot every frame, up to this many pixels each way
    private static final float MAX_SHAKE = 30f;  // pixels at the moment of the lunge
    private static final float MIN_SHAKE = 16f;  // pixels by the end of the hold (stays violent the whole time)

    // Dave's face flashes over the danger entity once during the hold (a hint that they're the same thing)
    // DAVE_FLASH is counted in frames from when the monster appears
    private static final int DAVE_FLASH = LUNGE_FRAMES + 18;
    private static final int DAVE_FLASH_FRAMES = 7;
    // where Dave's face is in his 24x24 picture, and how much of him fills the screen's height
    private static final float DAVE_FACE_X = 12f;
    private static final float DAVE_FACE_Y = 7f;
    private static final float DAVE_FACE_HEIGHT = 14f;

    // TV static drawn over everything: a few small noise pictures, stretched to the screen so the specks are chunky
    private static final int STATIC_FRAME_COUNT = 6;
    private static final int STATIC_WIDTH = 160;
    private static final int STATIC_HEIGHT = 120;
    private static final float STATIC_STRENGTH = 0.22f;        // how see-through the static is normally (0 = none, 1 = only static)
    private static final float STATIC_STRENGTH_DAVE = 0.4f;    // heavier while Dave shows, like the signal is breaking up

    private final BufferedImage dangerImage;
    private final BufferedImage ventImage;
    private final BufferedImage daveImage;
    private final BufferedImage[] staticFrames = new BufferedImage[STATIC_FRAME_COUNT];
    private final Random random = new Random();
    private final Runnable onFinished;

    private Monster monster;
    private BufferedImage image;
    private int frame;
    private boolean running = false;

    // Set each update, so drawing stays the same if it's drawn more than once a frame
    private float shakeX;
    private float shakeY;
    private boolean flickerOff;
    private boolean redFlash;
    private boolean showDave;
    private Color backgroundColor = Color.black;

    // The background strobes between these behind the monster, changing every BACKGROUND_FLASH_FRAMES frames
    private static final int BACKGROUND_FLASH_FRAMES = 2;
    private static final Color[] BACKGROUND_COLORS = {
        Color.black,
        new Color(110, 0, 0),    // dark red
        new Color(200, 0, 0),    // blood red
        new Color(255, 45, 45),  // bright red
    };
    private static final Color BACKGROUND_WHITE = new Color(255, 255, 255); // every other flash is white
    // Behind Dave: white and reds only, so his black hair and outline never vanish into black
    private static final Color[] DAVE_BACKGROUND_COLORS = {
        new Color(110, 0, 0),
        new Color(200, 0, 0),
        new Color(255, 45, 45),
    };

    private int staticIndex;
    private boolean staticTear;   // a bright band rolling across the screen this frame
    private float staticTearY;    // where the band is, 0 (top) to 1 (bottom)

    // onFinished runs once the jumpscare is over (PlayLevelScreen restarts the level there)
    public JumpscareScreen(Runnable onFinished) {
        this.onFinished = onFinished;
        // Loaded now, not when the player dies, so nothing stalls at the moment of the scare
        dangerImage = loadFrame(Monster.DANGER);
        ventImage = loadFrame(Monster.VENT);
        daveImage = ImageLoader.load("Resources/JumpscareDave.png");
        for (int i = 0; i < STATIC_FRAME_COUNT; i++) {
            staticFrames[i] = makeStaticFrame();
        }
    }

    // One picture of random grey specks, with every other row darker like an old TV's scanlines
    private BufferedImage makeStaticFrame() {
        BufferedImage noise = new BufferedImage(STATIC_WIDTH, STATIC_HEIGHT, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < STATIC_HEIGHT; y++) {
            for (int x = 0; x < STATIC_WIDTH; x++) {
                int grey = random.nextInt(256);
                if (y % 2 == 1) {
                    grey = grey / 3;
                }
                noise.setRGB(x, y, (grey << 16) | (grey << 8) | grey);
            }
        }
        return noise;
    }

    private static BufferedImage loadFrame(Monster monster) {
        SpriteSheet sheet = new SpriteSheet(ImageLoader.load(monster.imageName), monster.frameWidth, monster.frameHeight);
        return sheet.getSubImage(0, 0);
    }

    // Starts the jumpscare for the monster that killed the player
    public void start(Monster monster) {
        this.monster = monster;
        if (monster == Monster.VENT) {
            image = ventImage;
        } else {
            image = dangerImage;
        }
        frame = 0;
        scareStart = BODY_END + MIN_BLACK_FRAMES + random.nextInt(MAX_BLACK_FRAMES - MIN_BLACK_FRAMES + 1);
        fadeStart = scareStart + LUNGE_FRAMES + HOLD_FRAMES;
        blackHoldStart = fadeStart + FADE_FRAMES;
        totalFrames = blackHoldStart + BLACK_HOLD_FRAMES;
        shakeX = 0;
        shakeY = 0;
        flickerOff = false;
        redFlash = false;
        showDave = false;
        backgroundColor = Color.black;
        running = true;
        showBody = true;
    }

    // Starts the scare right away without the fade to black and corpse for the final cutscene
    public void startImmediately(Monster monster) {
        start(monster);   // sets everything up the normal way first
        showBody = false;
        scareStart = 0;
        fadeStart = scareStart + LUNGE_FRAMES + HOLD_FRAMES;
        blackHoldStart = fadeStart + FADE_FRAMES;
        totalFrames = blackHoldStart + BLACK_HOLD_FRAMES;
    }

    public boolean isRunning() {
        return running;
    }

    // True while the frozen level (with the dead body) should be drawn underneath this screen
    public boolean isShowingBody() {
        return running && showBody && frame < BODY_END;
    }

    @Override
    public void initialize() {
    }

    @Override
    public void update() {
        if (running == false) {
            return;
        }

        // New static every frame (never the same picture twice in a row, so it never looks frozen)
        staticIndex = (staticIndex + 1 + random.nextInt(STATIC_FRAME_COUNT - 1)) % STATIC_FRAME_COUNT;
        staticTear = random.nextInt(4) == 0;
        staticTearY = random.nextFloat();

        if (frame == scareStart) {
            SoundManager.play(SoundEffect.JUMPSCARE, 1f);
        }

        // Shake and flicker are picked here, once per frame
        if (frame >= scareStart) {
            int scareFrame = frame - scareStart;
            float shakeProgress = Math.min(1f, scareFrame / (float) (LUNGE_FRAMES + HOLD_FRAMES));
            float shake = MAX_SHAKE + (MIN_SHAKE - MAX_SHAKE) * shakeProgress;
            shakeX = (random.nextFloat() * 2 - 1) * shake;
            shakeY = (random.nextFloat() * 2 - 1) * shake;

            // No flicker during the lunge itself, so the player always sees it coming at them
            boolean inHold = scareFrame >= LUNGE_FRAMES && frame < fadeStart;
            flickerOff = inHold && random.nextInt(10) == 0;
            redFlash = inHold && flickerOff == false && random.nextInt(6) == 0;

            // Only the danger entity hides Dave's face
            showDave = false;
            if (monster == Monster.DANGER) {
                showDave = scareFrame >= DAVE_FLASH && scareFrame < DAVE_FLASH + DAVE_FLASH_FRAMES;
            }
            // Dave is shown clearly: no flicker or red over him
            if (showDave) {
                flickerOff = false;
                redFlash = false;
            }

            // Strobing background: a new colour every few frames (and right away when Dave appears)
            boolean daveJustAppeared = showDave && scareFrame == DAVE_FLASH;
            if (scareFrame % BACKGROUND_FLASH_FRAMES == 0 || daveJustAppeared) {
                backgroundColor = pickBackgroundColor();
            }
        }

        frame++;
        if (frame >= totalFrames) {
            running = false;
            onFinished.run();
        }
    }

    // Every other flash is white, with a random black or red in between (behind Dave: white and reds)
    private Color pickBackgroundColor() {
        if (backgroundColor.equals(BACKGROUND_WHITE) == false) {
            return BACKGROUND_WHITE;
        }
        if (showDave) {
            return pickDifferent(DAVE_BACKGROUND_COLORS);
        }
        return pickDifferent(BACKGROUND_COLORS);
    }

    private Color pickDifferent(Color[] colors) {
        Color picked = colors[random.nextInt(colors.length)];
        while (picked.equals(backgroundColor)) {
            picked = colors[random.nextInt(colors.length)];
        }
        return picked;
    }

    @Override
    public void draw(GraphicsHandler graphicsHandler) {
        int screenWidth = ScreenManager.getScreenWidth();
        int screenHeight = ScreenManager.getScreenHeight();

        // The dead body: PlayLevelScreen has already drawn the frozen level, this only fades it to black
        if (isShowingBody()) {
            if (frame >= BODY_FRAMES) {
                float fade = (frame - BODY_FRAMES) / (float) BODY_FADE_FRAMES;
                graphicsHandler.drawFilledRectangle(0, 0, screenWidth, screenHeight, new Color(0, 0, 0, Math.round(255 * fade)));
            }
            return;
        }

        graphicsHandler.drawFilledRectangle(0, 0, screenWidth, screenHeight, Color.black);
        if (running == false || image == null) {
            return;
        }
        // Plain black while waiting for the scare, and again for the hold after it
        if (frame < scareStart || frame >= blackHoldStart) {
            return;
        }

        int scareFrame = frame - scareStart;

        // the strobing background
        graphicsHandler.drawFilledRectangle(0, 0, screenWidth, screenHeight, backgroundColor);

        if (showDave) {
            // Dave's face takes the monster's place for a few frames, then it's back
            float scale = screenHeight / DAVE_FACE_HEIGHT;
            drawScaled(graphicsHandler, daveImage, DAVE_FACE_X, DAVE_FACE_Y, scale, screenWidth, screenHeight);
        } else if (flickerOff == false) {
            // Lunge: ease out, so it rushes in fast and then slams to a stop
            float lunge = Math.min(1f, scareFrame / (float) LUNGE_FRAMES);
            float eased = 1f - (1f - lunge) * (1f - lunge) * (1f - lunge);

            // Starts with the whole monster filling the screen's height, ends with just its face filling it
            float startScale = screenHeight / (float) image.getHeight();
            float endScale = screenHeight / monster.faceHeight;
            float scale = startScale + (endScale - startScale) * eased;

            // Keeps creeping a little closer while it holds
            if (scareFrame > LUNGE_FRAMES) {
                float holdProgress = Math.min(1f, (scareFrame - LUNGE_FRAMES) / (float) HOLD_FRAMES);
                scale = scale * (1f + 0.08f * holdProgress);
            }

            // The point of the image kept in the middle of the screen moves from the image's centre to the face
            float anchorX = image.getWidth() / 2f + (monster.faceX - image.getWidth() / 2f) * eased;
            float anchorY = image.getHeight() / 2f + (monster.faceY - image.getHeight() / 2f) * eased;

            drawScaled(graphicsHandler, image, anchorX, anchorY, scale, screenWidth, screenHeight);
        }

        if (showDave) {
            drawStatic(graphicsHandler, STATIC_STRENGTH_DAVE, screenWidth, screenHeight);
        } else {
            drawStatic(graphicsHandler, STATIC_STRENGTH, screenWidth, screenHeight);
        }

        // White flash right as it appears
        if (scareFrame < 4) {
            int alpha = 230 - scareFrame * 60;
            graphicsHandler.drawFilledRectangle(0, 0, screenWidth, screenHeight, new Color(255, 255, 255, alpha));
        }

        if (redFlash) {
            graphicsHandler.drawFilledRectangle(0, 0, screenWidth, screenHeight, new Color(150, 0, 0, 110));
        }

        if (frame >= fadeStart) {
            float fade = Math.min(1f, (frame - fadeStart) / (float) FADE_FRAMES);
            graphicsHandler.drawFilledRectangle(0, 0, screenWidth, screenHeight, new Color(0, 0, 0, Math.round(255 * fade)));
        }
    }

    // Draws TV static over the whole screen, strength = how see-through it is (0..1)
    private void drawStatic(GraphicsHandler graphicsHandler, float strength, int screenWidth, int screenHeight) {
        Graphics2D g = graphicsHandler.getGraphics();
        Composite oldComposite = g.getComposite();
        Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);

        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, strength));
        // nearest neighbour keeps the specks blocky instead of a grey blur
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        graphicsHandler.drawImage(staticFrames[staticIndex], 0, 0, screenWidth, screenHeight);

        // Now and then a brighter band of static tears across the screen
        if (staticTear) {
            int bandHeight = screenHeight / 10;
            int bandY = Math.round(staticTearY * (screenHeight - bandHeight));
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(0.8f, strength * 3f)));
            graphicsHandler.drawImage(staticFrames[(staticIndex + 1) % STATIC_FRAME_COUNT], 0, bandY, screenWidth, bandHeight);
        }

        g.setComposite(oldComposite);
        if (oldHint != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
        }
    }

    // Draws a picture blown up by scale, with the point (anchorX, anchorY) of the picture in the middle of the screen (plus shake)
    private void drawScaled(GraphicsHandler graphicsHandler, BufferedImage picture, float anchorX, float anchorY, float scale, int screenWidth, int screenHeight) {
        float scaleX = scale;
        float scaleY = scale;
        int drawWidth = Math.round(picture.getWidth() * scaleX);
        int drawHeight = Math.round(picture.getHeight() * scaleY);

        Graphics2D g = graphicsHandler.getGraphics();
        AffineTransform oldTransform = g.getTransform();
        Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);

        // Keep the pixel art sharp when it's blown up this big
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.translate(screenWidth / 2f + shakeX, screenHeight / 2f + shakeY);
        graphicsHandler.drawImage(picture, Math.round(-anchorX * scaleX), Math.round(-anchorY * scaleY), drawWidth, drawHeight);

        g.setTransform(oldTransform);
        if (oldHint != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
        }
    }
}
