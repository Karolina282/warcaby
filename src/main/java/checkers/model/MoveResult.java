package checkers.model;

import java.util.List;

/**
 * Wynik próby wykonania ruchu
 * Ruch może być poprawny (zwykły albo z biciem) albo odrzucony z podanym
 * powodem
 */
public class MoveResult {

    private final boolean valid;
    private final String reason;
    private final List<Position> capturedPositions;

    private MoveResult(boolean valid, String reason, List<Position> capturedPositions) {
        this.valid = valid;
        this.reason = reason;
        this.capturedPositions = List.copyOf(capturedPositions);
    }

    /** Poprawny zwykły ruch, bez bicia */
    public static MoveResult ok() {
        return new MoveResult(true, null, List.of());
    }

    /** Poprawny ruch z biciem jednego piona stojącego na podanym polu */
    public static MoveResult capture(Position capturedPosition) {
        return new MoveResult(true, null, List.of(capturedPosition));
    }

    /**
     * Poprawny ruch z biciem wielu pionów (bicie wielokrotne), w kolejności skoków
     */
    public static MoveResult capture(List<Position> capturedPositions) {
        if (capturedPositions == null || capturedPositions.isEmpty()) {
            throw new IllegalArgumentException("Bicie musi zbić co najmniej jeden pion");
        }
        return new MoveResult(true, null, capturedPositions);
    }

    /** Ruch odrzucony, z powodem do pokazania graczowi */
    public static MoveResult invalid(String reason) {
        return new MoveResult(false, reason, List.of());
    }

    public boolean isValid() {
        return valid;
    }

    public boolean isCapture() {
        return !capturedPositions.isEmpty();
    }

    /** Powód odrzucenia ruchu albo null, jeśli ruch był poprawny */
    public String getReason() {
        return reason;
    }

    /** Pola wszystkich zbitych pionów (pusta lista jeśli nie było żadnego bicia) */
    public List<Position> getCapturedPositions() {
        return capturedPositions;
    }

    /** Ile pionów zbito w tym ruchu? */
    public int getCapturedCount() {
        return capturedPositions.size();
    }

    /** Pole pierwszego zbitego piona albo null, jeśli nie było bicia */
    public Position getCapturedPosition() {
        return isCapture() ? capturedPositions.get(0) : null;
    }
}
