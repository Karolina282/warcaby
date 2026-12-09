package checkers.logic;

import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;

/**
 * Wzorzec Observer, który dostaje powiadomienia o ruchach,
 * zmianie tury i końcu gry
 * GameListener
 */
public interface GameListener {
    void onMoveMade(Move move, MoveResult result); // wykonano ruch

    void onTurnChanged(Color currentPlayer); // zmiana tury

    void onGameOver(Color winner); // koniec gry
}