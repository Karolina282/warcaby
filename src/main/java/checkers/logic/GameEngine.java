package checkers.logic;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Interfejs gry, przez który serwer wykonuje ruchy i sprawdza stan rozgrywki,
 * nie znając jej wewnętrznej budowy
 * GameEngine
 */
public interface GameEngine {
    MoveResult makeMove(Color player, Move move); // spróbuj wykonać ruch

    void resign(Color player); // gracz się poddaje

    Board getBoard(); // plansza do wysłania graczom

    Color getCurrentPlayer(); // czyja tura

    boolean isFinished(); // czy gra się skończyła

    Color getWinner(); // zwycięzca albo null

    void addListener(GameListener listener); // zapisz obserwatora

    /**
     * Wszystkie legalne ruchy gracza z przymusem bicia maksymalnego
     * Korzystają z tego bot, podświetlanie w GUI i wykrywanie blokady
     * Domyślna wersja zwraca pustą listę, dopóki Game nie użyje ClassicRules
     */
    default List<Move> getLegalMoves(Color player) {
        return new ArrayList<>();
    }

    /** Powód końca gry albo null, jeśli gra trwa */
    default GameEndReason getEndReason() {
        return null;
    }

}
