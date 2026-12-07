package checkers.protocol;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Piece;
import checkers.model.Position;

/**
 * Zamienia stan planszy na tekst przesyłany przez sieć oraz odtwarza planszę z tekstu.
 * Format: 64 znaki (wiersze 0-7, kolumny 0-7): 'w' (biały), 'b' (czarny), '.' (puste ciemne), '_' (jasne).
 */
public class BoardSerializer {

    public static final int EXPECTED_LENGTH = Board.SIZE * Board.SIZE;

    /** Serializuje planszę do 64-znakowego napisu. */
    public String serialize(Board board) {
        if (board == null) {
            throw new IllegalArgumentException("Plansza nie może być null");
        }
        StringBuilder sb = new StringBuilder(EXPECTED_LENGTH);
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Position pos = new Position(row, col);
                sb.append(encodePosition(board, pos));
            }
        }
        return sb.toString();
    }

    /** Odtwarza obiekt Board na podstawie 64-znakowego napisu z serwera. */
    public Board deserialize(String serialized) {
        if (serialized == null || serialized.length() != EXPECTED_LENGTH) {
            throw new IllegalArgumentException("Niepoprawna długość zapisu planszy");
        }
        Board board = new Board();
        int idx = 0;
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                char symbol = serialized.charAt(idx++);
                Position pos = new Position(row, col);
                applySymbol(board, pos, symbol);
            }
        }
        return board;
    }

    private char encodePosition(Board board, Position pos) {
        if (!pos.isDark()) {
            return '_';
        }
        Piece piece = board.getPiece(pos);
        if (piece == null) {
            return '.';
        }
        return (piece.getColor() == Color.WHITE) ? 'w' : 'b';
    }

    private void applySymbol(Board board, Position pos, char symbol) {
        if (symbol == 'w') {
            board.placePiece(pos, new Piece(Color.WHITE));
        } else if (symbol == 'b') {
            board.placePiece(pos, new Piece(Color.BLACK));
        } else if (symbol != '.' && symbol != '_') {
            throw new IllegalArgumentException("Nieznany symbol pola: " + symbol);
        }
    }
}