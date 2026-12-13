package checkers.logic;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Wzorzec Facade: jedno wejście do całej logiki gry
 * Serwer korzysta z gry tylko przez interfejs GameEngine
 * Gra trzyma planszę, regułę ruchu, aktualny stan (State)
 * i listę obserwatorów (Observer), których powiadamia o zdarzeniach.
 */
public class Game implements GameEngine {

    private final Board board;
    private final MoveRule rule;
    private final List<GameListener> listeners = new ArrayList<>();
    private GameState state;
    private Color winner;

    /** Gra ze zwykłymi zasadami dla pionów */
    public Game(Board board) {
        this(board, new StandardPawnRule());
    }

    /** Gra z podaną regułą ruchu */
    public Game(Board board, MoveRule rule) {
        this.board = board;
        this.rule = rule;
        this.state = new WhiteTurnState();
        this.winner = null;
    }

    // Metody z interfejsu GameEngine
    @Override
    public MoveResult makeMove(Color player, Move move) {
        return state.makeMove(this, player, move);
    }

    @Override
    public void resign(Color player) {
        if (state.isFinished()) {
            return;
        }
        finish(player.opposite());
    }

    @Override
    public Board getBoard() {
        return board;
    }

    @Override
    public Color getCurrentPlayer() {
        return state.getCurrentPlayer();
    }

    @Override
    public boolean isFinished() {
        return state.isFinished();
    }

    @Override
    public Color getWinner() {
        return winner;
    }

    @Override
    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    // Metody pomocnicze dla stanów gry

    /** Sprawdza ruch regułą i, jeśli jest poprawny, wykonuje go na planszy */
    MoveResult applyMove(Color player, Move move) {
        MoveResult result = rule.check(board, move, player);
        if (!result.isValid()) {
            return result;
        }
        board.movePiece(move.getFrom(), move.getTo());
        if (result.isCapture()) {
            board.removePiece(result.getCapturedPosition());
        }
        for (GameListener listener : listeners) {
            listener.onMoveMade(move, result);
        }
        return result;
    }

    /**
     * Metoda wywoływana po poprawnym ruchu
     * Jeśli przeciwnik stracił wszystkie piony, kończy grę wygraną gracza, który
     * się ruszał
     * W przeciwnym razie przekazuje turę przeciwnikowi (zmienia stan gry) i
     * powiadamia obserwatorów
     */
    void endTurn(Color mover, GameState nextState) {
        if (board.countPieces(mover.opposite()) == 0) {
            finish(mover);
            return;
        }
        state = nextState;
        for (GameListener listener : listeners) {
            listener.onTurnChanged(state.getCurrentPlayer());
        }
    }

    /** Kończy grę z podanym zwycięzcą */
    void finish(Color winner) {
        this.winner = winner;
        this.state = new FinishedState();
        for (GameListener listener : listeners) {
            listener.onGameOver(winner);
        }
    }
}
