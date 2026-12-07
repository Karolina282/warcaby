package checkers.model;

/**
 * Ruch z jednego pola na drugie, np. "A3-B4".
 * Ta klasa sprawdza tylko zapis ruchu. Czy ruch jest zgodny z zasadami,
 * sprawdza logika gry na serwerze.
 */
public class Move {

    private final Position from;
    private final Position to;

    public Move(Position from, Position to) {
        this.from = from;
        this.to = to;
    }

    /** Zamienia tekst typu "A3-B4" (albo "a3-b4") na ruch. */
    public static Move parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Brak ruchu");
        }
        String[] parts = text.trim().split("-");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Niepoprawny zapis ruchu: ");
        }
        Position from = Position.parse(parts[0]);
        Position to = Position.parse(parts[1]);
        return new Move(from, to);
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    /** O ile wierszy przesuwa się pion (może być ujemne). */
    public int getRowDiff() {
        return to.getRow() - from.getRow();
    }

    /** O ile kolumn przesuwa się pion (może być ujemne). */
    public int getColDiff() {
        return to.getCol() - from.getCol();
    }

    /** Zwraca zapis ruchu, np. "A3-B4". */
    @Override
    public String toString() {
        return from + "-" + to;
    }
}
