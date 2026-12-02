package Screens;

import javax.swing.*;
import Engine.GameWindow;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import Sound.SoundEffect;
import Sound.SoundManager;
import Level.Player;

public class MiniGame2 {	
    private JLabel infoLabel, nameLabel, loseLabel, winLabel, sLabel;
	private JPanel infoPanel, losePanel, winPanel, sPanel, topPanel, midPanel, bottomPanel, mainPanel;
	private JButton button, button2, button3, button4, button5, button6, button7, button8, button9, close;    
    private ImageIcon icon, icon2, icon3, icon4, icon5, icon6, icon7, icon8, icon9;
	private int sCounter = 1;
	private int clickCounter = 1;
	private int[] placeHolder = new int[3];
	private JButton[] buttonChoices;
	private static boolean winGame;
	GameWindow miniWindow = GameWindow.getGameWindow();

	// Loads a picture from inside the game (not a file on disk), so it also works when the game is packed into a jar.
	// A missing picture gives an empty icon instead of crashing.
	private static ImageIcon loadIcon(String path) {
		java.net.URL url = MiniGame2.class.getClassLoader().getResource(path);
		if (url == null) {
			System.out.println("Unable to find image " + path);
			return new ImageIcon();
		}
		return new ImageIcon(url);
	}

    public MiniGame2(String frameTitle, int frameWidth, int frameHeight) {
		GridBagConstraints a = new GridBagConstraints();
		a.gridx = 0;
		a.gridy = 0;
		a.anchor = GridBagConstraints.CENTER;
		
		GridBagConstraints k = new GridBagConstraints();
		k.gridx = 0;
		k.gridy = 1;
		k.anchor = GridBagConstraints.CENTER;
		k.insets = new Insets(15,0,0,0);
		
		GridBagConstraints l = new GridBagConstraints();
		l.gridx = 0;
		l.gridy = 2;
		l.anchor = GridBagConstraints.CENTER;
		l.insets = new Insets(5,0,0,0);
	
		GridBagConstraints m = new GridBagConstraints();
		m.gridx = 0;
		m.gridy = 3;
		m.anchor = GridBagConstraints.CENTER;
		
		GridBagConstraints s = new GridBagConstraints();
		s.gridx = 0;
		s.gridy = 4;
		s.anchor = GridBagConstraints.CENTER;

		GridBagConstraints d = new GridBagConstraints();
		d.gridx = 0;
		d.gridy = 5;
		d.anchor = GridBagConstraints.CENTER;
		
		topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.X_AXIS));
        topPanel.setOpaque(true);

		midPanel = new JPanel();
        midPanel.setLayout(new BoxLayout(midPanel, BoxLayout.X_AXIS));
        midPanel.setOpaque(true);
        midPanel.setBackground(Color.WHITE);

		bottomPanel = new JPanel();    
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.X_AXIS));
        bottomPanel.setOpaque(true);
        bottomPanel.setBackground(Color.WHITE);

		mainPanel = new JPanel();    
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setOpaque(true);
        mainPanel.setBackground(Color.WHITE);

		sPanel = new JPanel();  
		sPanel.setBackground(Color.WHITE); 
		sLabel = new JLabel("Stage: " + sCounter, SwingConstants.CENTER);

		sLabel.setAlignmentY(Component.LEFT_ALIGNMENT);
		sPanel.add(sLabel);

		losePanel = new JPanel(); 
		losePanel.setLayout(new BoxLayout(losePanel, BoxLayout.X_AXIS));
		loseLabel = new JLabel("You lost, try again!", SwingConstants.CENTER);
		loseLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		losePanel.add(loseLabel);
		losePanel.setBackground(Color.WHITE);

		nameLabel = new JLabel("Simon Says:", SwingConstants.CENTER);
		nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		
		infoLabel = new JLabel("Click the buttons that light up");
		infoPanel = new JPanel(); 
		infoPanel.setBackground(Color.WHITE);       
		infoPanel.setLayout(new GridBagLayout());
		infoPanel.add(nameLabel, l);
		infoPanel.add(infoLabel, m);

		icon = loadIcon("Resources/Tile1.png");
		button = new JButton (icon);

		icon2 = loadIcon("Resources/Triangle.png");
		button2 = new JButton (icon2);

		icon3 = loadIcon("Resources/Circle.png");
		button3 = new JButton (icon3);

		icon4 = loadIcon("Resources/Arrow.png");
		button4 = new JButton (icon4);

		icon5 = loadIcon("Resources/Swirl.png"); 
		button5 = new JButton (icon5);	
		
		icon6 = loadIcon("Resources/Umbrella.png"); 
		button6 = new JButton (icon6);

		icon7 = loadIcon("Resources/Mountains.png");
		button7 = new JButton (icon7);

		icon8 = loadIcon("Resources/Idk.png"); 
		button8 = new JButton (icon8);

		icon9 = loadIcon("Resources/Hourglass.png");
		button9 = new JButton (icon9);

		close = new JButton("Close");

        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setPreferredSize(new Dimension(80, 80));
        button.setMaximumSize(new Dimension(80, 80));
        button2.setAlignmentX(Component.CENTER_ALIGNMENT);
        button2.setPreferredSize(new Dimension(80, 80));
        button2.setMaximumSize(new Dimension(80, 80));
        button3.setAlignmentX(Component.CENTER_ALIGNMENT);
        button3.setPreferredSize(new Dimension(80, 80));
        button3.setMaximumSize(new Dimension(80, 80));
        button4.setAlignmentX(Component.CENTER_ALIGNMENT);
        button4.setPreferredSize(new Dimension(80, 80));
        button4.setMaximumSize(new Dimension(80, 80));
        button5.setAlignmentX(Component.CENTER_ALIGNMENT);
        button5.setPreferredSize(new Dimension(80, 80));
        button5.setMaximumSize(new Dimension(80, 80));		
		button6.setAlignmentX(Component.CENTER_ALIGNMENT);
        button6.setPreferredSize(new Dimension(80, 80));
        button6.setMaximumSize(new Dimension(80, 80));		
        button7.setAlignmentX(Component.CENTER_ALIGNMENT);
        button7.setPreferredSize(new Dimension(80, 80));
        button7.setMaximumSize(new Dimension(80, 80));
        button8.setAlignmentX(Component.CENTER_ALIGNMENT);
        button8.setPreferredSize(new Dimension(80, 80));
        button8.setMaximumSize(new Dimension(80, 80));		
		button9.setAlignmentX(Component.CENTER_ALIGNMENT);
        button9.setPreferredSize(new Dimension(80, 80));
        button9.setMaximumSize(new Dimension(80, 80));	
        close.setAlignmentX(Component.CENTER_ALIGNMENT);
        close.setPreferredSize(new Dimension(40, 20));
        close.setMaximumSize(new Dimension(40, 20));

		topPanel.add(button);
		topPanel.add(button2);
		topPanel.add(button3);
		midPanel.add(button4);
		midPanel.add(button5);
		midPanel.add(button6);
		bottomPanel.add(button7);
		bottomPanel.add(button8);
		bottomPanel.add(button9);

		mainPanel.add(infoPanel, a);
		mainPanel.add(sPanel, k);
		mainPanel.add(topPanel, l);
		mainPanel.add(midPanel, m);
		mainPanel.add(bottomPanel, s);
		mainPanel.add(close, d);

		buttonChoices = new JButton[] {button, button2, button3, button4, button5, button6, button7, button8, button9, close};
    	addButtonListener(button);
        addButtonListener(button2);
        addButtonListener(button3);
        addButtonListener(button4);
        addButtonListener(button5); 
        addButtonListener(button6); 
        addButtonListener(button7);
        addButtonListener(button8);
        addButtonListener(button9);
		addButtonListener(close);

        mainPanel.setVisible(true);
		stageController(buttonChoices);
    }
	
	Player player;

    private void addButtonListener(JButton playerButton) {
        playerButton.addActionListener(new ActionListener() {
            //@Override
            Player player;
			public void actionPerformed(ActionEvent e) {
				playerButtons(playerButton);
				checkCorrect(playerButton, placeHolder);
				if (playerButton == close || player.getHealth() == 0) {
					GameWindow miniWindow = GameWindow.getGameWindow();
					miniWindow.minigameCloser(mainPanel);
				}
            }
        });
    }

	public void playerButtons (JButton playerButton) {
		playerButton.setBorder(BorderFactory.createLineBorder(Color.PINK, 3));
	}

	public void clearButtons () {
		for(int i=0; i<buttonChoices.length; i++) {
			buttonChoices[i].setBorder(BorderFactory.createEmptyBorder());
		}
	}

	public void checkCorrect (JButton playerButton, int[] placeHolder) {
		GridBagConstraints n = new GridBagConstraints();
		n.gridx = 0;
		n.gridy = 6;
		n.anchor = GridBagConstraints.CENTER;

		playerButtons(playerButton);

			if (clickCounter < sCounter && playerButton == buttonChoices[placeHolder[clickCounter -1]]) {
				clickCounter++;
			} else if (clickCounter == 3 && playerButton == buttonChoices[placeHolder[clickCounter-1]]){
				SoundManager.play(SoundEffect.PUZZLE_COMPLETE);
				winPanel = new JPanel();  
				winPanel.setBackground(Color.WHITE); 
				winLabel = new JLabel("You win! Congrats", SwingConstants.CENTER);
				winLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
				winPanel.add(winLabel);
				setWinGame(true);

				Timer timer = new Timer(100, e -> { 
					mainPanel.removeAll();
					mainPanel.add(winPanel);
					mainPanel.revalidate();
					mainPanel.repaint();
				});
				timer.start();
				timer.setRepeats(false);

				Timer timer2 = new Timer(1000, e -> { 
					GameWindow miniWindow = GameWindow.getGameWindow();
					miniWindow.minigameCloser(mainPanel);
				});
				timer2.start();
				timer2.setRepeats(false);

			} else if (clickCounter == sCounter && playerButton == buttonChoices[placeHolder[clickCounter-1]]) {
				Timer buttonTimer = new Timer(500, e -> {
					clearButtons();
					sCounter++;
					sLabel.setText("Stage: " + sCounter);
					clickCounter = 1;
					stageController(buttonChoices);
					mainPanel.revalidate();
					mainPanel.repaint();
				});
				buttonTimer.setRepeats(false);
				buttonTimer.start();	
			} else {
				clearButtons();
				mainPanel.add(losePanel, n);
				setWinGame(false);
				mainPanel.revalidate();
				mainPanel.repaint();
				sCounter = 1;
				clickCounter = 1;
				sLabel.setText("Stage: " + sCounter);
				stageController(buttonChoices);
			} 
	}

	public void stageController(JButton[] buttonChoices) {
		if (sCounter == 1) {
			clearButtons();
			int randomButton = (int) (Math.random() * (8 - 0 + 1) + 0);
			placeHolder[0] = randomButton;
				Timer timer = new Timer(1000, e -> { 
					buttonChoices[randomButton].setBorder(BorderFactory.createLineBorder(Color.BLUE, 3));
				});
				timer.start();
				timer.setRepeats(false);

				Timer timer2 = new Timer(2000, e -> { 
					buttonChoices[randomButton].setBorder(BorderFactory.createEmptyBorder());
				});
				timer2.start();
				timer2.setRepeats(false);
				clearButtons();
		}

		if (sCounter == 2) {
			clearButtons();
			int randomButton = (int) (Math.random() * (8 - 0 + 1) + 0);
			placeHolder[0] = randomButton;
				Timer timer = new Timer(1000, e -> { 
					buttonChoices[randomButton].setBorder(BorderFactory.createLineBorder(Color.BLUE, 3));
				});
				timer.start();
				timer.setRepeats(false);

				Timer timer2 = new Timer(2000, e -> { 
					buttonChoices[randomButton].setBorder(BorderFactory.createEmptyBorder());
				});
				timer2.start();
				timer2.setRepeats(false);

			int randomButton2 = (int) (Math.random() * (8 - 0 + 1) + 0);
			placeHolder[1] = randomButton2;
				Timer timer3 = new Timer(2350, e -> { 
					buttonChoices[randomButton2].setBorder(BorderFactory.createLineBorder(Color.BLUE, 3));
				});
				timer3.start();
				timer3.setRepeats(false);

				Timer timer4 = new Timer(3350, e -> { 
					buttonChoices[randomButton2].setBorder(BorderFactory.createEmptyBorder());
				});
				timer4.start();
				timer4.setRepeats(false);
		}

		if (sCounter == 3) {
			clearButtons();
			int randomButton = (int) (Math.random() * (8 - 0 + 1) + 0);
			placeHolder[0] = randomButton;
				Timer timer = new Timer(1000, e -> { 
					buttonChoices[randomButton].setBorder(BorderFactory.createLineBorder(Color.BLUE, 3));
				});
				timer.start();
				timer.setRepeats(false);

				Timer timer2 = new Timer(2000, e -> { 
					buttonChoices[randomButton].setBorder(BorderFactory.createEmptyBorder());
				});
				timer2.start();
				timer2.setRepeats(false);


			int randomButton2 = (int) (Math.random() * (8 - 0 + 1) + 0);
			placeHolder[1] = randomButton2;
				Timer timer3 = new Timer(2350, e -> { 
					buttonChoices[randomButton2].setBorder(BorderFactory.createLineBorder(Color.BLUE, 3));
				});
				timer3.start();
				timer3.setRepeats(false);

				Timer timer4 = new Timer(3350, e -> { 
					buttonChoices[randomButton2].setBorder(BorderFactory.createEmptyBorder());
				});
				timer4.start();
				timer4.setRepeats(false);
									

			int randomButton3 = (int) (Math.random() * (8 - 0 + 1) + 0);
			placeHolder[2] = randomButton3;
				Timer timer5 = new Timer(3700, e -> { 
					buttonChoices[randomButton3].setBorder(BorderFactory.createLineBorder(Color.BLUE, 3));
				});
				timer5.start();
				timer5.setRepeats(false);

				Timer timer6 = new Timer(4700, e -> { 
					buttonChoices[randomButton3].setBorder(BorderFactory.createEmptyBorder());
				});
				timer6.start();
				timer6.setRepeats(false);
		}
	}

	public static void setWinGame (boolean value) {
		winGame = value;
	}

	public static boolean getWinGame () {
		return winGame;
	}

	public JPanel getPanel() {
		return mainPanel;
	}
	public static void main(String[] args) {
    	MiniGame2 miniGame2 = new MiniGame2("Minigame 2", 500, 500);
		JFrame frame = new JFrame("Minigame 2");
		frame.setSize(500, 500);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		frame.setLayout(new GridBagLayout());
	    frame.add(miniGame2.getPanel());

    	frame.setVisible(true);   
	 }
}