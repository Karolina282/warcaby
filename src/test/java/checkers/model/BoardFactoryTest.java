package checkers.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardFactoryTest {

    @Test
    void eachPlayerHasTwelvePieces() {
        Board board = BoardFactory.create();
        assertEquals(12, board.countPieces(Color.WHITE));
        assertEquals(12, board.countPieces(Color.BLACK));
    }

    @Test
    void piecesStandOnlyOnDarkFields() {
        Board board = BoardFactory.create();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Position position = new Position(row, col);
                if (!position.isDark()) {
                    assertTrue(board.isEmpty(position));
                }
            }
        }
    }

    @Test
    void whiteInRowsOneToThree() {
        Board board = BoardFactory.create();
        assertEquals(Color.WHITE, board.getPiece(Position.parse("A1")).getColor());
        assertEquals(Color.WHITE, board.getPiece(Position.parse("C3")).getColor());
        assertEquals(Color.WHITE, board.getPiece(Position.parse("H2")).getColor());
    }

    @Test
    void blackInRowsSixToEight() {
        Board board = BoardFactory.create();
        assertEquals(Color.BLACK, board.getPiece(Position.parse("B6")).getColor());
        assertEquals(Color.BLACK, board.getPiece(Position.parse("H8")).getColor());
        assertEquals(Color.BLACK, board.getPiece(Position.parse("A7")).getColor());
    }

    @Test
    void middleRowsAreEmpty() {
        Board board = BoardFactory.create();
        for (int row = 3; row <= 4; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                assertTrue(board.isEmpty(new Position(row, col)));
            }
        }
    }
}
