package checkers.logic;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.Piece;
import checkers.model.PieceType;
import checkers.model.Position;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PawnMovementTest {

    private final PieceMovement movement = new PawnMovement();

    /** Pomocnicza metoda: stawia pion danego koloru na polu, np. "C3". */
    private void put(Board board, String field, Color color) {
        board.placePiece(Position.parse(field), new Piece(color));
    }

    private Position pos(String field) {
        return Position.parse(field);
    }

    // forPiece
    @Test
    void forPieceChoosesPawnOrKing() {
        assertTrue(PieceMovement.forPiece(new Piece(Color.WHITE)) instanceof PawnMovement);
        assertTrue(PieceMovement.forPiece(new Piece(Color.WHITE, PieceType.KING)) instanceof KingMovement);
    }

    // zwykłe ruchy
    @Test
    void whiteMovesDiagonallyForward() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);

        List<Move> moves = movement.simpleMoves(board, pos("C3"), Color.WHITE);

        assertEquals(Set.of(Move.parse("C3-B4"), Move.parse("C3-D4")), new HashSet<>(moves));
    }

    @Test
    void blackMovesDiagonallyForward() {
        Board board = new Board();
        put(board, "D6", Color.BLACK);

        List<Move> moves = movement.simpleMoves(board, pos("D6"), Color.BLACK);

        assertEquals(Set.of(Move.parse("D6-C5"), Move.parse("D6-E5")), new HashSet<>(moves));
    }

    @Test
    void pawnAtEdgeHasOneMove() {
        Board board = new Board();
        put(board, "A3", Color.WHITE);

        assertEquals(List.of(Move.parse("A3-B4")), movement.simpleMoves(board, pos("A3"), Color.WHITE));
    }

    @Test
    void occupiedFieldBlocksMove() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);
        put(board, "D4", Color.BLACK);

        assertEquals(List.of(Move.parse("C3-B4")), movement.simpleMoves(board, pos("C3"), Color.WHITE));
    }

    @Test
    void noMovesFromLastRow() {
        Board board = new Board();
        put(board, "B8", Color.WHITE);

        assertTrue(movement.simpleMoves(board, pos("B8"), Color.WHITE).isEmpty());
    }

    // bicia
    @Test
    void captureForward() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);
        put(board, "D4", Color.BLACK);

        List<CaptureStep> steps = movement.captureSteps(board, pos("C3"), Color.WHITE, Set.of());

        assertEquals(List.of(new CaptureStep(pos("D4"), pos("E5"))), steps);
    }

    @Test
    void captureBackward() {
        Board board = new Board();
        put(board, "E5", Color.WHITE);
        put(board, "D4", Color.BLACK);

        List<CaptureStep> steps = movement.captureSteps(board, pos("E5"), Color.WHITE, Set.of());

        assertEquals(List.of(new CaptureStep(pos("D4"), pos("C3"))), steps);
    }

    @Test
    void captureInAllFourDirections() {
        Board board = new Board();
        put(board, "D4", Color.WHITE);
        put(board, "C3", Color.BLACK);
        put(board, "E3", Color.BLACK);
        put(board, "C5", Color.BLACK);
        put(board, "E5", Color.BLACK);

        List<CaptureStep> steps = movement.captureSteps(board, pos("D4"), Color.WHITE, Set.of());

        assertEquals(Set.of(
                new CaptureStep(pos("C3"), pos("B2")),
                new CaptureStep(pos("E3"), pos("F2")),
                new CaptureStep(pos("C5"), pos("B6")),
                new CaptureStep(pos("E5"), pos("F6"))), new HashSet<>(steps));
    }

    @Test
    void cannotCaptureOwnPiece() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);
        put(board, "D4", Color.WHITE);

        assertTrue(movement.captureSteps(board, pos("C3"), Color.WHITE, Set.of()).isEmpty());
    }

    @Test
    void occupiedLandingBlocksCapture() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);
        put(board, "D4", Color.BLACK);
        put(board, "E5", Color.BLACK);

        List<CaptureStep> steps = movement.captureSteps(board, pos("C3"), Color.WHITE, Set.of());

        assertTrue(steps.isEmpty());
    }

    @Test
    void cannotLandOutsideBoard() {
        Board board = new Board();
        put(board, "G3", Color.WHITE);
        put(board, "H4", Color.BLACK);

        assertTrue(movement.captureSteps(board, pos("G3"), Color.WHITE, Set.of()).isEmpty());
    }

    @Test
    void alreadyCapturedPieceIsSkipped() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);
        put(board, "D4", Color.BLACK);

        List<CaptureStep> steps = movement.captureSteps(board, pos("C3"), Color.WHITE, Set.of(pos("D4")));

        assertTrue(steps.isEmpty());
    }
}