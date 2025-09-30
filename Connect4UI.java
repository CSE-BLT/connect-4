import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Connect4UI {
	public static void main(String[] args) {
		JFrame frame = new JFrame("CONNECT 4");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		final CardLayout cardLayout = new CardLayout();
		final JPanel mainPanel = new JPanel(cardLayout);
		JPanel homeScreenPanel = new JPanel(new BorderLayout(0, 50));
		JLabel titleLabel = new JLabel("Connect 4", SwingConstants.CENTER);
		titleLabel.setFont(new Font("Serif", Font.BOLD, 96));
		homeScreenPanel.add(titleLabel, BorderLayout.CENTER);

		JPanel playButtonWrapper = new JPanel();
		JButton playButton = new JButton("Play");
		playButton.setFont(new Font("SansSerif", Font.BOLD, 30));
		playButtonWrapper.add(playButton);
		homeScreenPanel.add(playButtonWrapper, BorderLayout.SOUTH);

		// --- 2. Mode Select Panel ---
		JPanel modeSelectPanel = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridwidth = GridBagConstraints.REMAINDER;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(10, 10, 10, 10); 

		JButton multiplayerButton = new JButton("Multiplayer");
		multiplayerButton.setFont(new Font("SansSerif", Font.BOLD, 24));

		JButton computerButton = new JButton("Play Against Computer");
		computerButton.setFont(new Font("SansSerif", Font.BOLD, 24));
		computerButton.setEnabled(false); 

		modeSelectPanel.add(multiplayerButton, gbc);
		modeSelectPanel.add(computerButton, gbc);

		JPanel gamePanel = new JPanel(new BorderLayout());
		final GameState state = new GameState();
		final BoardDrawing board = new BoardDrawing(state);

		JButton button1 = new JButton("1");
		button1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				state.move(1);
				board.repaint();
			}
		});

		JButton button2 = new JButton("2");
		button2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				state.move(2);
				board.repaint();
			}
		});

		JButton button3 = new JButton("3");
		button3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				state.move(3);
				board.repaint();
			}
		});

		JButton button4 = new JButton("4");
		button4.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				state.move(4);
				board.repaint();
			}
		});

		JButton button5 = new JButton("5");
		button5.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				state.move(5);
				board.repaint();
			}
		});

		JButton button6 = new JButton("6");
		button6.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				state.move(6);
				board.repaint();
			}
		});

		JButton button7 = new JButton("7");
		button7.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				state.move(7);
				board.repaint();
			}
		});

		JButton buttonUndo = new JButton("Undo");
		buttonUndo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				state.undo();
				board.repaint();
			}
		});

		JButton buttonRestart = new JButton("Restart");
		buttonRestart.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				state.restart();
				board.repaint();
			}
		});

		JPanel buttons = new JPanel();
		buttons.add(button1);
		buttons.add(button2);
		buttons.add(button3);
		buttons.add(button4);
		buttons.add(button5);
		buttons.add(button6);
		buttons.add(button7);
		buttons.add(buttonUndo);
		buttons.add(buttonRestart);

		gamePanel.add(board, BorderLayout.CENTER);
		gamePanel.add(buttons, BorderLayout.SOUTH);

		mainPanel.add(homeScreenPanel, "HOME");
		mainPanel.add(modeSelectPanel, "MODE_SELECT");
		mainPanel.add(gamePanel, "GAME");

		playButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cardLayout.show(mainPanel, "MODE_SELECT");
			}
		});

		multiplayerButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cardLayout.show(mainPanel, "GAME");
			}
		});

		frame.add(mainPanel);
		frame.setSize(750, 550);
		frame.setVisible(true);
	}
}
