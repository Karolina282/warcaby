package checkers.logic;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.Piece;
import checkers.model.PieceType;
import checkers.model.Position;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CaptureFinderTest {

    private final CaptureFinder finder = new CaptureFinder();
    private final Board board = new Board();

    @Test
    void shouldReturnNothingWhenThereIsNoCapture() {
        putPawns(Color.WHITE, "C3");
        putPawns(Color.BLACK, "E7");

        assertTrue(find("C3").isEmpty());
    }

    @Test
    void shouldFindSingleCapture() {
        putPawns(Color.WHITE, "C3");
        putPawns(Color.BLACK, "D4");

        assertEquals(Map.of(Move.parse("C3-E5"), positions("D4")), find("C3"));
    }

    @Test
    void shouldJoinJumpsIntoOneMove() {
        putPawns(Color.WHITE, "C3");
        putPawns(Color.BLACK, "D4", "F6");

        assertEquals(Map.of(Move.parse("C3-E5-G7"), positions("D4", "F6")), find("C3"));
    }

    @Test
    void shouldFindAllBranchesEvenShorterOnes() {
        putPawns(Color.WHITE, "C3");
        putPawns(Color.BLACK, "B4", "D4", "F6");

        assertEquals(Map.of(
                Move.parse("C3-A5"), positions("B4"),
                Move.parse("C3-E5-G7"), positions("D4", "F6")), find("C3"));
    }

    @Test
    void shouldAllowReturningToStartField() {
        putPawns(Color.WHITE, "C3");
        putPawns(Color.BLACK, "B4", "D4", "B6", "D6");

        assertEquals(Map.of(
                Move.parse("C3-E5-C7-A5-C3"), positions("D4", "D6", "B6", "B4"),
                Move.parse("C3-A5-C7-E5-C3"), positions("B4", "B6", "D6", "D4")), find("C3"));
    }

    @Test
    void pawnShouldNotBecomeKingDuringCapture() {
        putPawns(Color.WHITE, "B6");
        // Z D8 damka zbiłaby jeszcze F6, ale pion nie może.
        putPawns(Color.BLACK, "C7", "F6");

        assertEquals(Map.of(Move.parse("B6-D8"), positions("C7")), find("B6"));
    }

    @Test
    void kingShouldConsiderEveryLandingField() {
        board.placePiece(Position.parse("A1"), new Piece(Color.WHITE, PieceType.KING));
        putPawns(Color.BLACK, "C3", "F6");

        Map<Move, List<Position>> captures = find("A1");

        assertEquals(Set.of(Move.parse("A1-D4-G7"), Move.parse("A1-D4-H8"),
                Move.parse("A1-E5-G7"), Move.parse("A1-E5-H8")), captures.keySet());
        assertTrue(captures.values().stream().allMatch(positions("C3", "F6")::equals));
    }

    @Test
    void shouldNotChangeBoard() {
        putPawns(Color.WHITE, "C3");
        putPawns(Color.BLACK, "D4", "F6");
        String before = board.toKey();

        find("C3");

        assertEquals(before, board.toKey());
    }

    @Test
    void shouldRejectEmptyField() {
        assertThrows(IllegalArgumentException.class, () -> find("C3"));
    }

    private Map<Move, List<Position>> find(String from) {
        return finder.findCaptures(board, Position.parse(from));
    }

    private void putPawns(Color color, String... fields) {
        for (String field : fields) {
            board.placePiece(Position.parse(field), new Piece(color));
        }
    }

    private List<Position> positions(String... fields) {
        return List.of(fields).stream().map(Position::parse).toList();
    }
}