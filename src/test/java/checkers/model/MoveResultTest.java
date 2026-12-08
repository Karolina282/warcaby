package checkers.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoveResultTest {

    @Test
    void okIsValidWithoutCapture() {
        MoveResult result = MoveResult.ok();
        assertTrue(result.isValid());
        assertFalse(result.isCapture());
        assertNull(result.getReason());
    }

    @Test
    void captureRemembersCapturedField() {
        MoveResult result = MoveResult.capture(Position.parse("D4"));
        assertTrue(result.isValid());
        assertTrue(result.isCapture());
        assertEquals(Position.parse("D4"), result.getCapturedPosition());
    }

    @Test
    void invalidHasReason() {
        MoveResult result = MoveResult.invalid("To nie twoja tura");
        assertFalse(result.isValid());
        assertEquals("To nie twoja tura", result.getReason());
    }
}
