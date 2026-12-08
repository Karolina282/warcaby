package checkers.model;

/**
 * Wynik próby wykonania ruchu
 * Ruch może być poprawny (zwykły albo z biciem) albo odrzucony z podanym
 * powodem
 */
public class MoveResult {

    private final boolean valid;
    private final String reason;
    private final Position capturedPosition;

    private MoveResult(boolean valid, String reason, Position capturedPosition) {
        this.valid = valid;
        this.reason = reason;
        this.capturedPosition = capturedPosition;
    }

    /** Poprawny zwykły ruch, bez bicia */
    public static MoveResult ok() {
        return new MoveResult(true, null, null);
    }

    /** Poprawny ruch z biciem piona stojącego na podanym polu */
    public static MoveResult capture(Position capturedPosition) {
        return new MoveResult(true, null, capturedPosition);
    }

    /** Ruch odrzucony, z powodem do pokazania graczowi */
    public static MoveResult invalid(String reason) {
        return new MoveResult(false, reason, null);
    }

    public boolean isValid() {
        return valid;
    }

    public boolean isCapture() {
        return capturedPosition != null;
    }

    /** Powód odrzucenia ruchu albo null, jeśli ruch był poprawny */
    public String getReason() {
        return reason;
    }

    /** Pole zbitego piona albo null, jeśli nie było bicia */
    public Position getCapturedPosition() {
        return capturedPosition;
    }
}
