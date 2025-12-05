// Author - Gabriel Holmes
//This is an Updated Connect4UI that is a more polished and clean game with easy to 
//use buttons, interactions, and overall supports all the UI actions we need.

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import javax.swing.*;

public class Connect4UI {

	private static int gameDifficulty;
	private static GameState state;
	private static BoardDrawing board;
	private static JPanel buttons = new JPanel();
	private static JPanel gamePanel = new JPanel(new BorderLayout());
	private static Font buttonFont = new Font("Segoe UI", Font.PLAIN, 24);
	private static CardLayout cardLayout = new CardLayout();
	private static JPanel mainPanel = new JPanel(cardLayout);

	public static void main(String[] args) {

		// Some fonts 
		Font titleFont = new Font("Segoe UI", Font.BOLD, 72);
		Font largeLabelFont = new Font("Segoe UI", Font.BOLD, 48);

		// Open Game
		JFrame frame = new JFrame("CONNECT 4");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		// Home Screen Screen Builder
		JPanel homeScreenPanel = new JPanel(new BorderLayout(0, 30));
		homeScreenPanel.setBackground(new Color(245, 245, 245));

		JLabel titleLabel = new JLabel("Connect 4", SwingConstants.CENTER);
		titleLabel.setFont(titleFont);
		titleLabel.setForeground(new Color(60, 60, 60));
		homeScreenPanel.add(titleLabel, BorderLayout.CENTER);

		JButton playButton = specialButton("Play", buttonFont);
		JButton textButton = specialButton("Play Text-Based", buttonFont);
		JPanel buttonWrapper = new JPanel();
		buttonWrapper.setBackground(new Color(245, 245, 245));
		buttonWrapper.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
		buttonWrapper.add(playButton);
		buttonWrapper.add(textButton);
		homeScreenPanel.add(buttonWrapper, BorderLayout.SOUTH);

		// Mode Select Screen Builder
		JPanel modeSelectPanel = new JPanel(new GridBagLayout());
		modeSelectPanel.setBackground(new Color(250, 250, 250));
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridwidth = GridBagConstraints.REMAINDER;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(20, 40, 20, 40);
		JButton multiplayerButton = specialButton("Multiplayer", buttonFont);
		JButton computerButton = specialButton("Play Against Computer", buttonFont);
		JButton loadButton = specialButton("Load Saved Game", buttonFont);
		File saveFile = new File("connect4_save.txt");
		if (!saveFile.exists()) {
			loadButton.setEnabled(false);
		}

		modeSelectPanel.add(multiplayerButton, gbc);
		modeSelectPanel.add(computerButton, gbc);
		modeSelectPanel.add(loadButton, gbc);

		// Difficulty Select Screen Builder
		JPanel difficultyPanel = new JPanel(new GridBagLayout());
		difficultyPanel.setBackground(new Color(240, 240, 240));
		GridBagConstraints gbcDiff = new GridBagConstraints();
		gbcDiff.gridwidth = GridBagConstraints.REMAINDER;
		gbcDiff.fill = GridBagConstraints.HORIZONTAL;
		gbcDiff.insets = new Insets(20, 40, 20, 40);
		JLabel difficultyLabel = new JLabel("Select Difficulty", SwingConstants.CENTER);
		difficultyLabel.setFont(largeLabelFont);
		difficultyLabel.setForeground(new Color(50, 50, 50));
		difficultyPanel.add(difficultyLabel, gbcDiff);
		JButton beginnerButton = specialButton("Beginner", buttonFont);
		JButton intermediateButton = specialButton("Intermediate", buttonFont);
		JButton expertButton = specialButton("Expert", buttonFont);
		difficultyPanel.add(beginnerButton, gbcDiff);
		difficultyPanel.add(intermediateButton, gbcDiff);
		difficultyPanel.add(expertButton, gbcDiff);

		// Color Select Screen Builder
		JPanel colorSelectPanel = new JPanel();
		colorSelectPanel.setLayout(new BoxLayout(colorSelectPanel, BoxLayout.Y_AXIS));
		colorSelectPanel.setBackground(new Color(240, 240, 240));
		JLabel colorJLabel = new JLabel("Choose Your Color", SwingConstants.CENTER);
		colorJLabel.setFont(largeLabelFont);
		colorJLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		colorJLabel.setForeground(new Color(50, 50, 50));
		JPanel colors = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20));
		colors.setBackground(new Color(240, 240, 240));
		JButton redButton = new JButton("RED");
		redButton.setFont(buttonFont);
		redButton.setFocusPainted(false);
		redButton.setBackground(new Color(255, 128, 128));
		redButton.setForeground(new Color(40, 40, 40));
		redButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
		redButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
		JButton yellowButton = new JButton("YELLOW");
		yellowButton.setFont(buttonFont);
		yellowButton.setFocusPainted(false);
		yellowButton.setBackground(new Color(255, 255, 51));
		yellowButton.setForeground(new Color(40, 40, 40));
		yellowButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
		yellowButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
		colors.add(redButton);
		colors.add(yellowButton);
		colorSelectPanel.add(Box.createVerticalStrut(40));
		colorSelectPanel.add(colorJLabel);
		colorSelectPanel.add(Box.createVerticalStrut(30));
		colorSelectPanel.add(colors);
		colorSelectPanel.add(Box.createVerticalStrut(40));

		// Game Panel
		gamePanel.add(buttons, BorderLayout.SOUTH);

		// Button Actions
		playButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				cardLayout.show(mainPanel, "MODE_SELECT");
			}
		});

		textButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				cardLayout.show(mainPanel, "TEXT_TERMINAL");
			}
		});

		// Play multiplayer vs play against a computer buttons
		multiplayerButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				gameDifficulty = 0;
				state = new GameState(gameDifficulty);
				board = new BoardDrawing(state);

				setupGameButtons();
				cardLayout.show(mainPanel, "COLOR_SELECT");
			}
		});

		computerButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				cardLayout.show(mainPanel, "DIFFICULTY_SELECT");
			}
		});

		// Game save button
		loadButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				GameState loaded = GameState.loadFromTextFile("connect4_save.txt");
				if (loaded != null) {
					state = loaded;
					board = new BoardDrawing(state);
					int cols = state.getPieces().length;
					int rows = state.getPieces()[0].length;
					int width = 200 + cols * 50;
					int height = 200 + rows * 50;
					if(loaded.getDifficulty() == 2) {
						width = 200 + cols * 40;
						height = 200 + rows * 40;
					}
					Dimension game = frame.getSize();
					frame.setSize(Math.max(Math.max(width, 750), (int)game.getWidth()), Math.max(Math.max(height, 550), (int)game.getHeight()));

					setupGameButtons();
					cardLayout.show(mainPanel, "GAME");
				} else {
					JOptionPane.showMessageDialog(null, "No saved game found or failed to load.");
				}
			}
		});

		// All 3 difficulty Buttons
		beginnerButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				gameDifficulty = 0;
				state = new GameState(gameDifficulty, true); 
				board = new BoardDrawing(state);
				int cols = state.getPieces().length;
				int rows = state.getPieces()[0].length;
				int width = 200 + cols * 50;
				int height = 200 + rows * 50;
				
				Dimension game = frame.getSize();
				frame.setSize(Math.max(Math.max(width, 750), (int)game.getWidth()), Math.max(Math.max(height, 550), (int)game.getHeight()));

				setupGameButtons();
				cardLayout.show(mainPanel, "GAME");
			}
		});

		intermediateButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				gameDifficulty = 1;
				state = new GameState(gameDifficulty, true); 
				board = new BoardDrawing(state);
				int cols = state.getPieces().length;
				int rows = state.getPieces()[0].length;
				int width = 200 + cols * 50;
				int height = 200 + rows * 50;
				
				Dimension game = frame.getSize();
				frame.setSize(Math.max(Math.max(width, 750), (int)game.getWidth()), Math.max(Math.max(height, 550), (int)game.getHeight()));

				setupGameButtons();
				cardLayout.show(mainPanel, "GAME");
			}
		});

		expertButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				gameDifficulty = 2;
				state = new GameState(gameDifficulty, true); 
				board = new BoardDrawing(state);
				int cols = state.getPieces().length;
				int rows = state.getPieces()[0].length;
				int width = 200 + cols * 40;
				int height = 200 + rows * 40;
				
				Dimension game = frame.getSize();
				frame.setSize(Math.max(Math.max(width, 750), (int)game.getWidth()), Math.max(Math.max(height, 550), (int)game.getHeight()));

				setupGameButtons();
				cardLayout.show(mainPanel, "GAME");
			}
		});

		// Choose Color Buttons
		redButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				state.setRedPlayer(true);
				cardLayout.show(mainPanel, "GAME");
			}
		});

		yellowButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				state.setRedPlayer(false);
				cardLayout.show(mainPanel, "GAME");
			}
		});

		// Add panels to main
		mainPanel.add(homeScreenPanel, "HOME");
		mainPanel.add(modeSelectPanel, "MODE_SELECT");
		mainPanel.add(difficultyPanel, "DIFFICULTY_SELECT");
		mainPanel.add(colorSelectPanel, "COLOR_SELECT");
		mainPanel.add(gamePanel, "GAME");
		
		Connect4TextUI terminal = new Connect4TextUI(cardLayout, mainPanel);
		mainPanel.add(terminal, "TEXT_TERMINAL");

		frame.add(mainPanel);
		frame.setSize(750, 550);
		frame.setVisible(true);
	}

	// This method now dynamically builds the game buttons
	// it used to just make each button 1-7, but this adapts with the difficulty.
	private static void setupGameButtons() {
	    buttons.removeAll();

	    JButton buttonUndo = specialButton("Undo", buttonFont);
	    buttonUndo.addActionListener(e -> {
	        state.undo();
			if(state.computerMode)
				state.undo();
	        board.repaint();
	    });

	    JButton buttonRestart = specialButton("Restart", buttonFont);
	    buttonRestart.addActionListener(e -> {
	        state.restart();
	        board.repaint();
	    });

	    JButton buttonSave = specialButton("Save & Exit", buttonFont);
	    buttonSave.addActionListener(e -> {
	        state.saveToTextFile("connect4_save.txt");
	        cardLayout.show(mainPanel, "HOME");
	    });

	    
	    // ************* TO BE IMPLEMENTED: LUCKY COIN ********************
	 // ************* TO BE IMPLEMENTED: LUCKY COIN ********************
	 // ************* TO BE IMPLEMENTED: LUCKY COIN ********************
	 // ************* TO BE IMPLEMENTED: LUCKY COIN  ********************
	    
//	    JButton buttonAcceptLucky = specialButton("Accept Lucky Coin", buttonFont);
//	    buttonAcceptLucky.addActionListener(e -> {
//	        if (state.acceptLuckyCoin()) {
//	            board.repaint();
//	        }
//	    });
//
//	    JButton buttonRejectLucky = specialButton("Reject Lucky Coin", buttonFont);
//	    buttonRejectLucky.addActionListener(e -> {
//	        state.rejectLuckyCoin();
//	        board.repaint();
//	    });

	    buttons.add(buttonUndo);
	    buttons.add(buttonRestart);
	    buttons.add(buttonSave);
//	    buttons.add(buttonAcceptLucky);
//	    buttons.add(buttonRejectLucky);

	    buttons.revalidate();
	    buttons.repaint();

	    gamePanel.removeAll();
	    gamePanel.add(board, BorderLayout.CENTER);
	    gamePanel.add(buttons, BorderLayout.SOUTH);
	    gamePanel.revalidate();
	    gamePanel.repaint();
	}

	
	//my cool button
	private static JButton specialButton(String text, Font font) {
		JButton button = new JButton(text);
		button.setFont(font);
		button.setFocusPainted(false);
		button.setBackground(new Color(115, 153, 255));
		button.setForeground(new Color(40, 40, 40));
		button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));
		return button;
	}
}
