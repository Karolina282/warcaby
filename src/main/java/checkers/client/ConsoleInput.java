package checkers.client;

import checkers.model.Move;

/**
 * Interpretuje polecenia wpisywane przez użytkownika w konsoli klienta.
 */
public class ConsoleInput {

    /**
     * Sprawdza, czy wpisany tekst jest poprawnym ruchem (np. "C3-D4").
     * Wykorzystuje walidację formatu z klasy Move.
     */
    public Move parseMove(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            throw new IllegalArgumentException("Wpisz ruch, np. A3-B4");
        }
        return Move.parse(rawInput);
    }

    /** Sprawdza, czy użytkownik wpisał komendę wyjścia z gry. */
    public boolean isQuitCommand(String rawInput) {
        if (rawInput == null) {
            return false;
        }
        String cmd = rawInput.trim();
        return "quit".equalsIgnoreCase(cmd) || "resign".equalsIgnoreCase(cmd);
    }
}