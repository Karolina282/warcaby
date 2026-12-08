package checkers.server;

/**
 * Interfejs polecenia wykonywanego po stronie serwera w imieniu gracza (wzorzec Command).
 */
public interface Command {

    /** Wykonuje akcję przypisaną do danego polecenia. */
    void execute();
}