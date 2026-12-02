package Engine;

import javax.swing.*;
/*
 * The JFrame that holds the GamePanel
 * Just does some setup and exposes the gamePanel's screenManager to allow an external class to setup their own content and attach it to this engine.
 */
public class GameWindow {
	private static GameWindow mg;
	private JFrame gameWindow;
	private GamePanel gamePanel;
	private boolean isMinigameOpen = false;
	private JPanel minigameCopy;

	public GameWindow() {
		mg = this;
		gameWindow = new JFrame("Game");
		gameWindow.setUndecorated(true); //removes borders
		gamePanel = new GamePanel();
		gamePanel.setFocusable(true);
		gamePanel.requestFocusInWindow();
		gameWindow.setContentPane(gamePanel);
		gameWindow.setResizable(false);
		//gameWindow.setSize(Config.GAME_WINDOW_WIDTH, Config.GAME_WINDOW_HEIGHT);
		gameWindow.setExtendedState(JFrame.MAXIMIZED_BOTH);
		gameWindow.setLocationRelativeTo(null);
		gameWindow.setVisible(true);
		gameWindow.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // it'd be nice if this actually worked more than 1/3rd of the time
		gamePanel.setupGame();
	}

	public void displayMinigame(JPanel panel) {		
		if (checkIfMgOpen() == true) {
			return;
		}
			isMinigameOpen = true;
			minigameCopy = panel;
			gamePanel.add(panel);
			gamePanel.revalidate();
			gamePanel.repaint();	
	}

	public boolean checkIfMgOpen() {
		return isMinigameOpen;
	}

	public void minigameCloser() {
		if(minigameCopy != null) {
			gamePanel.remove(minigameCopy);
			minigameCopy = null;
		}
		isMinigameOpen = false;
		gamePanel.revalidate();
		gamePanel.repaint();
	}

	public static GameWindow getGameWindow() {
		return mg;
	}

	// triggers the game loop to start as defined in the GamePanel class
	public void startGame() {
		gamePanel.startGame();
	}

	public ScreenManager getScreenManager() {
		return gamePanel.getScreenManager();
	}
}
