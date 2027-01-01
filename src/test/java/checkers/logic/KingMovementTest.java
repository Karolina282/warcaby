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

class KingMovementTest {

    private final PieceMovement movement = new KingMovement();

    private void put(Board board, String field, Color color) {
        board.placePiece(Position.parse(field), new Piece(color));
    }

    private void putKing(Board board, String field, Color color) {
        board.placePiece(Position.parse(field), new Piece(color, PieceType.KING));
    }

    private Position pos(String field) {
        return Position.parse(field);
    }

    // zwykłe ruchy
    @Test
    void kingMovesAnyDistanceInFourDirections() {
        Board board = new Board();
        putKing(board, "D4", Color.WHITE);

        List<Move> moves = movement.simpleMoves(board, pos("D4"), Color.WHITE);

        // w górę w prawo 4, w górę w lewo 3, w dół w lewo 3, w dół w prawo 3
        assertEquals(13, moves.size());
        assertTrue(moves.contains(Move.parse("D4-H8")));
        assertTrue(moves.contains(Move.parse("D4-A1")));
        assertTrue(moves.contains(Move.parse("D4-G1")));
        assertTrue(moves.contains(Move.parse("D4-A7")));
    }

    @Test
    void pieceOnDiagonalStopsMove() {
        Board board = new Board();
        putKing(board, "A1", Color.WHITE);
        put(board, "E5", Color.WHITE);

        List<Move> moves = movement.simpleMoves(board, pos("A1"), Color.WHITE);

        assertEquals(Set.of(Move.parse("A1-B2"), Move.parse("A1-C3"), Move.parse("A1-D4")), new HashSet<>(moves));
    }

    @Test
    void blackKingMovesBackwardToo() {
        Board board = new Board();
        putKing(board, "B2", Color.BLACK);

        List<Move> moves = movement.simpleMoves(board, pos("B2"), Color.BLACK);

        assertTrue(moves.contains(Move.parse("B2-H8")));
        assertTrue(moves.contains(Move.parse("B2-A1")));
    }

    // bicia
    @Test
    void captureFromDistanceWithAnyLanding() {
        Board board = new Board();
        putKing(board, "A1", Color.WHITE);
        put(board, "D4", Color.BLACK);

        List<CaptureStep> steps = movement.captureSteps(board, pos("A1"), Color.WHITE, Set.of());

        assertEquals(Set.of(
                new CaptureStep(pos("D4"), pos("E5")),
                new CaptureStep(pos("D4"), pos("F6")),
                new CaptureStep(pos("D4"), pos("G7")),
                new CaptureStep(pos("D4"), pos("H8"))), new HashSet<>(steps));
    }

    @Test
    void landingStopsAtNextPiece() {
        Board board = new Board();
        putKing(board, "A1", Color.WHITE);
        put(board, "C3", Color.BLACK);
        put(board, "F6", Color.WHITE);

        List<CaptureStep> steps = movement.captureSteps(board, pos("A1"), Color.WHITE, Set.of());

        assertEquals(Set.of(
                new CaptureStep(pos("C3"), pos("D4")),
                new CaptureStep(pos("C3"), pos("E5"))), new HashSet<>(steps));
    }

    @Test
    void twoPiecesInARowCannotBeCaptured() {
        Board board = new Board();
        putKing(board, "A1", Color.WHITE);
        put(board, "C3", Color.BLACK);
        put(board, "D4", Color.BLACK);

        assertTrue(movement.captureSteps(board, pos("A1"), Color.WHITE, Set.of()).isEmpty());
    }

    @Test
    void ownPieceBlocksCapture() {
        Board board = new Board();
        putKing(board, "A1", Color.WHITE);
        put(board, "B2", Color.WHITE);
        put(board, "D4", Color.BLACK);

        assertTrue(movement.captureSteps(board, pos("A1"), Color.WHITE, Set.of()).isEmpty());
    }

    @Test
    void alreadyCapturedPieceBlocksDiagonal() {
        Board board = new Board();
        putKing(board, "A1", Color.WHITE);
        put(board, "C3", Color.BLACK);
        put(board, "E5", Color.BLACK);

        List<CaptureStep> steps = movement.captureSteps(board, pos("A1"), Color.WHITE, Set.of(pos("C3")));

        assertTrue(steps.isEmpty());
    }

    @Test
    void captureInSeveralDirections() {
        Board board = new Board();
        putKing(board, "D4", Color.WHITE);
        put(board, "F6", Color.BLACK);
        put(board, "B2", Color.BLACK);

        List<CaptureStep> steps = movement.captureSteps(board, pos("D4"), Color.WHITE, Set.of());

        assertEquals(Set.of(
                new CaptureStep(pos("F6"), pos("G7")),
                new CaptureStep(pos("F6"), pos("H8")),
                new CaptureStep(pos("B2"), pos("A1"))), new HashSet<>(steps));
    }
}