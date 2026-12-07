package checkers.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PieceTest {

    @Test
    void pieceRemembersItsColor() {
        assertEquals(Color.WHITE, new Piece(Color.WHITE).getColor());
        assertEquals(Color.BLACK, new Piece(Color.BLACK).getColor());
    }
}
