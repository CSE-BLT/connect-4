import java.awt.*;
import java.awt.geom.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;

public class BoardDrawing extends JComponent {
    private GameState state;
    private String stateMessage;
    private ArrayList<Ellipse2D.Double> holes;
    private static final int BOARD_TOP_Y_DEFAULT = 100;
    private static final int HOLE_DIAMETER = 28;
    private static final int HOLE_SPACING = 40;
    private static final int BOARD_PADDING = 20;
    private int boardX; 
    private int boardY; 
    private int hoverColumn = -1; 

    private BoardDrawing b;

    public BoardDrawing(GameState gs) {
        b=this;
        state = gs;
        holes = new ArrayList<>();

        //clicks and hover
        MouseAdapter ma = new MouseAdapter() {
            public void mouseMoved(MouseEvent e) {
                int col = computeColumnFromX(e.getX());
                if (col != hoverColumn) {
                    hoverColumn = col;
                    // Only show hover if column is not full
                    if (!isPlaceableColumn(hoverColumn)) {
                        hoverColumn = -1;
                    }

                    if (hoverColumn >= 0) {
                        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    } else {
                        setCursor(Cursor.getDefaultCursor());
                    }
                    repaint();

                }
            }

            
            public void mouseExited(MouseEvent e) {
                hoverColumn = -1;
                setCursor(Cursor.getDefaultCursor());
                repaint();
            }

            
            public void mousePressed(MouseEvent e) {
                int col = computeColumnFromX(e.getX());
                if (col >= 0 && isPlaceableColumn(col) && !state.getGameOver()) {
                    state.move(col + 1, b, null); // GameState.move expects 1-based column
                    repaint();
                }
            }
        };

        addMouseMotionListener(ma);
        addMouseListener(ma);
    }

    public int getBoardX() {
        return boardX;
    }

    public int getBoardY() {
        return boardY;
    }

    private int computeColumnFromX(int mouseX) {
        int cols = state.getPieces().length;
        int totalWidth = cols * HOLE_SPACING + BOARD_PADDING * 2;
        int relativeX = mouseX - boardX - BOARD_PADDING;
        int col = (relativeX + HOLE_SPACING / 2) / HOLE_SPACING; // nearest column
        if (col < 0 || col >= cols) return -1;
        return col;
    }

    private boolean isPlaceableColumn(int col) {
        if (col < 0) return false;
        Cell[][] pieces = state.getPieces();
        // top cell index
        int topIndex = pieces[0].length - 1;
        return pieces[col][topIndex].getColor() == 'o';
    }

    
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cols = state.getPieces().length;
        int rows = state.getPieces()[0].length;

        int boardWidth = cols * HOLE_SPACING;
        int boardHeight = rows * HOLE_SPACING;
        int totalWidth = boardWidth + BOARD_PADDING * 2;
        int totalHeight = boardHeight + BOARD_PADDING * 2;

        boardX = (getWidth() - totalWidth) / 2;
        boardY = BOARD_TOP_Y_DEFAULT;

        // Drop shadow
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillRoundRect(boardX + 5, boardY + 5, totalWidth, totalHeight, 20, 20);

        // Beveled board background
        GradientPaint bevel = new GradientPaint(boardX, boardY, new Color(20, 80, 160),
                                                boardX + totalWidth, boardY + totalHeight, new Color(40, 120, 220));
        g2.setPaint(bevel);
        g2.fillRoundRect(boardX, boardY, totalWidth, totalHeight, 20, 20);

        // Inner border
        g2.setColor(Color.black);
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(boardX, boardY, totalWidth, totalHeight, 20, 20);

        // Draw holes with cool shading
        holes.clear();
        for (int col = 0; col < cols; col++) {
            for (int row = 0; row < rows; row++) {
                int x = boardX + BOARD_PADDING + col * HOLE_SPACING;
                int y = boardY + BOARD_PADDING + (rows - 1 - row) * HOLE_SPACING;

                Point2D center = new Point2D.Float(x + HOLE_DIAMETER / 2f, y + HOLE_DIAMETER / 2f);
                float radius = HOLE_DIAMETER / 2f;
                float[] dist = {0.0f, 1.0f};
                Color[] colors = {Color.lightGray, Color.white};
                RadialGradientPaint gradient = new RadialGradientPaint(center, radius, dist, colors);

                g2.setPaint(gradient);
                Ellipse2D.Double hole = new Ellipse2D.Double(x, y, HOLE_DIAMETER, HOLE_DIAMETER);
                holes.add(hole);
                g2.fill(hole);
            }
        }
     // Draw pieces with highlight
        for (int col = 0; col < cols; col++) {
            for (int row = 0; row < rows; row++) {
                char color = state.getPieces()[col][row].getColor();
                if (color == 'o') continue;

                Color baseColor;
                switch (color) {
                    case 'r':
                        baseColor = Color.red;
                        break;
                    case 'y':
                        baseColor = Color.yellow;
                        break;
                    case 't': // <-- NEW turquoise coin
                        baseColor = new Color(64, 224, 208); // turquoise
                        break;
                    default:
                        baseColor = Color.gray;
                        break;
                }

                int x = boardX + BOARD_PADDING + col * HOLE_SPACING + 2;
                int y = boardY + BOARD_PADDING + (rows - 1 - row) * HOLE_SPACING + 2;
                int size = HOLE_DIAMETER - 4;

                // Fill base circle
                g2.setColor(baseColor);
                g2.fillOval(x, y, size, size);

                // Highlight arc
                g2.setColor(new Color(255, 255, 255, 100));
                Arc2D.Double highlight = new Arc2D.Double(x, y, size, size, 45, 90, Arc2D.OPEN);
                g2.setStroke(new BasicStroke(2));
                g2.draw(highlight);

                if (color == 't') {
                    g2.setColor(Color.black);

                    int cx = x + size / 2;
                    int cy = y + size / 2;

                    // Clover leaf size and offset
                    int leafW = size / 4;
                    int leafH = size / 4;
                    int offset = size / 6;

                    // Draw 4 heart-shaped leaves using arcs and ovals
                    g2.fillOval(cx - offset - leafW / 2, cy - offset - leafH / 2, leafW, leafH); // top-left
                    g2.fillOval(cx + offset - leafW / 2, cy - offset - leafH / 2, leafW, leafH); // top-right
                    g2.fillOval(cx - offset - leafW / 2, cy + offset - leafH / 2, leafW, leafH); // bottom-left
                    g2.fillOval(cx + offset - leafW / 2, cy + offset - leafH / 2, leafW, leafH); // bottom-right

                    // Center connector
                    int centerSize = size / 6;
                    g2.fillOval(cx - centerSize / 2, cy - centerSize / 2, centerSize, centerSize);

                    // Curved stem
                    int stemW = size / 10;
                    int stemH = size / 3;
                    int stemX = cx - stemW / 2;
                    int stemY = cy + offset + leafH / 2;

                    g2.fillRoundRect(stemX, stemY, stemW, stemH, stemW, stemW);
                }

             
            }
        }

        // Game state message
        String message;
        Color bgColor;
        Color textColor;

        if (state.getRedWins()) {
            message = "RED WINS!";
            bgColor = Color.red;
            textColor = Color.black;
        } else if (state.getYellowWins()) {
            message = "YELLOW WINS!";
            bgColor = Color.yellow;
            textColor = Color.black;
        } else if (state.getGameOver()) {
            message = "IT'S A TIE!";
            bgColor = Color.black;
            textColor = Color.white;
        } else if (state.getRedsTurn()) {
            message = "Red's Turn";
            bgColor = Color.lightGray;
            textColor = Color.red;
        } else {
            message = "Yellow's Turn";
            bgColor = Color.lightGray;
            textColor = Color.yellow;
        }

        int msgWidth = 200;
        int msgHeight = 40;
        int msgX = boardX + (totalWidth - msgWidth) / 2;
        int msgY = boardY - 90;

        g2.setColor(bgColor);
        g2.fillRoundRect(msgX, msgY, msgWidth, msgHeight, 10, 10);
        g2.setColor(textColor);
        int textWidth = g2.getFontMetrics().stringWidth(message);
        g2.drawString(message, msgX + (msgWidth - textWidth) / 2, msgY + 27);

        // Error message
        if (state.getError() != null) {
            g2.setColor(Color.black);
            g2.drawString("Oops!", 15, 220);
            g2.drawString(state.getError(), 15, 250);
        }
        // If hovered, draw hover indicator above the board
        if (hoverColumn >= 0 && !state.getGameOver()) {
            int hx = boardX + BOARD_PADDING + hoverColumn * HOLE_SPACING + 2;
            // above the top holes
            int hy = boardY - HOLE_SPACING + 2; 
            int size = HOLE_DIAMETER - 4;

            // use current player's color for hover
            Color hintColor;
            if (state.getRedsTurn()) {
                hintColor = new Color(255, 100, 100, 160);
            } else {
                hintColor = new Color(255, 255, 100, 160);
            }

            g2.setColor(hintColor);
            g2.fillOval(hx, hy, size, size);

            // outline
            g2.setColor(new Color(0, 0, 0, 90));
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(hx, hy, size, size);
        }

        String winStatus = "Red Wins: " + state.getRedWinCount() + " | Yellow Wins: " + state.getYellowWinCount();
        g2.setColor(Color.darkGray);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        g2.drawString(winStatus, msgX + 10, msgY + msgHeight + 20);

    }
}
