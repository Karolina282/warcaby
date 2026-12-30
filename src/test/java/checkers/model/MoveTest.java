package checkers.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

class MoveTest {

    @Test
    void parseReadsFromAndTo() {
        Move move = Move.parse("A3-B4");
        assertEquals(Position.parse("A3"), move.getFrom());
        assertEquals(Position.parse("B4"), move.getTo());
    }

    @Test
    void parseAcceptsLowercaseAndSpaces() {
        Move move = Move.parse("  c3-d4 ");
        assertEquals("C3-D4", move.toString());
    }

    @Test
    void parseReadsMultiCapturePath() {
        Move move = Move.parse("C3-E5-G7");

        assertEquals(List.of(Position.parse("C3"), Position.parse("E5"), Position.parse("G7")), move.getPath());
        assertEquals(Position.parse("C3"), move.getFrom());
        assertEquals(Position.parse("G7"), move.getTo());
        assertEquals("C3-E5-G7", move.toString());
    }

    @Test
    void parseRejectsWrongFormat() {
        assertThrows(IllegalArgumentException.class, () -> Move.parse("A3B4"));
        assertThrows(IllegalArgumentException.class, () -> Move.parse("A3-"));
        assertThrows(IllegalArgumentException.class, () -> Move.parse("-B4"));
        assertThrows(IllegalArgumentException.class, () -> Move.parse("A3--B4"));
        assertThrows(IllegalArgumentException.class, () -> Move.parse("A3-Z9"));
        assertThrows(IllegalArgumentException.class, () -> Move.parse(null));
    }

    @Test
    void pathMustHaveAtLeastTwoFields() {
        assertThrows(IllegalArgumentException.class, () -> new Move(List.of(Position.parse("A3"))));
        assertThrows(IllegalArgumentException.class, () -> new Move(null));
    }

    @Test
    void differencesBetweenFields() {
        Move move = Move.parse("C3-E5");
        assertEquals(2, move.getRowDiff());
        assertEquals(2, move.getColDiff());

        Move back = Move.parse("D6-C5");
        assertEquals(-1, back.getRowDiff());
        assertEquals(-1, back.getColDiff());
    }

    @Test
    void movesWithSamePathAreEqual() {
        assertEquals(Move.parse("C3-E5-G7"), Move.parse("c3-e5-g7"));
        assertEquals(Move.parse("C3-E5").hashCode(), Move.parse("C3-E5").hashCode());
        assertEquals(new Move(Position.parse("A3"), Position.parse("B4")), Move.parse("A3-B4"));
    }

    @Test
    void movesWithDifferentPathAreNotEqual() {
        assertNotEquals(Move.parse("C3-E5"), Move.parse("C3-E5-G7"));
        assertNotEquals(Move.parse("C3-D4"), Move.parse("C3-B4"));
    }
}
