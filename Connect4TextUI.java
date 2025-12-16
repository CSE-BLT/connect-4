// Author - Gabriel Holmes
// Text-based Connect 4 game UI

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

public class Connect4TextUI extends JPanel {
    private JTextArea display;
    private JTextField input;
    private GameState state;
    private boolean vsComputer = false;
    private final File saveFile = new File("connect4_save.txt");
    private final CardLayout parentLayout;
    private final JPanel parentPanel;
    private int setupStep = 0;

    public Connect4TextUI(CardLayout layout, JPanel parent) {
        this.parentLayout = layout;
        this.parentPanel = parent;
        setLayout(new BorderLayout());
        setupComponents();
        printIntro();
        promptMode();
    }

    private void setupComponents() {
        display = new JTextArea();
        display.setEditable(false);
        display.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        display.setBackground(new Color(12, 12, 12));
        display.setForeground(new Color(200, 200, 200));
        display.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(display);
        add(scroll, BorderLayout.CENTER);

        input = new JTextField();
        input.setBackground(new Color(30, 30, 30));
        input.setForeground(new Color(230, 230, 230));
        input.setPreferredSize(new Dimension(0, 40));
        input.setMargin(new Insets(5, 10, 5, 10));
        input.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        input.setCaretColor(Color.white);

        input.addActionListener(e -> {
            String line = input.getText().trim();
            input.setText("");
            if (!line.isEmpty()) {
                display.append("> " + line + "\n");
                display.setCaretPosition(display.getDocument().getLength());
                setup(line.toLowerCase());
            }
        });

        add(input, BorderLayout.SOUTH);
    }

    private void printIntro() {
        display.append("Welcome to Connect 4\n");
        display.setCaretPosition(display.getDocument().getLength());
    }

    private void promptMode() {
        display.append("Choose mode:\n1) Multiplayer\n2) Play Against Computer\n3) Load Saved Game\nEnter 1, 2 or 3:\n");
        display.setCaretPosition(display.getDocument().getLength());
    }

    private void promptDifficulty() {
        display.append("Select difficulty:\n0) Beginner\n1) Intermediate\n2) Expert\nEnter 0, 1 or 2:\n");
        display.setCaretPosition(display.getDocument().getLength());
    }

    private void promptColor() {
        display.append("Choose your color (r for red, y for yellow):\n");
        display.setCaretPosition(display.getDocument().getLength());
    }

    private void promptMove() {
        displayTurn();
        display.append("Enter column number (1 to " + state.getPieces().length + "), or 'undo', 'restart', 'save', 'exit':\n");
        display.setCaretPosition(display.getDocument().getLength());
    }

    private void displayTurn() {
        boolean current = state.getRedsTurn();
        if (current == true) {
            display.append("It's Red's turn.\n");
            display.setCaretPosition(display.getDocument().getLength());
        } else {
            display.append("It's Yellow's turn.\n");
            display.setCaretPosition(display.getDocument().getLength());
        }
    }

    private void printBoard() {
        Cell[][] board = state.getPieces();
        for (int row = board[0].length - 1; row >= 0; row--) {
            for (int col = 0; col < board.length; col++) {
                char c = board[col][row].getColor();
                if(c == 'o') {
                    display.append("[ ]");
                }
                else {
                    display.append("[" + c + "]");
                }
            }
            display.append("\n");
        }
        display.setCaretPosition(display.getDocument().getLength());
    }

    private void handleGameInput(String line) {
        if (line.equals("undo") && !state.findLuck()) {
            state.undo();
            printBoard();
            promptMove();
        } else if (line.equals("restart") && !state.findLuck()) {
            state.restart();
            printBoard();
            promptMove();
        } else if (line.equals("save") && !state.findLuck()) {
            state.saveToTextFile(saveFile.getName());
            display.setText("Game saved.\n");
            setupStep = 0;
            printIntro();
            promptMode();
            parentLayout.show(parentPanel, "MainMenu");
        } else if (line.equals("exit") && !state.findLuck()) {
            // Reset the internal state so the game is ready if they come back
            display.setText("");
            setupStep = 0;
            printIntro();
            promptMode();
            
            // Switch back to the main menu
            // CHECK THIS STRING: Make sure "MainMenu" matches your main class configuration
            parentLayout.show(parentPanel, "MainMenu");
        } else if(line.equals("claim") && state.findLuck()) {
            state.setLucky();

            if(state.findLuck()) {
                printBoard();
                display.append("ANOTHER LUCKY COIN HAS APPEARED!\n");
                display.append("Type 'claim' to claim the coin, or 'reject' to leave the coin.\n");
            }
            else if(!state.getGameOver()){
                int aiCol = state.getAI().chooseMove();
                state.move(aiCol + 1, null, display);
                printBoard();
                if(!state.getGameOver()) {
                    promptMove();
                } else if (state.getRedWins()) {
                    display.append("RED WINS!\n");
                    display.append("Type 'restart' to play again or 'exit' to quit.\n");
                } else if (state.getYellowWins()) {
                    display.append("YELLOW WINS!\n");
                    display.append("Type 'restart' to play again or 'exit' to quit.\n");
                } else if (state.getGameOver()) {
                    display.append("It's a tie!\n");
                    display.append("Type 'restart' to play again or 'exit' to quit.\n");
                }
            }
            else {
                printBoard();
                if (state.getRedWins()) {
                    display.append("RED WINS!\n");
                    display.append("Type 'restart' to play again or 'exit' to quit.\n");
                } else if (state.getYellowWins()) {
                    display.append("YELLOW WINS!\n");
                    display.append("Type 'restart' to play again or 'exit' to quit.\n");
                }
            }
        }else if(line.equals("reject") && state.findLuck()) {
            state.rejectLucky();

            if(state.findLuck()) {
                printBoard();
                display.append("ANOTHER LUCKY COIN HAS APPEARED!\n");
                display.append("Type 'claim' to claim the coin, or 'reject' to leave the coin.\n");
            }
            else {
                int aiCol = state.getAI().chooseMove();
                state.move(aiCol + 1, null, display);
                printBoard();
                if(!state.getGameOver()) {
                    promptMove();
                } else if (state.getRedWins()) {
                    display.append("RED WINS!\n");
                    display.append("Type 'restart' to play again or 'exit' to quit.\n");
                } else if (state.getYellowWins()) {
                    display.append("YELLOW WINS!\n");
                    display.append("Type 'restart' to play again or 'exit' to quit.\n");
                } else if (state.getGameOver()) {
                    display.append("It's a tie!\n");
                    display.append("Type 'restart' to play again or 'exit' to quit.\n");
                }
            }
        }else if(!state.findLuck()) {
            try {
                int col = Integer.parseInt(line);
                if (col < 1 || col > state.getPieces().length) {
                    display.append("Invalid column. Try again.\n");
                } else {
                    state.move(col, null, display);
                    printBoard();
                    if (state.getError() != null) {
                        display.append("Error: " + state.getError() + "\n");
                    } else if (state.findLuck()) {
                        display.append("A LUCKY COIN HAS APPEARED!\n");
                        display.append("Type 'claim' to claim the coin, or 'reject' to leave the coin.\n");
                    } else if (state.getRedWins()) {
                        display.append("RED WINS!\n");
                        display.append("Type 'restart' to play again or 'exit' to quit.\n");
                    } else if (state.getYellowWins()) {
                        display.append("YELLOW WINS!\n");
                        display.append("Type 'restart' to play again or 'exit' to quit.\n");
                    } else if (state.getGameOver()) {
                        display.append("It's a tie!\n");
                        display.append("Type 'restart' to play again or 'exit' to quit.\n");
                    }
                }
            } catch (NumberFormatException e) {
                display.append("Invalid input. Enter a column number or command.\n");
            }
            
            // Only prompt for move if game is not over
            if (!state.getGameOver() && !state.findLuck()) {
                promptMove();
            }
        } else {
            printBoard();
            display.append("Invalid input. Please type 'claim' to claim the coin, or 'reject' to leave the coin.\n");
        }
    }

    private void setup(String line) {
        if (setupStep == 0) {
            // Mode selection
            if (line.equals("1")) {
                vsComputer = false;
                setupStep = 3; // Multiplayer color selection
                promptColor();
            } else if (line.equals("2")) {
                vsComputer = true;
                setupStep = 1; // Difficulty selection
                promptDifficulty();
            } else if (line.equals("3")) {
                if (saveFile.exists()) {
                    GameState loaded = GameState.loadFromTextFile(saveFile.getName());
                    if (loaded != null) {
                        state = loaded;
                        vsComputer = true;
                        setupStep = 4;
                        printBoard();
                        promptMove();
                    } else {
                        display.append("Failed to load saved game.\n");
                        promptMode();
                    }
                } else {
                    display.append("No saved game found.\n");
                    promptMode();
                }
            } else {
                display.append("Invalid choice. Enter 1, 2, or 3.\n");
            }

        } else if (setupStep == 1) {
            if (line.equals("0") || line.equals("1") || line.equals("2")) {
                int diff = Integer.parseInt(line);
                state = new GameState(diff, true);
                state.setRedPlayer(true); // Human is red by default
                setupStep = 4;
                printBoard();
                promptMove();
            } else {
                display.append("Invalid difficulty. Enter 0, 1, or 2.\n");
            }

        } else if (setupStep == 3) {
            if (line.equals("r") || line.equals("y")) {
                boolean redIsFirst = line.equals("r");
                state = new GameState(0); // Multiplayer mode
                state.setRedPlayer(redIsFirst);
                setupStep = 4;
                printBoard();
                promptMove();
            } else {
                display.append("Invalid color. Enter 'r' or 'y'.\n");
            }

        } else if (setupStep == 4) {
            handleGameInput(line);
        }
    }
}
