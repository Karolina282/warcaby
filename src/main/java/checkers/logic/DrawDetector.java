package checkers.logic;

import checkers.model.Board;

/**
 * Wykrywa remis:
 * - 15 kolejnych ruchów damek obu graczy bez bicia i bez ruchu zwykłym pionem,
 * - ten sam układ planszy powtórzony trzy razy
 * Game wywołuje recordMove po każdym poprawnym ruchu.
 */
public class DrawDetector {

    /** Zapisuje wykonany ruch. board = plansza po ruchu */
    public void recordMove(Board board, boolean kingMove, boolean capture) {
    }

    /** Czy nastąpił remis */
    public boolean isDraw() {
        return false;
    }

    /** Powód remisu albo null, jeśli remisu nie ma */
    public GameEndReason getDrawReason() {
        return null;
    }
}
