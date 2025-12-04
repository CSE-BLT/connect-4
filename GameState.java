import java.awt.Point;
import java.util.HashSet;
import java.util.Random;
import java.util.Stack;

import javax.swing.JOptionPane;
import javax.swing.JTextArea;

import java.io.*;

public class GameState {
		
    private Cell[][] pieces;
    private Stack<Point> moves;
    private String error;
    private boolean gameOver;
    private boolean redWins;
    private boolean yellowWins;
    private boolean redsTurn;
    private int difficulty;
    private int maxLuck;
    private int xCell = 0;
    private int yCell = 0;

    private int redWinCount = 0;
    private int yellowWinCount = 0;

    private Point luckyCoin = null;
    private boolean luckyActive = false;
    private BoardDrawing board;
    private JTextArea text;
    private Stack<Point> luckyMoves;
    private Stack<Point> possibleLuckyMoves;
    private boolean foundLucky;
    private HashSet<Integer> luckyIndexes = new HashSet<Integer>();

    private boolean player1Turn = true;
    private boolean player1Red;
    public boolean computerMode = false;
    private ComputerAI ai = null;

    //
    //
    //******************	Constructors	******************
    //
    //
    public GameState(int difficulty) {
        this.difficulty = difficulty;
        switch (difficulty) {
    case 0:
        xCell = 7;
        yCell = 6;
        maxLuck = 3;
        break;
    case 1:
        xCell = 14;
        yCell = 12;
        maxLuck = 7;
        break;
    case 2:
        xCell = 21;
        yCell = 18;
        maxLuck = 11;
        break;
}

        pieces = new Cell[xCell][yCell];
        for (int i = 0; i < xCell; i++) {
            for (int j = 0; j < yCell; j++) {
                pieces[i][j] = new Cell();
            }
        }
        gameOver = false;
        redWins = false;
        yellowWins = false;
        redsTurn = true;
        player1Red = true;

        moves = new Stack<>();
        luckyMoves = new Stack<>();
        possibleLuckyMoves = new Stack<>();

        while (luckyIndexes.size() != maxLuck) {
			int index = (int) (Math.random() * (pieces.length * pieces[0].length));
			luckyIndexes.add(index);
		}
    }

    public GameState(int difficulty, boolean vsComputer) {
        this(difficulty);
        computerMode = vsComputer;
        if (vsComputer) {
            ai = new ComputerAI(this, difficulty);
        }
    }
    public GameState() {
        this(0);
    }
    
    //
    //
    //******************	Getter and Setter Methods	******************
    //
    //
	public Cell[][] getPieces() {
		return pieces;
	}

	public Stack<Point> getMoves() {
		return moves;
	}

	public String getError() {
		return error;
	}

	public boolean getRedWins() {
		return redWins;
	}

	public boolean getYellowWins() {
		return yellowWins;
	}

	public boolean getRedsTurn() {
		return redsTurn;
	}

	public boolean getGameOver() {
		return gameOver;
	}
	public int getRedWinCount() {
		return redWinCount; 
		}
	public int getYellowWinCount() 
	{ return yellowWinCount;
	}
	public ComputerAI getAI() {
	    return ai;
	}
    public boolean findLuck() {
        return foundLucky;
    }
    public int getDifficulty() {
        return difficulty;
    }


    //
    //
    //******************	Game Logic	******************
    //
    //
    public void move(int col, BoardDrawing board, JTextArea j) {
        this.board = board;
        this.text = j;
        error = null;
        if (gameOver) {
            setErrorMessage();
            return;
        }

        int y = 0;
        while (y < yCell && pieces[col - 1][y].getColor() != 'o') {
            y++;
        }

        if (y == yCell) {
            error = "That column is full.";
            return;
        }

        if (redsTurn) {
            pieces[col - 1][y].becomeRed();
        } else {
            pieces[col - 1][y].becomeYellow();
        }


        moves.push(new Point(col - 1, y));
        checkForWin();
        

        //If the game isnt over, we check for lucky coins
        if(!gameOver) {
            if(player1Turn && computerMode) {
                //if the lucky coin was on the players turn
                int lucky1 = ai.checkLucky(moves.size()-1, luckyIndexes);
                if(lucky1 > -1) {
                    int luckyY = 0;
                    while (luckyY < yCell && pieces[lucky1][luckyY].getColor() != 'o') {
                        luckyY++;
                    }
                    pieces[lucky1][luckyY].becomeLucky();
                    possibleLuckyMoves.push(new Point(lucky1, luckyY));
                    
                    int yesNo = -1;
                    if(board != null) {
                        board.repaint();

                        //Custom pane that pops up!
                        Object[] options = {"Yes", "No"};
                        yesNo = JOptionPane.showOptionDialog(null, 
                            "Would you like to accept the Lucky Coin?", 
                            "A Lucky Coin Has Appeared!!!",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            options,
                            options[0]);
                        
                        //If accepted, make the lucky coin the player's color
                        if(yesNo == 0) {
                            if (player1Red) {
                                pieces[lucky1][luckyY].becomeRed();
                            } else {
                                pieces[lucky1][luckyY].becomeYellow();
                            }

                            moves.push(new Point(lucky1, luckyY));
                            luckyMoves.push(new Point(lucky1, luckyY));
                        } else {
                            pieces[lucky1][luckyY].becomeOpen();
                        }
                    
                        board.repaint();
                    }
                    else {
                        foundLucky = true;
                    }
                }

                //if the lucky coin was on the ai's last turn
                int lucky2 = ai.checkLucky(moves.size(), luckyIndexes);
                if(lucky2 > -1) {
                    int luckyY = 0;
                    while (luckyY < yCell && pieces[lucky2][luckyY].getColor() != 'o') {
                        luckyY++;
                    }
                    pieces[lucky2][luckyY].becomeLucky();
                    possibleLuckyMoves.push(new Point(lucky2, luckyY));

                    int yesNo = -1;
                    if(board != null) {
                        board.repaint();
                        //Custom pane that pops up!
                        Object[] options = {"Yes", "No"};
                        yesNo = JOptionPane.showOptionDialog(null, 
                            "Would you like to accept the Lucky Coin?", 
                            "A Lucky Coin Has Appeared!!!",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            options,
                            options[0]);
                        
                        //If accepted, make the lucky coin the player's color
                        if(yesNo == 0) {
                            if (player1Red) {
                                pieces[lucky2][luckyY].becomeRed();
                            } else {
                                pieces[lucky2][luckyY].becomeYellow();
                            }
                            moves.push(new Point(lucky2, luckyY));
                            luckyMoves.push(new Point(lucky2, luckyY));
                        } else {
                            pieces[lucky2][luckyY].becomeOpen();
                        }

                        board.repaint();
                    }
                    else {
                        foundLucky = true;
                    }
                }
            }
            checkForWin();
        }

        if(!gameOver) {
            redsTurn = !redsTurn;
            player1Turn = !player1Turn;
        }

        // Computers Move
        if (computerMode && !player1Turn && !gameOver) {
            int aiCol = ai.chooseMove();
            move(aiCol + 1, board, text);
        }
    }

    public void setLucky(){
        Point lucky = possibleLuckyMoves.pop();
        if (player1Red) {
            pieces[lucky.x][lucky.y].becomeRed();
        } else {
            pieces[lucky.x][lucky.y].becomeYellow();
        }
        moves.push(lucky);
        luckyMoves.push(lucky);

        if(possibleLuckyMoves.size() == 0) {
            foundLucky = false;
        }

        checkForWin();
    }

    public void rejectLucky() {
        Point lucky = possibleLuckyMoves.pop();
        pieces[lucky.x][lucky.y].becomeOpen();

        if(possibleLuckyMoves.size() == 0) {
            foundLucky = false;
        }
    }

    private void printBoard() {
        for (int row = pieces[0].length - 1; row >= 0; row--) {
            for (int col = 0; col < pieces.length; col++) {
                char c = pieces[col][row].getColor();
                text.append("[" + c + "]");
            }
            text.append("\n");
        }
        text.setCaretPosition(text.getDocument().getLength());
    }

	
    public void undo() {
        error = null;
        if (moves.empty()) {
            setErrorMessage();
        }

        System.out.println(player1Turn + " - " + redsTurn);
        if(player1Turn && computerMode && gameOver) {
            if(luckyMoves.size() > 0) {
                Point lastMove = moves.pop();
                Point luckyMove = luckyMoves.pop();
                boolean noMore = false;

                System.out.println("about to pop!");
                while(lastMove.x == luckyMove.x && lastMove.y == luckyMove.y) {
                    System.out.println("Popped the Lucky one");
                    pieces[lastMove.x][lastMove.y].becomeOpen();
                    lastMove = moves.pop();

                    if(luckyMoves.size()>0) {
                        luckyMove = luckyMoves.pop();
                    }
                    else {
                        noMore = true;
                    }
                }

                moves.push(lastMove);
                if(!noMore) {
                    luckyMoves.push(luckyMove);
                }
            }
            player1Turn = !player1Turn;
            redsTurn = !redsTurn;
            if(text != null) {
                undo();
            }
            return;
        }
        else if(!player1Turn && computerMode && gameOver) {
            if((player1Red && redWins) || (!player1Red && yellowWins)) {
                player1Turn = !player1Turn;
                redsTurn = !redsTurn;
            }
        }

        if(gameOver) {
            if(redWins) {
                redWinCount--;
            }
            else
                yellowWinCount--;
        }

        Point lastMove = moves.pop();
        if(luckyMoves.size() >0) {
            Point luckyMove = luckyMoves.pop();
            boolean noMore = false;

            while(lastMove.x == luckyMove.x && lastMove.y == luckyMove.y) {
                pieces[lastMove.x][lastMove.y].becomeOpen();
                lastMove = moves.pop();

                if(luckyMoves.size()>0) {
                    luckyMove = luckyMoves.pop();
                }
                else {
                    noMore = true;
                }
            }

            if(!noMore) {
                luckyMoves.push(luckyMove);
            }
        }  
        

        pieces[lastMove.x][lastMove.y].undo();

        if (gameOver) {
            gameOver = false;
            redWins = false;
            yellowWins = false;
        } else {
            redsTurn = !redsTurn;
            player1Turn = !player1Turn;
        }

        if(computerMode && text != null && !player1Turn) {
            undo();
        }
        System.out.println(player1Turn + " : " + redsTurn);
    }

    public void restart() {
        pieces = new Cell[xCell][yCell];
        for (int i = 0; i < xCell; i++) {
            for (int j = 0; j < yCell; j++) {
                pieces[i][j] = new Cell();
            }
        }
        gameOver = false;
        redWins = false;
        yellowWins = false;
        redsTurn = true;
        moves.clear();
        error = null;
        luckyCoin = null;
        luckyActive = false;
    }

    private void checkForWin() {
        gameOver = false;
        redWins = false;
        yellowWins = false;

        // Check if Red won by 4-in-a-row OR by Square
        if (fourInARow(true) || checkForSquare(true)) {
            gameOver = true;
            redWins = true;
            redWinCount++;
        } 
        // Check if Yellow won by 4-in-a-row OR by Square
        else if (fourInARow(false) || checkForSquare(false)) {
            gameOver = true;
            yellowWins = true;
            yellowWinCount++;
        } 
        else {
            // Check for Draw (Full Board)
            for (int i = 0; i < pieces.length; i++) {
                if (pieces[i][pieces[0].length - 1].getColor() == 'o') return;
            }
            gameOver = true;
        }
    }

    private boolean fourInARow(boolean color) {
        char col = color ? 'r' : 'y';
        int rows = pieces.length;
        int cols = pieces[0].length;

        for (int x = 0; x < rows; x++) {
            int count = 0;
            for (int y = 0; y < cols; y++) {
                count = (pieces[x][y].getColor() == col) ? count + 1 : 0;
                if (count == 4) return true;
            }
        }

        for (int y = 0; y < cols; y++) {
            int count = 0;
            for (int x = 0; x < rows; x++) {
                count = (pieces[x][y].getColor() == col) ? count + 1 : 0;
                if (count == 4) return true;
            }
        }

        for (int x = 0; x <= rows - 4; x++) {
            for (int y = 0; y <= cols - 4; y++) {
                boolean match = true;
                for (int d = 0; d < 4; d++) {
                    if (pieces[x + d][y + d].getColor() != col) {
                        match = false;
                        break;
                    }
                }
                if (match) return true;
            }
        }

        for (int x = 0; x <= rows - 4; x++) {
            for (int y = 3; y < cols; y++) {
                boolean match = true;
                for (int d = 0; d < 4; d++) {
                    if (pieces[x + d][y - d].getColor() != col) {
                        match = false;
                        break;
                    }
                }
                if (match) return true;
            }
        }

        return false;
    }
    
 // Checks for a square of any size where all 4 corners are the same color
    private boolean checkForSquare(boolean color) {
        char targetColor = color ? 'r' : 'y';
        int width = pieces.length;      // xCell (Columns)
        int height = pieces[0].length;  // yCell (Rows)

        // Iterate through every cell acting as the "Bottom-Left" corner
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                
                // If the starting corner matches the player's color
                if (pieces[x][y].getColor() == targetColor) {
                    for (int size = 1; x + size < width && y + size < height; size++) {
                        boolean corner2 = pieces[x + size][y].getColor() == targetColor;
                        boolean corner3 = pieces[x][y + size].getColor() == targetColor;
                        boolean corner4 = pieces[x + size][y + size].getColor() == targetColor;
                        // If all corners match, it's a win
                        if (corner2 && corner3 && corner4) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }


	// sets the proper error message after an invalid move is made
	private void setErrorMessage() {
		if (gameOver)
			error = "The game is over.";
		else if (moves.empty())
			error = "No moves to undo.";
		else
			error = "That row is full.";
	}

	// sets the players color to what is sent
	// if true is sent, then it is reds turn
	// if false is sent, then it is yellows turn
	public void setRedPlayer(boolean c) {
		this.redsTurn = c;
	}
	
	
	//Author @Gabriel Holmes
	//Saves the game to the file
	public void saveToTextFile(String filename) {
	    try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
	        writer.println(difficulty);
	        writer.println(computerMode);
	        writer.println(redsTurn);
	        writer.println(gameOver);
	        writer.println(redWins);
	        writer.println(yellowWins);
	        writer.println(redWinCount);
	        writer.println(yellowWinCount);

	        writer.println(moves.size());
	        for (Point p : moves) {
	            writer.println(p.x + "," + p.y);
	        }

            writer.println(luckyMoves.size());
            for(Point l : luckyMoves) {
                writer.println(l.x + "," + l.y);
            }

            writer.println(maxLuck);
            for(int i : luckyIndexes) {
                writer.println(i);
            }

	        for (int i = 0; i < xCell; i++) {
	            for (int j = 0; j < yCell; j++) {
	                writer.print(pieces[i][j].getColor());
	            }
	            writer.println();
	        }
	        System.out.println("Game saved successfully");
	    } catch (IOException e) {
	        System.err.println("Error saving game: " + e.getMessage());
	    }
	}
	//Author @Gabriel Holmes
	//If there is a saved game in the save file, this reloads the save
	public static GameState loadFromTextFile(String filename) {
	    try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
	        int difficulty = Integer.parseInt(reader.readLine());
	        boolean computerMode = Boolean.parseBoolean(reader.readLine());
	        GameState gs = new GameState(difficulty, computerMode);

	        gs.redsTurn = Boolean.parseBoolean(reader.readLine());
	        gs.gameOver = Boolean.parseBoolean(reader.readLine());
	        gs.redWins = Boolean.parseBoolean(reader.readLine());
	        gs.yellowWins = Boolean.parseBoolean(reader.readLine());
	        gs.redWinCount = Integer.parseInt(reader.readLine());
	        gs.yellowWinCount = Integer.parseInt(reader.readLine());


	        int moveCount = Integer.parseInt(reader.readLine());
	        gs.moves.clear();
	        for (int i = 0; i < moveCount; i++) {
	            String[] parts = reader.readLine().split(",");
	            gs.moves.push(new Point(Integer.parseInt(parts[0]), Integer.parseInt(parts[1])));
	        }

            int luckyCount = Integer.parseInt(reader.readLine());
	        gs.luckyMoves.clear();
	        for (int i = 0; i < luckyCount; i++) {
	            String[] parts = reader.readLine().split(",");
	            gs.luckyMoves.push(new Point(Integer.parseInt(parts[0]), Integer.parseInt(parts[1])));
	        }

            gs.maxLuck = Integer.parseInt(reader.readLine());
            gs.luckyIndexes.clear();
            for(int i = 0; i < gs.maxLuck; i++) {
                gs.luckyIndexes.add(Integer.parseInt(reader.readLine()));
            }

	        for (int i = 0; i < gs.xCell; i++) {
	            String line = reader.readLine();
	            for (int j = 0; j < gs.yCell; j++) {
	                char c = line.charAt(j);
	                switch (c) {
	                    case 'r' -> gs.pieces[i][j].becomeRed();
	                    case 'y' -> gs.pieces[i][j].becomeYellow();
	                    case 'l' -> gs.pieces[i][j].becomeLucky();
	                    case 'o' -> gs.pieces[i][j].becomeOpen();
	                }
	            }
	        }

	        return gs;
	    } catch (IOException | NumberFormatException e) {
	        System.err.println("Error loading game: " + e.getMessage());
	        return null;
	    }
	}

}
