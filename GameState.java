import java.awt.Point;
import java.util.Stack;

public class GameState {
	// VG - Changed pieces array to an array of cell objects, modified code
	// referencing it to use Cell methods
	private Cell[][] pieces; // r=red, y=yellow, l=lucky, o=open
	private Stack<Point> moves;
	private String error;
	private boolean gameOver;
	private boolean redWins;
	private boolean yellowWins;
	private boolean redsTurn;
	private int difficulty;
	private int maxLuck;

	// VG - Modified to initialize the Cell array, created alternate
	// constructor to create game based on difficulty
	// starts the game on red's turn
	public GameState(int difficulty) {
		this.difficulty = difficulty;
		switch (difficulty) {
		case 0:
			pieces = new Cell[7][6];
			maxLuck = 3;
		case 1:
			pieces = new Cell[14][12];
			maxLuck = 7;
		case 2:
			pieces = new Cell[21][18];
			maxLuck = 11;
		}

		// must initialize each object
		for (int i = 0; i < pieces.length; i++) {
			for (int j = 0; j < pieces[i].length; j++) {
				pieces[i][j] = new Cell();
			}
		}

		gameOver = false;
		redWins = false;
		yellowWins = false;
		redsTurn = true;
		moves = new Stack<>();
	}

	public GameState() {
		this(0);
	}

	// resets the error message and tries to move the next piece into the specified
	// row
	// if the move is invalid, sets the proper error message
	public void move(int row) {
		error = null;
		// can't make a move if the game is over
		if (gameOver)
			setErrorMessage();
		// can't make a move if the specified row is full
		else if (pieces[row - 1][5].getColor() != 'o')
			setErrorMessage();
		// finds the next open space in the specified row
		else {
			int y = 0;
			while (pieces[row - 1][y].getColor() != 'o') {
				y++;
			}
			// sets the piece to true or false depending on whose turn it is
			if (redsTurn) {
				pieces[row - 1][y].becomeRed();
			} else {
				pieces[row - 1][y].becomeYellow();
			}
			// adds the move to the list of moves
			moves.push(new Point(row - 1, y));
			// checks if the move won the game
			checkForWin();
			// switches the turns
			redsTurn = !redsTurn;
		}
	}

	// resets the error message, undoes the last move, removing the last piece and
	// switches back the turns accordingly
	// if there are no moves to undo, sets the proper error message
	public void undo() {
		error = null;
		// can't undo if it is the first move
		if (moves.empty())
			setErrorMessage();
		else {
			// removes the last move from the list of moves
			Point lastMove = moves.pop();
			// removes the last move from the board
			pieces[(int) lastMove.getX()][(int) lastMove.getY()].undo();
			// switches back the turns
			redsTurn = !redsTurn;
			// resets the game over booleans if the previous move had won the game
			if (gameOver) {
				gameOver = false;
				redWins = false;
				yellowWins = false;
			}
		}
	}

	// VG - Modified to initialize the new Cell[][] array
	// resets the board to its initial state
	public void restart() {
		pieces = new Cell[7][6];
		// must initialize each object
		for (int i = 0; i < pieces.length; i++) {
			for (int j = 0; j < pieces[i].length; j++) {
				pieces[i][j] = new Cell();
			}
		}
		gameOver = false;
		redWins = false;
		yellowWins = false;
		redsTurn = true;
		moves.clear();
		error = null;
	}

	// checks for a win, and sets the game winning booleans accordingly
	private void checkForWin() {
		gameOver = false;
		redWins = false;
		yellowWins = false;
		// checks for most recent move win
		if (fourInARow(redsTurn)) {
			gameOver = true;
			if (redsTurn)
				redWins = true;
			else
				yellowWins = true;
		}
//		// checks for yellow win
//		else if (fourInARow(false)) {
//			gameOver = true;
//			yellowWins = true;
//		}
		// checks if it's a tie
		else {
			// if there are no empty spaces in the top row (and no one has won) it's a tie
			for (int i = 0; i < pieces.length; i++) {
				if (pieces[i][pieces[0].length - 1].getColor() == 'o')
					break;
				else if (i == pieces.length - 1)
					gameOver = true;
			}
		}

	}

	// checks the board for all possible 4 in a row combinations of the specified
	// color
	// true checks for red, false checks for yellow
	private boolean fourInARow(boolean color) {
		char col; // VG - Color of who's turn it is, needed due to presence of lucky coins
		if (color) {
			col = 'r';
		} else {
			col = 'y';
		}
		// vertical
		// runs through each column, from bottom to top
		for (int i = 0; i < pieces.length; i++) {
			// initializes a 4-in-a-row counter
			int count = 0;
			for (int j = 0; j < pieces[0].length; j++) {
				// if there is no piece, there can be no pieces above it either
				// so there is no reason to continue checking this column
				if (pieces[i][j].getColor() == 'o' || pieces[i][j].getColor() == 'l')
					break; // VG - added check for lucky cell
				// if there is a piece in this position, and it is of the color we are
				// checking for, increase the count
				else if (pieces[i][j].getColor() == col)
					count++;
				// otherwise, reset the count
				else
					count = 0;
				// if the count is 4, then we have found 4 in a row and can return true
				if (count == 4) {
					return true;
				}
			}
		}
		// horizontal
		// runs through each row, from left to right
		for (int j = 0; j < pieces[0].length; j++) {
			// initializes a 4-in-a-row counter
			int count = 0;
			for (int i = 0; i < pieces.length; i++) {
				// if there is a piece in this position, and it is of the color we are
				// checking for, increase the count
				if (pieces[i][j].getColor() == col)
					count++;
				// otherwise, reset the count
				else
					count = 0;
				// if the count is 4, then we have found 4 in a row and can return true
				if (count == 4) {
					return true;
				}
				// if there are less spots left in this diagonal than are needed to complete
				// a four in a row, there is no need to continue checking this row
				if (4 - (pieces.length) - 1 - i > count)
					break;
			}
		}
		// diagonal ( / )
		// runs through each diagonal, from bottom-left to top-right
		for (int i = 3; i >= -2; i--) {
			// initializes a 4-in-a-row counter
			int count = 0;
			for (int j = 0; (i + j) < pieces.length && j < pieces[0].length; j++) {
				if (i + j >= 0) {
					// if there is a piece in this position, and it is of the color we are
					// checking for, increase the count
					if (pieces[i + j][j].getColor() != col)
						count = 0;
					// otherwise, reset the count
					else
						count++;
					// if the count is 4, then we have found 4 in a row and can return true
					if (count == 4) {
						return true;
					}
					// if there are less spots left in this diagonal than are needed to complete
					// a four in a row, there is no need to continue checking this diagonal
					if (4 - (pieces[0].length) - 1 - i > count)
						break;
				}
			}
		}
		// diagonal ( \ )
		// runs through each diagonal, from bottom-right to top-left
		for (int i = 3; i < pieces.length + 2; i++) {
			// initializes a 4-in-a-row counter
			int count = 0;
			for (int j = 0; (i - j) >= 0 && j < pieces[0].length; j++) {
				if (i - j < pieces.length) {
					// if there is a piece in this position, and it is of the color we are
					// checking for, increase the count
					if (pieces[i - j][j].getColor() != col)
						count = 0;
					// otherwise, reset the count
					else
						count++;
					// if the count is 4, then we have found 4 in a row and can return true
					if (count == 4) {
						return true;
					}
					// if there are less spots left in this diagonal than are needed to complete
					// a four in a row, there is no need to continue checking this diagonal
					if (4 - (pieces[0].length) - 1 - i > count)
						break;
				}
			}
		}

		// VG - check for square
		// pick the bottom left piece first, then check in clockwise rotation
		for (int i = 0; i < pieces.length - 1; i++) {
			for (int j = 0; j < pieces[0].length - 1; j++) {
				// we have now selected bottom left piece
				if (pieces[i][j].getColor() == col) {
					for (int change = 1; change < pieces.length - i - 1; change++) {
						if (pieces[i][j + change].getColor() == col && pieces[i + change][j + change].getColor() == col
								&& pieces[i + change][j].getColor() == col) {
							return true;
						}

						// if top left piece is open, don't need to check the rest of the column
						if (pieces[i][j + change].getColor() == 'o') {
							break;
						}
					}
				}
			}
		}

		// if no 4-in-a-row combination was found, return false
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

	// sets the players color to what is sent
	// if true is sent, then it is reds turn
	// if false is sent, then it is yellows turn
	public void setRedPlayer(boolean c) {
		this.redsTurn = c;
	}
}
