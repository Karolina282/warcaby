package checkers.client;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Piece;
import checkers.model.Position;

/**
 * Odpowiada za czytelne rysowanie planszy i komunikatów w konsoli gracza.
 */
public class ConsoleView {

    /** Buduje tekstowy widok planszy 8x8 z oznaczeniami pól A-H oraz 1-8. */
    public String formatBoard(Board board) {
        if (board == null) {
            throw new IllegalArgumentException("Plansza nie może być null");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("    A B C D E F G H\n");
        sb.append("  +-----------------+\n");
        for (int row = Board.SIZE - 1; row >= 0; row--) {
            int rank = row + 1;
            sb.append(rank).append(" | ");
            for (int col = 0; col < Board.SIZE; col++) {
                Position pos = new Position(row, col);
                sb.append(formatCell(board, pos)).append(' ');
            }
            sb.append("| ").append(rank).append('\n');
        }
        sb.append("  +-----------------+\n");
        return sb.toString();
    }

    /** Wypisuje planszę na standardowe wyjście konsoli. */
    public void printBoard(Board board) {
        System.out.println(formatBoard(board));
    }

    /** Wypisuje komunikat tekstowy dla gracza. */
    public void printMessage(String message) {
        System.out.println(message);
    }

    private char formatCell(Board board, Position pos) {
        if (!pos.isDark()) {
            return ' ';
        }
        Piece piece = board.getPiece(pos);
        if (piece == null) {
            return '.';
        }
        return (piece.getColor() == Color.WHITE) ? 'w' : 'b';
    }
}