package Engine;

import GameObject.Rectangle;
import SpriteFont.SpriteFont;
import Utils.Mouse;
import java.awt.*;
import javax.swing.*;

/*
 * This is where the game loop process and render back buffer is setup
 */
public class GamePanel extends JPanel {
	// loads Screens on to the JPanel
	// each screen has its own update and draw methods defined to handle a "section" of the game.
	private ScreenManager screenManager;

	// used to draw graphics to the panel
	private GraphicsHandler graphicsHandler;

	private boolean isGamePaused = false;
	private SpriteFont pauseLabel;

	private SpriteFont pauseLabel2;
	private SpriteFont pauseLabel3;
	private SpriteFont pauseLabel4;
	private SpriteFont pauseLabel5;
	private SpriteFont pauseLabel6;
	private SpriteFont pauseLabel7;
	private SpriteFont pauseLabel8;

	private KeyLocker keyLocker = new KeyLocker();
	private final Key pauseKey = Key.P;
	private Thread gameLoopProcess;

	private Key showFPSKey = Key.G;
	private SpriteFont fpsDisplayLabel;
	private boolean showFPS = false;
	private int currentFPS;
	private boolean doPaint;

	// The JPanel and various important class instances are setup here
	public GamePanel() {
		super();
		this.setDoubleBuffered(true);

		// attaches Keyboard class's keyListener to this JPanel
		this.addKeyListener(Keyboard.getKeyListener());
		this.addMouseListener(Mouse.getMouseListener());
		this.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusLost(java.awt.event.FocusEvent event) {
				Mouse.reset();
			}
		});

		graphicsHandler = new GraphicsHandler();

		screenManager = new ScreenManager();

		pauseLabel = new SpriteFont("CONTROLS", 280, 180, "Arial", 40, Color.white);
		pauseLabel.setOutlineColor(Color.black);
		pauseLabel.setOutlineThickness(2.0f);

		pauseLabel2 = new SpriteFont("move player - Arrow Keys", 280, 250, "Arial", 24, Color.white);
		pauseLabel2.setOutlineColor(Color.black);
		pauseLabel2.setOutlineThickness(2.0f);

		pauseLabel3 = new SpriteFont("sprint - shift", 320, 280, "Arial", 24, Color.white);
		pauseLabel3.setOutlineColor(Color.black);
		pauseLabel3.setOutlineThickness(2.0f);

		pauseLabel4 = new SpriteFont("use held item / flashlight - left click", 190, 310, "Arial", 24, Color.white);
		pauseLabel4.setOutlineColor(Color.black);
		pauseLabel4.setOutlineThickness(2.0f);

		pauseLabel5 = new SpriteFont("interact, pick up / drop items - space", 200, 340, "Arial", 24, Color.white);
		pauseLabel5.setOutlineColor(Color.black);
		pauseLabel5.setOutlineThickness(2.0f);

		pauseLabel6 = new SpriteFont("select inventory item - 1-9", 260, 370, "Arial", 24, Color.white);
		pauseLabel6.setOutlineColor(Color.black);
		pauseLabel6.setOutlineThickness(2.0f);

		pauseLabel7 = new SpriteFont("deselect inventory item - 0", 260, 400, "Arial", 24, Color.white);
		pauseLabel7.setOutlineColor(Color.black);
		pauseLabel7.setOutlineThickness(2.0f);

		pauseLabel8 = new SpriteFont("inspect selected inventory item - e", 220, 430, "Arial", 24, Color.white);
		pauseLabel8.setOutlineColor(Color.black);
		pauseLabel8.setOutlineThickness(2.0f);

		fpsDisplayLabel = new SpriteFont("FPS", 4, 3, "Arial", 12, Color.black);

		currentFPS = Config.TARGET_FPS;

		// this game loop code will run in a separate thread from the rest of the program
		// will continually update the game's logic and repaint the game's graphics
		GameLoop gameLoop = new GameLoop(this);
		gameLoopProcess = new Thread(gameLoop.getGameLoopProcess());
	}

	// this is called later after instantiation, and will initialize screenManager
	public void setupGame() {
		setBackground(Color.BLACK);
		screenManager.initialize(new Rectangle(getX(), getY(), 800, 605));
	}

	// this starts the timer (the game loop is started here)
	public void startGame() {
		gameLoopProcess.start();
	}

	public ScreenManager getScreenManager() {
		return screenManager;
	}

	public void setCurrentFPS(int currentFPS) {
		this.currentFPS = currentFPS;
	}

	public void setDoPaint(boolean doPaint) {
		this.doPaint = doPaint;
	}

	public void update() {
		updatePauseState();
		updateShowFPSState();

		if (!isGamePaused) {
			screenManager.update();
		} else {
			Mouse.discardClicks();
		}
	}

	private void updatePauseState() {
		if (Keyboard.isKeyDown(pauseKey) && !keyLocker.isKeyLocked(pauseKey)) {
			isGamePaused = !isGamePaused;
			keyLocker.lockKey(pauseKey);
		}

		if (Keyboard.isKeyUp(pauseKey)) {
			keyLocker.unlockKey(pauseKey);
		}
	}

	private void updateShowFPSState() {
		if (Keyboard.isKeyDown(showFPSKey) && !keyLocker.isKeyLocked(showFPSKey)) {
			showFPS = !showFPS;
			keyLocker.lockKey(showFPSKey);
		}

		if (Keyboard.isKeyUp(showFPSKey)) {
			keyLocker.unlockKey(showFPSKey);
		}

		fpsDisplayLabel.setText("FPS: " + currentFPS);
	}

	public void draw() {			
		// draw current game state
		screenManager.draw(graphicsHandler);

		// if game is paused, draw pause gfx over Screen gfx
		if (isGamePaused) {
			pauseLabel.draw(graphicsHandler);
			pauseLabel2.draw(graphicsHandler);
			pauseLabel3.draw(graphicsHandler);
			pauseLabel4.draw(graphicsHandler);
			pauseLabel5.draw(graphicsHandler);
			pauseLabel6.draw(graphicsHandler);
			pauseLabel7.draw(graphicsHandler);
			pauseLabel8.draw(graphicsHandler);
			graphicsHandler.drawFilledRectangle(0, 0, ScreenManager.getScreenWidth(), ScreenManager.getScreenHeight(), new Color(0, 0, 0, 100));
		}

		if (showFPS) {
			fpsDisplayLabel.draw(graphicsHandler);
		}
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		if (doPaint) {
			// every repaint call will schedule this method to be called
			// when called, it will setup the graphics handler and then call this class's draw method

			Graphics2D g2 = (Graphics2D) g.create();
			double baseWidth = 800; //original width
			double  baseHeight = 605; //original height

			//double scale = Math.floor(Math.min(getWidth() / baseWidth, getHeight() / baseHeight));
			double scale = Math.min(getWidth() / baseWidth, getHeight() / baseHeight);
			// prevent the scale from becoming zero if the window is smaller than the game.
			//scale = Math.max(1.0, scale);

			//keeps the content centered
			double offsetx = (getWidth() - baseWidth * scale) / 2;
			double offsety = (getHeight() - baseHeight * scale) / 2;

			g2.translate(offsetx, offsety);
			g2.scale(scale, scale);

			//limits drawing area
			g2.clipRect(0, 0, (int)(baseWidth), (int)(baseHeight));

			graphicsHandler.setGraphics(g2);
			draw();
			g2.dispose(); //clears g2

		}
	}
}
