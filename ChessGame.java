import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import javax.swing.*;

public class ChessGame extends JFrame {
    
    private static final int TILE_SIZE = 80;
    private static final int BOARD_SIZE = 8;
    
    //Game Logic
    private Piece[][] board = new Piece[BOARD_SIZE][BOARD_SIZE];
    private Piece selectedPiece = null;
    private int selectedRow = -1, selectedCol = -1;
    private boolean isWhiteTurn = true;
    private boolean gameOver = false;

    //Timer Logic
    private Timer gameTimer;
    private int whiteTimeSeconds;
    private int blackTimeSeconds;

    //UI Components
    private JPanel boardPanel;
    private JLabel statusLabel;
    private JLabel whiteTimerLabel;
    private JLabel blackTimerLabel;

    public ChessGame() {
        //Ask user for time limit
        String[] options = {"1 Minute (Bullet)", "5 Minutes (Blitz)", "10 Minutes (Rapid)"};
        int choice = JOptionPane.showOptionDialog(null, "Select Time Limit:", "Game Setup",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[1]);
        
        int minutes = (choice == 0) ? 1 : (choice == 1) ? 5 : 10;
        whiteTimeSeconds = minutes * 60;
        blackTimeSeconds = minutes * 60;

        //Setup Window
        setTitle("Java Swing Chess - With Timer");
        setSize(BOARD_SIZE * TILE_SIZE + 16, BOARD_SIZE * TILE_SIZE + 100);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        //Setup Top Panel (Timers & Status)
        JPanel topPanel = new JPanel(new GridLayout(1, 3));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.setBackground(Color.decode("#f0f0f0"));

        whiteTimerLabel = new JLabel("White: " + formatTime(whiteTimeSeconds), SwingConstants.CENTER);
        whiteTimerLabel.setFont(new Font("Monospaced", Font.BOLD, 18));
        whiteTimerLabel.setForeground(Color.decode("#333333"));

        statusLabel = new JLabel("White's Turn", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));

        blackTimerLabel = new JLabel("Black: " + formatTime(blackTimeSeconds), SwingConstants.CENTER);
        blackTimerLabel.setFont(new Font("Monospaced", Font.BOLD, 18));
        blackTimerLabel.setForeground(Color.decode("#333333"));

        topPanel.add(whiteTimerLabel);
        topPanel.add(statusLabel);
        topPanel.add(blackTimerLabel);
        add(topPanel, BorderLayout.NORTH);

        // 4. Setup Board
        boardPanel = new BoardPanel();
        add(boardPanel, BorderLayout.CENTER);

        initializeBoard();
        startTimer();
    }

    private void startTimer() {
        gameTimer = new Timer(1000, e -> {
            if (gameOver) {
                ((Timer)e.getSource()).stop();
                return;
            }

            if (isWhiteTurn) {
                whiteTimeSeconds--;
                whiteTimerLabel.setText("White: " + formatTime(whiteTimeSeconds));
                if (whiteTimeSeconds <= 0) handleTimeOut(true);
            } else {
                blackTimeSeconds--;
                blackTimerLabel.setText("Black: " + formatTime(blackTimeSeconds));
                if (blackTimeSeconds <= 0) handleTimeOut(false);
            }
        });
        gameTimer.start();
    }

    private void handleTimeOut(boolean whiteRanOut) {
        gameOver = true;
        gameTimer.stop();
        statusLabel.setText(whiteRanOut ? "Time! Black Wins!" : "Time! White Wins!");
        statusLabel.setForeground(Color.RED);
    }

    private String formatTime(int totalSeconds) {
        int m = totalSeconds / 60;
        int s = totalSeconds % 60;
        DecimalFormat df = new DecimalFormat("00");
        return m + ":" + df.format(s);
    }

    private void initializeBoard() {
        board = new Piece[BOARD_SIZE][BOARD_SIZE];
        for (int i = 0; i < BOARD_SIZE; i++) {
            board[1][i] = new Pawn(false);
            board[6][i] = new Pawn(true);
        }
        setupMainPieces(0, false);
        setupMainPieces(7, true);
    }

    private void setupMainPieces(int row, boolean isWhite) {
        board[row][0] = new Rook(isWhite);
        board[row][1] = new Knight(isWhite);
        board[row][2] = new Bishop(isWhite);
        board[row][3] = new Queen(isWhite);
        board[row][4] = new King(isWhite);
        board[row][5] = new Bishop(isWhite);
        board[row][6] = new Knight(isWhite);
        board[row][7] = new Rook(isWhite);
    }

    //Core Logic

    private boolean canMove(Piece piece, int startRow, int startCol, int endRow, int endCol) {
        if (endRow < 0 || endRow >= BOARD_SIZE || endCol < 0 || endCol >= BOARD_SIZE) return false;
        Piece target = board[endRow][endCol];
        if (target != null && target.isWhite == piece.isWhite) return false;

        //Castling Logic
        if (piece instanceof King && Math.abs(startCol - endCol) == 2 && startRow == endRow) {
            return canCastle(piece, startRow, startCol, endRow, endCol);
        }

        if (!piece.isValidPattern(startRow, startCol, endRow, endCol, board)) return false;
        if (!(piece instanceof Knight) && !isPathClear(startRow, startCol, endRow, endCol)) return false;

        return true;
    }

    private boolean canCastle(Piece king, int r, int c, int targetR, int targetC) {
        if (king.hasMoved) return false;
        boolean kingside = targetC > c;
        int rookCol = kingside ? 7 : 0;
        Piece rook = board[r][rookCol];

        if (!(rook instanceof Rook) || rook.hasMoved || rook.isWhite != king.isWhite) return false;
        if (!isPathClear(r, c, r, rookCol)) return false;
        
        if (isSquareAttacked(r, c, !king.isWhite)) return false;
        int middleC = kingside ? c + 1 : c - 1;
        if (isSquareAttacked(r, middleC, !king.isWhite)) return false;
        if (isSquareAttacked(r, targetC, !king.isWhite)) return false;

        return true;
    }

    private boolean isPathClear(int r1, int c1, int r2, int c2) {
        int dr = Integer.compare(r2, r1);
        int dc = Integer.compare(c2, c1);
        int r = r1 + dr;
        int c = c1 + dc;
        while (r != r2 || c != c2) {
            if (board[r][c] != null) return false;
            r += dr;
            c += dc;
        }
        return true;
    }

    private boolean isSquareAttacked(int r, int c, boolean opponentIsWhite) {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                Piece p = board[i][j];
                if (p != null && p.isWhite == opponentIsWhite) {
                    if (p.isValidPattern(i, j, r, c, board)) {
                         if (p instanceof Knight) return true;
                         if (isPathClear(i, j, r, c)) return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean isMoveSafe(int startRow, int startCol, int endRow, int endCol) {
        Piece movingPiece = board[startRow][startCol];
        Piece targetPiece = board[endRow][endCol];
        board[endRow][endCol] = movingPiece;
        board[startRow][startCol] = null;
        
        boolean whiteKing = movingPiece.isWhite;
        int kingR = -1, kingC = -1;
        for(int r=0; r<8; r++) {
            for(int c=0; c<8; c++) {
                if(board[r][c] instanceof King && board[r][c].isWhite == whiteKing) {
                    kingR = r; kingC = c;
                }
            }
        }
        boolean inCheck = isSquareAttacked(kingR, kingC, !whiteKing);
        board[startRow][startCol] = movingPiece;
        board[endRow][endCol] = targetPiece;
        return !inCheck;
    }
    
    private boolean hasLegalMoves(boolean isWhite) {
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                Piece p = board[r][c];
                if (p != null && p.isWhite == isWhite) {
                    for (int tr = 0; tr < BOARD_SIZE; tr++) {
                        for (int tc = 0; tc < BOARD_SIZE; tc++) {
                            if (canMove(p, r, c, tr, tc) && isMoveSafe(r, c, tr, tc)) return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    //UI

    private class BoardPanel extends JPanel {
        public BoardPanel() {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (gameOver) return;
                    int col = e.getX() / TILE_SIZE;
                    int row = e.getY() / TILE_SIZE;

                    if (selectedPiece == null) {
                        Piece p = board[row][col];
                        if (p != null && p.isWhite == isWhiteTurn) {
                            selectedPiece = p;
                            selectedRow = row;
                            selectedCol = col;
                            repaint();
                        }
                    } else {
                        if (row == selectedRow && col == selectedCol) {
                            selectedPiece = null;
                            selectedRow = -1;
                            selectedCol = -1;
                        } else {
                            if (canMove(selectedPiece, selectedRow, selectedCol, row, col) 
                                && isMoveSafe(selectedRow, selectedCol, row, col)) {
                                
                                //Handle Castling
                                if (selectedPiece instanceof King && Math.abs(col - selectedCol) == 2) {
                                    boolean kingside = col > selectedCol;
                                    int rookStartCol = kingside ? 7 : 0;
                                    int rookEndCol = kingside ? 5 : 3;
                                    Piece rook = board[row][rookStartCol];
                                    board[row][rookEndCol] = rook;
                                    board[row][rookStartCol] = null;
                                    rook.hasMoved = true;
                                }

                                //Move
                                board[row][col] = selectedPiece;
                                board[selectedRow][selectedCol] = null;
                                selectedPiece.hasMoved = true;

                                //Pawn Promotion
                                if (selectedPiece instanceof Pawn) {
                                    if ((selectedPiece.isWhite && row == 0) || (!selectedPiece.isWhite && row == 7)) {
                                        board[row][col] = new Queen(selectedPiece.isWhite);
                                    }
                                }

                                isWhiteTurn = !isWhiteTurn;
                                selectedPiece = null;
                                selectedRow = -1;
                                selectedCol = -1;

                                //Game End Checks
                                boolean inCheck = false;
                                for(int r=0; r<8; r++) {
                                    for(int c=0; c<8; c++) {
                                        if(board[r][c] instanceof King && board[r][c].isWhite == isWhiteTurn) {
                                            inCheck = isSquareAttacked(r, c, !isWhiteTurn);
                                        }
                                    }
                                }

                                if (inCheck) {
                                    if (!hasLegalMoves(isWhiteTurn)) {
                                        gameOver = true;
                                        gameTimer.stop();
                                        statusLabel.setText("Checkmate! " + (isWhiteTurn ? "Black" : "White") + " Wins!");
                                        statusLabel.setForeground(Color.RED);
                                    } else {
                                        statusLabel.setText("Check! " + (isWhiteTurn ? "White" : "Black") + "'s Turn");
                                    }
                                } else {
                                    if (!hasLegalMoves(isWhiteTurn)) {
                                        gameOver = true;
                                        gameTimer.stop();
                                        statusLabel.setText("Stalemate! Draw.");
                                    } else {
                                        statusLabel.setText((isWhiteTurn ? "White" : "Black") + "'s Turn");
                                    }
                                }
                            } else {
                                selectedPiece = null;
                                selectedRow = -1;
                                selectedCol = -1;
                            }
                        }
                        repaint();
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            for (int row = 0; row < BOARD_SIZE; row++) {
                for (int col = 0; col < BOARD_SIZE; col++) {
                    boolean isLight = (row + col) % 2 == 0;
                    g.setColor(isLight ? new Color(240, 217, 181) : new Color(181, 136, 99));
                    g.fillRect(col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);

                    if (row == selectedRow && col == selectedCol) {
                        g.setColor(new Color(255, 255, 0, 100));
                        g.fillRect(col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                    }
                    
                    if (selectedPiece != null) {
                         if (canMove(selectedPiece, selectedRow, selectedCol, row, col) 
                             && isMoveSafe(selectedRow, selectedCol, row, col)) {
                             g.setColor(new Color(0, 255, 0, 50));
                             g.fillRect(col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                         }
                    }

                    Piece p = board[row][col];
                    if (p != null) {
                        g.setFont(new Font("SansSerif", Font.BOLD, 60));
                        g.setColor(p.isWhite ? Color.WHITE : Color.BLACK);
                        g.drawString(p.symbol, col * TILE_SIZE + 15, row * TILE_SIZE + 65);
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChessGame().setVisible(true));
    }
}

//Piece Classes

abstract class Piece {
    boolean isWhite;
    String symbol;
    boolean hasMoved = false;

    public Piece(boolean isWhite) { this.isWhite = isWhite; }
    public abstract boolean isValidPattern(int r1, int c1, int r2, int c2, Piece[][] board);
}

class King extends Piece {
    public King(boolean isWhite) { super(isWhite); symbol = isWhite ? "♔" : "♚"; }
    @Override
    public boolean isValidPattern(int r1, int c1, int r2, int c2, Piece[][] board) {
        return Math.abs(r1 - r2) <= 1 && Math.abs(c1 - c2) <= 1;
    }
}

class Queen extends Piece {
    public Queen(boolean isWhite) { super(isWhite); symbol = isWhite ? "♕" : "♛"; }
    @Override
    public boolean isValidPattern(int r1, int c1, int r2, int c2, Piece[][] board) {
        return (Math.abs(r1 - r2) == Math.abs(c1 - c2)) || (r1 == r2 || c1 == c2);
    }
}

class Rook extends Piece {
    public Rook(boolean isWhite) { super(isWhite); symbol = isWhite ? "♖" : "♜"; }
    @Override
    public boolean isValidPattern(int r1, int c1, int r2, int c2, Piece[][] board) {
        return r1 == r2 || c1 == c2;
    }
}

class Bishop extends Piece {
    public Bishop(boolean isWhite) { super(isWhite); symbol = isWhite ? "♗" : "♝"; }
    @Override
    public boolean isValidPattern(int r1, int c1, int r2, int c2, Piece[][] board) {
        return Math.abs(r1 - r2) == Math.abs(c1 - c2);
    }
}

class Knight extends Piece {
    public Knight(boolean isWhite) { super(isWhite); symbol = isWhite ? "♘" : "♞"; }
    @Override
    public boolean isValidPattern(int r1, int c1, int r2, int c2, Piece[][] board) {
        int dr = Math.abs(r1 - r2);
        int dc = Math.abs(c1 - c2);
        return (dr == 2 && dc == 1) || (dr == 1 && dc == 2);
    }
}

class Pawn extends Piece {
    public Pawn(boolean isWhite) { super(isWhite); symbol = isWhite ? "♙" : "♟"; }
    @Override
    public boolean isValidPattern(int r1, int c1, int r2, int c2, Piece[][] board) {
        int direction = isWhite ? -1 : 1;
        if (c1 == c2 && r2 == r1 + direction && board[r2][c2] == null) return true;
        if (c1 == c2 && r2 == r1 + 2 * direction && r1 == (isWhite ? 6 : 1) && board[r2][c2] == null && board[r1 + direction][c2] == null) return true;
        if (Math.abs(c1 - c2) == 1 && r2 == r1 + direction && board[r2][c2] != null) return true;
        return false;
    }
}