package checkers.protocol;

/**
 * Typ komunikatu przesyłanego w protokole tekstowym klient-serwer.
 */
public enum MessageType {
    WELCOME,
    BOARD,
    TURN,
    MOVES,
    INFO,
    ERROR,
    GAME_OVER
}