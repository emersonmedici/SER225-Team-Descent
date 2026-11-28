package Screens;

import javax.swing.*;
import java.awt.*;
import Engine.GameWindow;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import Sound.SoundEffect;
import Sound.SoundManager;
import Level.Player;

public class MiniGame {	
	private JLabel nameLabel, infoLabel, loseLabel, winLabel, keyLabel, blueLabel, yellowLabel, greenLabel, magentaLabel, orangeLabel;
	private JPanel infoPanel, buttonPanel, losePanel, winPanel, submitPanel, mainPanel, keyPanel, clickCountPanel, clickCountPanel2, clickCountPanel3, clickCountPanel4, clickCountPanel5, clickCountPanel6;
	private JButton button1, button2, button3, button4, button5, button6, close;
    private static boolean isCorrect;
	private int[] i = {0,0,0,0,0};
	GameWindow miniWindow = GameWindow.getGameWindow();

    public MiniGame(String frameTitle, int frameWidth, int frameHeight) {
		mainPanel = new JPanel();
		mainPanel.setLayout(new GridBagLayout());
		buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));

		keyPanel = new JPanel();
        keyPanel.setLayout(new BoxLayout(keyPanel, BoxLayout.X_AXIS));
        keyPanel.setOpaque(true);
        keyPanel.setBackground(Color.WHITE);

		submitPanel = new JPanel();    

		GridBagConstraints j = new GridBagConstraints();
		j.gridx = 0;
		j.gridy = 0;
		j.anchor = GridBagConstraints.CENTER;

		GridBagConstraints k = new GridBagConstraints();
		k.gridx = 0;
		k.gridy = 1;
		k.anchor = GridBagConstraints.CENTER;
		k.insets = new Insets(15,0,0,0);
		
		GridBagConstraints l = new GridBagConstraints();
		l.gridx = 0;
		l.gridy = 2;
		l.anchor = GridBagConstraints.CENTER;
	
		GridBagConstraints m = new GridBagConstraints();
		m.gridx = 0;
		m.gridy = 3;
		m.anchor = GridBagConstraints.CENTER;
		
        // Create buttons
		button1 = new JButton ("1");
		button1.setBackground(Color.BLUE);
		button1.setOpaque(true);
		button1.setBorderPainted(false);
		
		button2 = new JButton ("2");
		button2.setBackground(Color.BLUE);
		button2.setOpaque(true);
		button2.setBorderPainted(false);
		     
		button3 = new JButton ("3");
		button3.setBackground(Color.BLUE);
		button3.setOpaque(true);
		button3.setBorderPainted(false);     
		
		button4 = new JButton ("4");
		button4.setBackground(Color.BLUE);
		button4.setOpaque(true);
		button4.setBorderPainted(false);
		
		button5 = new JButton ("5");
		button5.setBackground(Color.BLUE);
		button5.setOpaque(true);
		button5.setBorderPainted(false);
		
		button6 = new JButton ("Submit!");
		close = new JButton("Close");
		
        button1.setAlignmentX(Component.CENTER_ALIGNMENT);
        button1.setPreferredSize(new Dimension(80, 80));
        button1.setMaximumSize(new Dimension(80, 80));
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
       
       
        // labels for the keys
        nameLabel = new JLabel("Color Match:", SwingConstants.CENTER);
		nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		infoLabel = new JLabel("Match the buttons to their corresponding color in the key below!");
		infoPanel = new JPanel(); 
		infoPanel.setBackground(Color.WHITE);       
		infoPanel.setLayout(new GridBagLayout());
		infoPanel.add(nameLabel, l);
		infoPanel.add(infoLabel, m);

		keyLabel = new JLabel("Key:", SwingConstants.CENTER);
        keyLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
        
        blueLabel = new JLabel("1", SwingConstants.CENTER);
        blueLabel.setForeground(Color.WHITE);
        blueLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

        yellowLabel = new JLabel("2", SwingConstants.CENTER);
        yellowLabel.setForeground(Color.WHITE);
        yellowLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        greenLabel = new JLabel("3", SwingConstants.CENTER);
        greenLabel.setForeground(Color.WHITE);
        greenLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		magentaLabel = new JLabel("4", SwingConstants.CENTER);
        magentaLabel.setForeground(Color.WHITE);
        magentaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        orangeLabel = new JLabel("5", SwingConstants.CENTER);
        orangeLabel.setForeground(Color.WHITE);
        orangeLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

        // background color for keys
    	clickCountPanel6 = new JPanel();
    	clickCountPanel6.setBackground(Color.WHITE);
        clickCountPanel6.setMaximumSize(new Dimension(60, 40));        
        clickCountPanel6.add(keyLabel);
         
        clickCountPanel = new JPanel();
		clickCountPanel.setBackground(Color.BLUE);
        clickCountPanel.setMaximumSize(new Dimension(60, 40));
        clickCountPanel.add(blueLabel);

        clickCountPanel2 = new JPanel();
		clickCountPanel2.setBackground(Color.YELLOW);
        clickCountPanel2.setMaximumSize(new Dimension(60, 40));
        clickCountPanel2.add(yellowLabel);

        clickCountPanel3 = new JPanel();
		clickCountPanel3.setBackground(Color.GREEN);
        clickCountPanel3.setMaximumSize(new Dimension(60, 40));
        clickCountPanel3.add(greenLabel);

        clickCountPanel4 = new JPanel();
		clickCountPanel4.setBackground(Color.MAGENTA);
        clickCountPanel4.setMaximumSize(new Dimension(60, 40));
        clickCountPanel4.add(magentaLabel);

        clickCountPanel5 = new JPanel();
		clickCountPanel5.setBackground(Color.ORANGE);
        clickCountPanel5.setMaximumSize(new Dimension(60, 40));
        clickCountPanel5.add(orangeLabel);

		keyPanel.add(clickCountPanel6);
		keyPanel.add(clickCountPanel);
		keyPanel.add(clickCountPanel2);
		keyPanel.add(clickCountPanel3);
		keyPanel.add(clickCountPanel4);
		keyPanel.add(clickCountPanel5);
	
		buttonPanel.add(button1);
		buttonPanel.add(button2);
		buttonPanel.add(button3);
		buttonPanel.add(button4);
		buttonPanel.add(button5);
		submitPanel.add(close);
		submitPanel.add(button6);

		mainPanel.add(infoPanel, j);
		mainPanel.add(keyPanel, k);
		mainPanel.add(buttonPanel, l);
		mainPanel.add(submitPanel, m);

		addButtonListener(button1);
        addButtonListener(button2);
        addButtonListener(button3);
        addButtonListener(button4);
        addButtonListener(button5); 
        addButtonListener(button6); 
		addButtonListener(close);
    }

    private void addButtonListener(JButton button) {
        button.addActionListener(new ActionListener() {
            //@Override
			Player player;
            public void actionPerformed(ActionEvent e) {
				if (button == button6) {
					checkCorrect();
				} else if (button == close){ //|| player.getHealth() == 0){
					miniWindow.minigameCloser(mainPanel);
				} else {
					changeBackgroundColor(button);
					mainPanel.revalidate();
					mainPanel.repaint();
				}
            }
        });
    }

	private void checkCorrect(){ 
		int correct = 0;
		
		GridBagConstraints k = new GridBagConstraints();
		k.gridx = 0;
		k.gridy = 4;
		k.anchor = GridBagConstraints.CENTER;

			if (button1.getBackground() == Color.BLUE){
				correct++;
			} 
			if (button2.getBackground() == Color.YELLOW){
				correct++;
			}
			if (button3.getBackground() == Color.GREEN){
				correct++;
			} 
			if (button4.getBackground() == Color.MAGENTA){
				correct++;
			}	
			if (button5.getBackground() == Color.ORANGE){
				correct++;
			} 
			
			if (correct == 5) {
				setIsCorrect(true);
			} else {
				setIsCorrect(false);
			}
			
			if (isCorrect == true) {
				SoundManager.play(SoundEffect.PUZZLE_COMPLETE);
				winPanel = new JPanel();  
				winLabel = new JLabel("You win! Congrats", SwingConstants.CENTER);
				winLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
				winPanel.add(winLabel);
				

				Timer timer = new Timer(100, e -> { 
					mainPanel.removeAll();
					mainPanel.add(winPanel);

					mainPanel.revalidate();
					mainPanel.repaint();
				});
				timer.start();
				timer.setRepeats(false);

				Timer timer2 = new Timer(1000, e -> { 
					miniWindow.minigameCloser(mainPanel);
				});
				timer2.start();
				timer2.setRepeats(false);
			} else {
				losePanel = new JPanel(); 
				losePanel.setLayout(new BoxLayout(losePanel, BoxLayout.X_AXIS));
				loseLabel = new JLabel("You lost, try again!", SwingConstants.CENTER);
				loseLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
				losePanel.add(loseLabel);
				mainPanel.add(losePanel, k);
				mainPanel.revalidate();
				mainPanel.repaint();
			}
			
			if (correct == 5) {
				setIsCorrect(true);
			} else {
				setIsCorrect(false);
			}
	}

	public static void setIsCorrect (boolean value) {
		isCorrect = value;
	}

	public static boolean getIsCorrect() {
		return isCorrect;
	}

    private void changeBackgroundColor(JButton button) {
		Color[] colorChoices = {Color.MAGENTA, Color.GREEN, Color.ORANGE, Color.YELLOW, Color.BLUE};

		if (button == button1) {
			button1.setBackground(colorChoices[i[0]]);
			i[0]++;

			if (i[0] == 5) {
				i[0] = 0;
			}
		}

		if (button == button2) {
			button2.setBackground(colorChoices[i[1]]);
			i[1]++;

			if (i[1] == 5) {
				i[1] = 0;
			}			
		}

		if (button == button3) {
			button3.setBackground(colorChoices[i[2]]);
			i[2]++;

			if (i[2] == 5) {
				i[2] = 0;
			}
		}

		if (button == button4) {
			button4.setBackground(colorChoices[i[3]]);
			i[3]++;
			
			if (i[3] == 5) {
				i[3] = 0;
			}
		}

		if (button == button5) {
			button5.setBackground(colorChoices[i[4]]);
			i[4]++;
			
			if (i[4] == 5) {
				i[4] = 0;
			}
		}
    }		

	public JPanel getPanel() {
		return mainPanel;
	}
    public static void main(String[] args) {
		MiniGame miniGame = new MiniGame("Minigame 1", 500, 500);
		JFrame frame = new JFrame("Minigame 1");
		frame.setSize(500, 500);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		frame.setLayout(new GridBagLayout());
	    frame.add(miniGame.getPanel());

    	frame.setVisible(true);
	}
}
