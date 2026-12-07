package checkers.model;

/**
 * Pion jednego z graczy
 * W iteracji - zwykłe piony
 */
public class Piece {

    private final Color color;

    public Piece(Color color) {
        this.color = color;
    }

    public Color getColor() {
        return color;
    }
}
