package checkers.model;

/**
 * Kolor gracza. Białe stoją na dole planszy (rzędy 1-3) i idą w górę,
 * czarne stoją na górze (rzędy 6-8) i idą w dół.
 */
public enum Color {
    WHITE,
    BLACK;

    /** Kierunek ruchu do przodu: +1 dla białych, -1 dla czarnych. */
    public int getForwardDirection() {
        if (this == WHITE) {
            return 1;
        }
        return -1;
    }

    /** Kolor przeciwnika. */
    public Color opposite() {
        if (this == WHITE) {
            return BLACK;
        }
        return WHITE;
    }
}
