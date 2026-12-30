package checkers.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Ruch jako ścieżka, np. A3-B4 - zwykły ruch albo pojedyncze bicie
 * albo "C3-E5-G7": bicie wielokrotne - kolejne pola, na których ląduje bierka
 * Ta klasa sprawdza tylko zapis ruchu. Czy ruch jest zgodny z zasadami,
 * sprawdza logika gry na serwerze.
 */
public class Move {

    private final List<Position> path;

    /** Ruch z jednego pola na drugie */
    public Move(Position from, Position to) {
        this(List.of(from, to));
    }

    /**
     * Ruch po ścieżce pól
     * ścieżka musi mieć co najmniej 2 pola
     */
    public Move(List<Position> path) {
        if (path == null || path.size() < 2) {
            throw new IllegalArgumentException("Ruch musi mieć co najmniej 2 pola");
        }
        this.path = List.copyOf(path);
    }

    /**
     * Zamienia tekst typu "A3-B4" albo "C3-E5-G7" (także małymi literami) na ruch.
     */
    public static Move parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Brak ruchu");
        }
        String[] parts = text.trim().split("-");
        if (parts.length < 2) {
            throw new IllegalArgumentException("Niepoprawny zapis ruchu: " + text + " (np. A3-B4 albo C3-E5-G7)");
        }
        List<Position> path = new ArrayList<>();
        for (String part : parts) {
            path.add(Position.parse(part));
        }
        return new Move(path);
    }

    /** Pole startowe - pierwsze pole ścieżki */
    public Position getFrom() {
        return path.get(0);
    }

    /** Pole końcowe - ostatnie pole ścieżki */
    public Position getTo() {
        return path.get(path.size() - 1);
    }

    /** Cała ścieżka: pole startowe, kolejne pola lądowania, pole końcowe */
    public List<Position> getPath() {
        return path;
    }

    /** O ile wierszy przesuwa się pion (może być ujemne). */
    public int getRowDiff() {
        return getTo().getRow() - getFrom().getRow();
    }

    /** O ile kolumn przesuwa się pion (może być ujemne). */
    public int getColDiff() {
        return getTo().getCol() - getFrom().getCol();
    }

    /** Zwraca zapis ruchu, np. "A3-B4", "C3-E5-G7" */
    @Override
    public String toString() {
        List<String> fields = new ArrayList<>();
        for (Position position : path) {
            fields.add(position.toString());
        }
        return String.join("-", fields);
    }

    /** Dwa ruchy są równe, jeśli mają tę samą ścieżkę pól */
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Move)) {
            return false;
        }
        Move m = (Move) other;
        return path.equals(m.path);
    }

    @Override
    public int hashCode() {
        return path.hashCode();
    }
}
