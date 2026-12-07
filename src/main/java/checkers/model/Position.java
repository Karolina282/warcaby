package checkers.model;

/**
 * Pozycja pola na planszy 8x8.
 * Wiersz 0 to rząd "1", wiersz 7 to rząd "8".
 * Kolumna 0 to "A", kolumna 7 to "H".
 * Przykład: "C3" to kolumna 2, wiersz 2.
 */
public class Position {

    private final int row;
    private final int col;

    public Position(int row, int col) {
        if (!isOnBoard(row, col)) {
            throw new IllegalArgumentException("Pole poza planszą: wiersz " + row + ", kolumna " + col);
        }
        this.row = row;
        this.col = col;
    }

    /** Sprawdza, czy podane współrzędne mieszczą się na planszy. */
    public static boolean isOnBoard(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    /** Zamienia tekst typu "C3" (albo "c3") na pozycję. */
    public static Position parse(String text) {
        if (text == null || text.trim().length() != 2) {
            throw new IllegalArgumentException("Niepoprawne pole: " + text);
        }
        String upper = text.trim().toUpperCase();
        int col = upper.charAt(0) - 'A';
        int row = upper.charAt(1) - '1';
        if (!isOnBoard(row, col)) {
            throw new IllegalArgumentException("Niepoprawne pole: " + text);
        }
        return new Position(row, col);
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    /** Ciemne pola to te, na których gramy. A1 jest ciemne. */
    public boolean isDark() {
        return (row + col) % 2 == 0;
    }

    /** Zwraca zapis pola, np. "C3". */
    @Override
    public String toString() {
        char letter = (char) ('A' + col);
        return "" + letter + (row + 1);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Position)) {
            return false;
        }
        Position p = (Position) other;
        return row == p.row && col == p.col;
    }

    /** zamienia obiekt na jedną liczbę np. C3 -> 18 */
    @Override
    public int hashCode() {
        return row * 8 + col;
    }
}
