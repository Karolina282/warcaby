package checkers.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
}
