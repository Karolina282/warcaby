package checkers.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class BoardTest {

    @Test
    void newBoardIsEmpty() {
        Board board = new Board();
        assertEquals(0, board.countPieces(Color.WHITE));
        assertEquals(0, board.countPieces(Color.BLACK));
        assertTrue(board.isEmpty(Position.parse("C3")));
    }

    @Test
    void fieldKnowsItsPosition() {
        Board board = new Board();
        Position h8 = Position.parse("H8");
        assertEquals(h8, board.getField(h8).getPosition());
    }

    @Test
    void placePieceOnDarkField() {
        Board board = new Board();
        Piece piece = new Piece(Color.WHITE);

        board.placePiece(Position.parse("C3"), piece);

        assertEquals(piece, board.getPiece(Position.parse("C3")));
        assertFalse(board.isEmpty(Position.parse("C3")));
    }

    @Test
    void cannotPlacePieceOnLightField() {
        Board board = new Board();
        assertThrows(IllegalArgumentException.class,
                () -> board.placePiece(Position.parse("B1"), new Piece(Color.WHITE)));
    }

    @Test
    void movePieceChangesField() {
        Board board = new Board();
        Piece piece = new Piece(Color.WHITE);
        board.placePiece(Position.parse("C3"), piece);

        board.movePiece(Position.parse("C3"), Position.parse("D4"));

        assertTrue(board.isEmpty(Position.parse("C3")));
        assertEquals(piece, board.getPiece(Position.parse("D4")));
    }

    @Test
    void cannotMoveFromEmptyField() {
        Board board = new Board();
        assertThrows(IllegalStateException.class,
                () -> board.movePiece(Position.parse("C3"), Position.parse("D4")));
    }

    @Test
    void removePieceEmptiesField() {
        Board board = new Board();
        board.placePiece(Position.parse("C3"), new Piece(Color.BLACK));

        board.removePiece(Position.parse("C3"));

        assertNull(board.getPiece(Position.parse("C3")));
    }

    @Test
    void countPiecesByColor() {
        Board board = new Board();
        board.placePiece(Position.parse("A1"), new Piece(Color.WHITE));
        board.placePiece(Position.parse("C1"), new Piece(Color.WHITE));
        board.placePiece(Position.parse("B8"), new Piece(Color.BLACK));

        assertEquals(2, board.countPieces(Color.WHITE));
        assertEquals(1, board.countPieces(Color.BLACK));
    }

    @Test
    void copyHasSamePieces() {
        Board board = BoardFactory.create();
        board.getPiece(Position.parse("C3")).promote();

        Board copy = board.copy();

        assertEquals(board.toKey(), copy.toKey());
        assertTrue(copy.getPiece(Position.parse("C3")).isKing());
    }

    @Test
    void copyIsIndependent() {
        Board board = BoardFactory.create();
        Board copy = board.copy();

        copy.movePiece(Position.parse("C3"), Position.parse("D4"));
        copy.getPiece(Position.parse("A1")).promote();

        assertFalse(board.isEmpty(Position.parse("C3")));
        assertTrue(board.isEmpty(Position.parse("D4")));
        assertFalse(board.getPiece(Position.parse("A1")).isKing());
    }

    @Test
    void keyDescribesEveryField() {
        Board board = new Board();
        board.placePiece(Position.parse("A1"), new Piece(Color.WHITE));
        board.placePiece(Position.parse("C1"), new Piece(Color.WHITE, PieceType.KING));
        board.placePiece(Position.parse("H8"), new Piece(Color.BLACK));
        board.placePiece(Position.parse("B8"), new Piece(Color.BLACK, PieceType.KING));

        String key = board.toKey();

        assertEquals(64, key.length());
        assertEquals('w', key.charAt(0)); // A1 = wiersz 0, kolumna 0
        assertEquals('.', key.charAt(1)); // B1 puste
        assertEquals('W', key.charAt(2)); // C1 biała damka
        assertEquals('B', key.charAt(57)); // B8 = 7 * 8 + 1
        assertEquals('b', key.charAt(63)); // H8 = 7 * 8 + 7
    }

    @Test
    void keyChangesAfterMoveAndRepeatsForSameLayout() {
        Board board = BoardFactory.create();
        String start = board.toKey();

        board.movePiece(Position.parse("C3"), Position.parse("D4"));
        assertNotEquals(start, board.toKey());

        board.movePiece(Position.parse("D4"), Position.parse("C3"));
        assertEquals(start, board.toKey());
    }
}
