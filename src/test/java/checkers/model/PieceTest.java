package checkers.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PieceTest {

    @Test
    void pieceRemembersItsColor() {
        assertEquals(Color.WHITE, new Piece(Color.WHITE).getColor());
        assertEquals(Color.BLACK, new Piece(Color.BLACK).getColor());
    }

    @Test
    void newPieceIsMan() {
        Piece piece = new Piece(Color.WHITE);
        assertEquals(PieceType.MAN, piece.getType());
        assertFalse(piece.isKing());
    }

    @Test
    void canCreateKing() {
        Piece king = new Piece(Color.BLACK, PieceType.KING);
        assertTrue(king.isKing());
        assertEquals(Color.BLACK, king.getColor());
    }

    @Test
    void promoteMakesKing() {
        Piece piece = new Piece(Color.WHITE);

        piece.promote();

        assertTrue(piece.isKing());
        assertEquals(PieceType.KING, piece.getType());
        assertEquals(Color.WHITE, piece.getColor());
    }
}