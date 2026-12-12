package checkers.logic;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;
import checkers.model.Piece;
import checkers.model.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StandardPawnRuleTest {

    private final MoveRule rule = new StandardPawnRule();

    /** Pomocnicza metoda: stawia pion danego koloru na polu, np. "C3". */
    private void put(Board board, String field, Color color) {
        board.placePiece(Position.parse(field), new Piece(color));
    }

    @Test
    void whiteMovesOneFieldForward() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);

        MoveResult result = rule.check(board, Move.parse("C3-D4"), Color.WHITE);

        assertTrue(result.isValid());
        assertFalse(result.isCapture());
    }

    @Test
    void blackMovesOneFieldForward() {
        Board board = new Board();
        put(board, "D6", Color.BLACK);

        assertTrue(rule.check(board, Move.parse("D6-C5"), Color.BLACK).isValid());
    }

    @Test
    void cannotMoveBackwardWithoutCapture() {
        Board board = new Board();
        put(board, "D4", Color.WHITE);

        assertFalse(rule.check(board, Move.parse("D4-C3"), Color.WHITE).isValid());
    }

    @Test
    void cannotMoveFromEmptyField() {
        Board board = new Board();

        assertFalse(rule.check(board, Move.parse("C3-D4"), Color.WHITE).isValid());
    }

    @Test
    void cannotMoveOpponentPiece() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);

        assertFalse(rule.check(board, Move.parse("C3-D4"), Color.BLACK).isValid());
    }

    @Test
    void cannotMoveToOccupiedField() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);
        put(board, "D4", Color.WHITE);

        assertFalse(rule.check(board, Move.parse("C3-D4"), Color.WHITE).isValid());
    }

    @Test
    void cannotMoveStraightOrTooFar() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);

        assertFalse(rule.check(board, Move.parse("C3-C5"), Color.WHITE).isValid());
        assertFalse(rule.check(board, Move.parse("C3-F6"), Color.WHITE).isValid());
    }

    @Test
    void whiteCapturesForward() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);
        put(board, "D4", Color.BLACK);

        MoveResult result = rule.check(board, Move.parse("C3-E5"), Color.WHITE);

        assertTrue(result.isValid());
        assertTrue(result.isCapture());
        assertEquals(Position.parse("D4"), result.getCapturedPosition());
    }

    @Test
    void whiteCapturesBackward() {
        Board board = new Board();
        put(board, "E5", Color.WHITE);
        put(board, "D4", Color.BLACK);

        MoveResult result = rule.check(board, Move.parse("E5-C3"), Color.WHITE);

        assertTrue(result.isCapture());
        assertEquals(Position.parse("D4"), result.getCapturedPosition());
    }

    @Test
    void blackCapturesForward() {
        Board board = new Board();
        put(board, "F6", Color.BLACK);
        put(board, "E5", Color.WHITE);

        MoveResult result = rule.check(board, Move.parse("F6-D4"), Color.BLACK);

        assertTrue(result.isCapture());
        assertEquals(Position.parse("E5"), result.getCapturedPosition());
    }

    @Test
    void cannotJumpOverEmptyField() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);

        assertFalse(rule.check(board, Move.parse("C3-E5"), Color.WHITE).isValid());
    }

    @Test
    void cannotCaptureOwnPiece() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);
        put(board, "D4", Color.WHITE);

        assertFalse(rule.check(board, Move.parse("C3-E5"), Color.WHITE).isValid());
    }

    @Test
    void ruleDoesNotChangeBoard() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);
        put(board, "D4", Color.BLACK);

        rule.check(board, Move.parse("C3-E5"), Color.WHITE);

        assertFalse(board.isEmpty(Position.parse("C3")));
        assertFalse(board.isEmpty(Position.parse("D4")));
        assertTrue(board.isEmpty(Position.parse("E5")));
    }
}
