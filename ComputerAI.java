import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Random;

public class ComputerAI {
	private GameState state;
	private int difficulty;
	private Random rand = new Random();
	private int numLucky;

	private static final char AI_COLOR = 'y';
	private static final char HUMAN_COLOR = 'r';
	private static final char EMPTY = 'o';

	public ComputerAI(GameState state, int difficulty) {
		this.state = state;
		this.difficulty = difficulty;
		
		switch (difficulty) {
		case 0:
			numLucky = 3;
			break;
		case 1:
			numLucky = 7;
			break;
		case 2:
			numLucky = 11;
			break;
		}
	}

	// chooses to either place or do a blocking move
	// Blocking move only occurs when the user has 3 in a row, the ai will knowingly
	// block their winning move
	public int chooseMove() {
		int winningMove = findWinningMove(state.getPieces(), AI_COLOR);
		if (winningMove != -1)
			return winningMove;
		int blockingMove = findWinningMove(state.getPieces(), HUMAN_COLOR);
		if (blockingMove != -1)
			return blockingMove;
		// Switches based on what the user sets
		switch (difficulty) {
		case 0:
			return beginnerMove();
		case 1:
			return intermediateMove();
		case 2:
			return expertMove();
		}
		return beginnerMove();
	}

	// Looks for valid move and a move that will win the game
	private int findWinningMove(Cell[][] board, char color) {
		ArrayList<Integer> validMoves = getValidMoves(board);

		Cell[][] tempBoard = copyBoard(board);

		for (int col : validMoves) {
			// Make move
			int row = getNextOpenRow(tempBoard, col);
			if (color == 'r')
				tempBoard[col][row].becomeRed();
			else
				tempBoard[col][row].becomeYellow();

			// Check win
			if (checkWin(tempBoard, color)) {
				return col;
			}

			// Undo move
			tempBoard[col][row].becomeOpen();
		}
		return -1;
	}

	// Beginner moves
	private int beginnerMove() {
		ArrayList<Integer> validMoves = getValidMoves(state.getPieces());
		if (validMoves.isEmpty())
			return -1;
		return validMoves.get(rand.nextInt(validMoves.size()));
	}

	private int intermediateMove() {

		ArrayList<Integer> validMoves = getValidMoves(state.getPieces());
		int center = state.getPieces().length / 2;
		if (validMoves.contains(center) && rand.nextDouble() > 0.4)
			return center;
		return validMoves.get(rand.nextInt(validMoves.size()));
	}

	private int expertMove() {
		Cell[][] board = state.getPieces();

		int cols = board.length;
		int depth = (cols > 10) ? 4 : 6;

		// Run Minimax on a SINGLE copy of the board
		Cell[][] simulationBoard = copyBoard(board);
		return minimax(simulationBoard, depth, Integer.MIN_VALUE, Integer.MAX_VALUE, true)[0];
	}

	/**
	 * @param alpha            The best score the Maximizer (AI) has found so far
	 *                         along the path
	 * @param beta             The best score the Minimizer (User) has found so far
	 *                         along the path
	 * @param maximizingPlayer True if it's the AI's turn to move, False if User's
	 *                         turn
	 * @return int[] -> Index 0 is the Best Column, Index 1 is the Score of that
	 *         move
	 */
	private int[] minimax(Cell[][] board, int depth, int alpha, int beta, boolean maximizingPlayer) {
		ArrayList<Integer> validMoves = getValidMoves(board);

		sortMovesByCenter(validMoves, board.length);

		if (depth == 0 || validMoves.isEmpty()) {
			return new int[] { -1, scoreBoard(board, AI_COLOR) };
		}

		if (checkWin(board, HUMAN_COLOR))
			return new int[] { -1, -1000000 };
		if (checkWin(board, AI_COLOR))
			return new int[] { -1, 1000000 };

		if (maximizingPlayer) {
			int value = Integer.MIN_VALUE;
			int bestCol = validMoves.get(0);

			for (int col : validMoves) {
				int row = getNextOpenRow(board, col);
				// Make Move
				board[col][row].becomeYellow();

				int newScore = minimax(board, depth - 1, alpha, beta, false)[1];

				// Undo Move
				board[col][row].becomeOpen();

				if (newScore > value) {
					value = newScore;
					bestCol = col;
				}
				alpha = Math.max(alpha, value);
				if (alpha >= beta)
					break;
			}
			return new int[] { bestCol, value };
		} else {
			int value = Integer.MAX_VALUE;
			int bestCol = validMoves.get(0);

			for (int col : validMoves) {
				int row = getNextOpenRow(board, col);
				// Make Move
				board[col][row].becomeRed();

				int newScore = minimax(board, depth - 1, alpha, beta, true)[1];

				// Undo Move
				board[col][row].becomeOpen();

				if (newScore < value) {
					value = newScore;
					bestCol = col;
				}
				beta = Math.min(beta, value);
				if (beta <= alpha)
					break;
			}
			return new int[] { bestCol, value };
		}
	}

	private int scoreBoard(Cell[][] board, char piece) {
		int score = 0;
		int cols = board.length;
		int rows = board[0].length;
		char oppPiece = (piece == AI_COLOR) ? HUMAN_COLOR : AI_COLOR;

		// Center control logic
		int centerCol = cols / 2;
		for (int r = 0; r < rows; r++) {
			if (board[centerCol][r].getColor() == piece)
				score += 6;
		}

		// Horizontal
		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < cols - 3; c++) {
				score += evaluateWindow(board, r, c, 0, 1, piece, oppPiece);
			}
		}
		// Vertical
		for (int c = 0; c < cols; c++) {
			for (int r = 0; r < rows - 3; r++) {
				score += evaluateWindow(board, r, c, 1, 0, piece, oppPiece);
			}
		}
		// Diagonal /
		for (int r = 0; r < rows - 3; r++) {
			for (int c = 0; c < cols - 3; c++) {
				score += evaluateWindow(board, r, c, 1, 1, piece, oppPiece);
			}
		}
		// Diagonal \
		for (int r = 0; r < rows - 3; r++) {
			for (int c = 0; c < cols - 3; c++) {
				score += evaluateWindow(board, r + 3, c, -1, 1, piece, oppPiece);
			}
		}

		if (checkForSquare(board, piece))
			score += 5000;
		if (checkForSquare(board, oppPiece))
			score -= 5000;

		return score;
	}

	private int evaluateWindow(Cell[][] board, int r, int c, int deltaR, int deltaC, char piece, char oppPiece) {
		int score = 0;
		int myCount = 0;
		int emptyCount = 0;
		int oppCount = 0;

		for (int i = 0; i < 4; i++) {
			char cellColor = board[c + i * deltaC][r + i * deltaR].getColor();
			if (cellColor == piece)
				myCount++;
			else if (cellColor == EMPTY)
				emptyCount++;
			else if (cellColor == oppPiece)
				oppCount++;
		}

		if (myCount == 4)
			score += 1000;
		else if (myCount == 3 && emptyCount == 1)
			score += 100;
		else if (myCount == 2 && emptyCount == 2)
			score += 5;

		if (oppCount == 3 && emptyCount == 1)
			score -= 90;

		return score;
	}

	private boolean checkWin(Cell[][] board, char color) {
		return checkFourInARow(board, color) || checkForSquare(board, color);
	}

	// Strictly checks lines (No simplification)
	private boolean checkFourInARow(Cell[][] b, char p) {
		int w = b.length;
		int h = b[0].length;

		for (int i = 0; i < w; i++)
			for (int j = 0; j < h - 3; j++)
				if (b[i][j].getColor() == p && b[i][j + 1].getColor() == p && b[i][j + 2].getColor() == p
						&& b[i][j + 3].getColor() == p)
					return true;

		for (int i = 0; i < w - 3; i++)
			for (int j = 0; j < h; j++)
				if (b[i][j].getColor() == p && b[i + 1][j].getColor() == p && b[i + 2][j].getColor() == p
						&& b[i + 3][j].getColor() == p)
					return true;

		for (int i = 0; i < w - 3; i++)
			for (int j = 0; j < h - 3; j++)
				if (b[i][j].getColor() == p && b[i + 1][j + 1].getColor() == p && b[i + 2][j + 2].getColor() == p
						&& b[i + 3][j + 3].getColor() == p)
					return true;

		for (int i = 3; i < w; i++)
			for (int j = 0; j < h - 3; j++)
				if (b[i][j].getColor() == p && b[i - 1][j + 1].getColor() == p && b[i - 2][j + 2].getColor() == p
						&& b[i - 3][j + 3].getColor() == p)
					return true;
		return false;
	}

	private boolean checkForSquare(Cell[][] board, char color) {
		int width = board.length;
		int height = board[0].length;
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				if (board[x][y].getColor() == color) {
					for (int size = 1; x + size < width && y + size < height; size++) {
						boolean c2 = board[x + size][y].getColor() == color;
						boolean c3 = board[x][y + size].getColor() == color;
						boolean c4 = board[x + size][y + size].getColor() == color;
						if (c2 && c3 && c4)
							return true;
					}
				}
			}
		}
		return false;
	}

	private ArrayList<Integer> getValidMoves(Cell[][] board) {
		ArrayList<Integer> valid = new ArrayList<>();
		int topRowIndex = board[0].length - 1;
		for (int col = 0; col < board.length; col++) {
			if (board[col][topRowIndex].getColor() == EMPTY) {
				valid.add(col);
			}
		}
		return valid;
	}

	private int getNextOpenRow(Cell[][] board, int col) {
		for (int r = 0; r < board[0].length; r++) {
			if (board[col][r].getColor() == EMPTY)
				return r;
		}
		return -1;
	}

	private void sortMovesByCenter(ArrayList<Integer> moves, int cols) {
		int center = cols / 2;
		Collections.sort(moves, (a, b) -> {
			int distA = Math.abs(a - center);
			int distB = Math.abs(b - center);
			return Integer.compare(distA, distB);
		});
	}

	private Cell[][] copyBoard(Cell[][] original) {
		Cell[][] copy = new Cell[original.length][original[0].length];
		for (int i = 0; i < original.length; i++) {
			for (int j = 0; j < original[0].length; j++) {
				copy[i][j] = new Cell();
				char c = original[i][j].getColor();
				if (c == 'r')
					copy[i][j].becomeRed();
				else if (c == 'y')
					copy[i][j].becomeYellow();
				else if (c == 'l')
					copy[i][j].becomeLucky();
			}
		}
		return copy;
	}

	private HashSet<Integer> luckyIndexes = new HashSet<Integer>();

	public void setLucky() {
		while (luckyIndexes.size() != numLucky) {
			int index = (int) (Math.random() * (state.getPieces().length * state.getPieces()[0].length)); //error here...
			luckyIndexes.add(index);
			//System.out.println(index); for debugging
		}
	}

	
	public int checkLucky(int moveNum) {
	    if (luckyIndexes.contains(moveNum)) {
			return doLucky();
	    }

		return -1;
	}
	
	private int doLucky() {
		int chance = (int) (Math.random() * 100);

		if(chance > 50)
			return expertMove();
		else if (chance > 30)
			return intermediateMove();
		else 
			return beginnerMove();
	}
}

