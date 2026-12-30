package checkers.model;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoveResultTest {

    @Test
    void okIsValidWithoutCapture() {
        MoveResult result = MoveResult.ok();
        assertTrue(result.isValid());
        assertFalse(result.isCapture());
        assertNull(result.getReason());
        assertEquals(0, result.getCapturedCount());
        assertTrue(result.getCapturedPositions().isEmpty());
    }

    @Test
    void captureRemembersCapturedField() {
        MoveResult result = MoveResult.capture(Position.parse("D4"));
        assertTrue(result.isValid());
        assertTrue(result.isCapture());
        assertEquals(Position.parse("D4"), result.getCapturedPosition());
        assertEquals(List.of(Position.parse("D4")), result.getCapturedPositions());
    }

    @Test
    void multiCaptureRemembersAllFieldsInOrder() {
        List<Position> captured = List.of(Position.parse("D4"), Position.parse("F6"));

        MoveResult result = MoveResult.capture(captured);

        assertTrue(result.isValid());
        assertTrue(result.isCapture());
        assertEquals(2, result.getCapturedCount());
        assertEquals(captured, result.getCapturedPositions());
        assertEquals(Position.parse("D4"), result.getCapturedPosition());
    }

    @Test
    void captureNeedsAtLeastOnePiece() {
        assertThrows(IllegalArgumentException.class, () -> MoveResult.capture(List.of()));
        assertThrows(IllegalArgumentException.class, () -> MoveResult.capture((List<Position>) null));
    }

    @Test
    void invalidHasReason() {
        MoveResult result = MoveResult.invalid("To nie twoja tura");
        assertFalse(result.isValid());
        assertEquals("To nie twoja tura", result.getReason());
    }
}
