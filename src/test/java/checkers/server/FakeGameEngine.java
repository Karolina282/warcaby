package checkers.server;

import checkers.logic.GameEndReason;
import checkers.logic.GameEngine;
import checkers.logic.GameListener;
import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Lekka atrapa silnika gry na potrzeby testów jednostkowych pakietu server.
 */
class FakeGameEngine implements GameEngine {

    private final List<GameListener> listeners = new ArrayList<>();
    Color lastPlayer;
    Move lastMove;
    Color resignedPlayer;
    MoveResult nextResult = MoveResult.ok();
    boolean finished;
    List<Move> legalMoves = List.of();
    GameEndReason endReason;

    @Override
    public MoveResult makeMove(Color player, Move move) {
        this.lastPlayer = player;
        this.lastMove = move;
        if (nextResult.isValid()) {
            listeners.forEach(l -> l.onMoveMade(move, nextResult));
            listeners.forEach(l -> l.onTurnChanged(player.opposite()));
        }
        return nextResult;
    }

    @Override
    public void resign(Color player) {
        this.resignedPlayer = player;
        this.finished = true;
        this.endReason = GameEndReason.RESIGNATION;
        listeners.forEach(l -> l.onGameOver(player.opposite()));
    }

    @Override
    public Board getBoard() {
        return new Board();
    }

    @Override
    public Color getCurrentPlayer() {
        return Color.WHITE;
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public Color getWinner() {
        return (resignedPlayer != null) ? resignedPlayer.opposite() : null;
    }

    @Override
    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    @Override
    public List<Move> getLegalMoves(Color player) {
        return legalMoves;
    }

    @Override
    public GameEndReason getEndReason() {
        return endReason;
    }
}