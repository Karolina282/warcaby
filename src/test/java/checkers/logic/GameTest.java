package checkers.logic;

import checkers.model.Board;
import checkers.model.BoardFactory;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;
import checkers.model.Piece;
import checkers.model.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    /** Pomocnicza metoda: stawia pion danego koloru na polu, np. "C3" */
    private void put(Board board, String field, Color color) {
        board.placePiece(Position.parse(field), new Piece(color));
    }

    /** Pomocniczy obserwator, który liczy, ile razy go powiadomiono */
    private static class CountingListener implements GameListener {
        int moves = 0;
        int turnChanges = 0;
        int gameOvers = 0;
        Color lastWinner = null;

        @Override
        public void onMoveMade(Move move, MoveResult result) {
            moves++;
        }

        @Override
        public void onTurnChanged(Color currentPlayer) {
            turnChanges++;
        }

        @Override
        public void onGameOver(Color winner) {
            gameOvers++;
            lastWinner = winner;
        }
    }

    @Test
    void whiteStarts() {
        Game game = new Game(BoardFactory.create());
        assertEquals(Color.WHITE, game.getCurrentPlayer());
        assertFalse(game.isFinished());
        assertNull(game.getWinner());
    }

    @Test
    void correctMoveChangesTurnAndBoard() {
        Game game = new Game(BoardFactory.create());

        MoveResult result = game.makeMove(Color.WHITE, Move.parse("C3-D4"));

        assertTrue(result.isValid());
        assertEquals(Color.BLACK, game.getCurrentPlayer());
        assertTrue(game.getBoard().isEmpty(Position.parse("C3")));
        assertFalse(game.getBoard().isEmpty(Position.parse("D4")));
    }

    @Test
    void blackCannotStart() {
        Game game = new Game(BoardFactory.create());

        MoveResult result = game.makeMove(Color.BLACK, Move.parse("D6-C5"));

        assertFalse(result.isValid());
        assertEquals(Color.WHITE, game.getCurrentPlayer());
    }

    @Test
    void playersTakeTurns() {
        Game game = new Game(BoardFactory.create());
        game.makeMove(Color.WHITE, Move.parse("C3-D4"));

        assertFalse(game.makeMove(Color.WHITE, Move.parse("E3-F4")).isValid());
        assertTrue(game.makeMove(Color.BLACK, Move.parse("D6-C5")).isValid());
        assertEquals(Color.WHITE, game.getCurrentPlayer());
    }

    @Test
    void wrongMoveKeepsTurn() {
        Game game = new Game(BoardFactory.create());

        MoveResult result = game.makeMove(Color.WHITE, Move.parse("C3-C4"));

        assertFalse(result.isValid());
        assertEquals(Color.WHITE, game.getCurrentPlayer());
    }

    @Test
    void captureRemovesOpponentPiece() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);
        put(board, "D4", Color.BLACK);
        put(board, "H8", Color.BLACK);
        Game game = new Game(board);

        MoveResult result = game.makeMove(Color.WHITE, Move.parse("C3-E5"));

        assertTrue(result.isCapture());
        assertTrue(board.isEmpty(Position.parse("D4")));
        assertEquals(Color.WHITE, board.getPiece(Position.parse("E5")).getColor());
        assertEquals(1, board.countPieces(Color.BLACK));
        assertEquals(Color.BLACK, game.getCurrentPlayer());
    }

    @Test
    void capturingLastPieceWinsGame() {
        Board board = new Board();
        put(board, "C3", Color.WHITE);
        put(board, "D4", Color.BLACK);
        Game game = new Game(board);

        game.makeMove(Color.WHITE, Move.parse("C3-E5"));

        assertTrue(game.isFinished());
        assertEquals(Color.WHITE, game.getWinner());
        assertNull(game.getCurrentPlayer());
    }

    @Test
    void resignGivesWinToOpponent() {
        Game game = new Game(BoardFactory.create());

        game.resign(Color.WHITE);

        assertTrue(game.isFinished());
        assertEquals(Color.BLACK, game.getWinner());
    }

    @Test
    void noMovesAfterGameEnds() {
        Game game = new Game(BoardFactory.create());
        game.resign(Color.BLACK);

        assertFalse(game.makeMove(Color.WHITE, Move.parse("C3-D4")).isValid());
    }

    @Test
    void secondResignDoesNotChangeWinner() {
        Game game = new Game(BoardFactory.create());
        game.resign(Color.WHITE);
        game.resign(Color.BLACK);

        assertEquals(Color.BLACK, game.getWinner());
    }

    @Test
    void listenerIsNotified() {
        Game game = new Game(BoardFactory.create());
        CountingListener listener = new CountingListener();
        game.addListener(listener);

        game.makeMove(Color.WHITE, Move.parse("C3-D4"));
        game.makeMove(Color.BLACK, Move.parse("C3-D4"));
        game.resign(Color.BLACK);

        assertEquals(1, listener.moves);
        assertEquals(1, listener.turnChanges);
        assertEquals(1, listener.gameOvers);
        assertEquals(Color.WHITE, listener.lastWinner);
    }
}
