//Author - Gabriel Holmes
// Computer Logic to simulate a Connect 4 Player

import java.awt.Point;
import java.util.Random;

public class ComputerAI {
    private GameState state;
    private int difficulty;
    private Random rand = new Random();

    public ComputerAI(GameState state, int difficulty) {
        this.state = state;
        this.difficulty = difficulty;
    }

    public int chooseMove() {
        switch (difficulty) {
            case 0: return beginnerMove();   // Random
            case 1: return intermediateMove(); // idk yet
            case 2: return expertMove();      // Minimax (to be implemented)
        }
        return 0;
    }

    private int beginnerMove() {
        int cols = state.getPieces().length;
        while (true) {
            int col = rand.nextInt(cols);
            for (int row = 0; row < state.getPieces()[0].length; row++) {
                if (state.getPieces()[col][row].getColor() == 'o') {
                    return col;
                }
            }
        }
    }

    private int intermediateMove() {
 
        // Temporary fallback
        return beginnerMove();
    }

   
    private int expertMove() {
        //minmax logic
        return beginnerMove(); // Temporary fallback
    }
}

