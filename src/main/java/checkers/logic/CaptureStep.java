package checkers.logic;

import checkers.model.Position;

/**
 * Jeden skok w biciu: nad którym polem przeskakujemy (zbity pion)
 * i na którym polu lądujemy
 * Bicie wielokrotne to kilka takich skoków po kolei
 * Z tych skoków CaptureFinder składa całe ścieżki bicia.
 */
public class CaptureStep {

    private final Position captured;
    private final Position landing;

    public CaptureStep(Position captured, Position landing) {
        this.captured = captured;
        this.landing = landing;
    }

    /** Pole zbijanego piona */
    public Position getCaptured() {
        return captured;
    }

    /** Pole, na którym bierka ląduje po skoku */
    public Position getLanding() {
        return landing;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof CaptureStep)) {
            return false;
        }
        CaptureStep s = (CaptureStep) other;
        return captured.equals(s.captured) && landing.equals(s.landing);
    }

    @Override
    public int hashCode() {
        return captured.hashCode() * 64 + landing.hashCode();
    }

    @Override
    public String toString() {
        return "skok nad " + captured + " na " + landing;
    }
}
