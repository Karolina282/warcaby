package checkers.server.bot;

import checkers.logic.GameEndReason;
import checkers.model.Color;
import checkers.model.Move;
import checkers.protocol.MessageType;
import checkers.protocol.ServerMessage;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BotPlayerTest {

    private final BlockingQueue<String> sentMoves = new LinkedBlockingQueue<>();
    private final MoveStrategy firstMove = moves -> moves.get(0);

    @Test
    void shouldSendChosenMoveOnItsTurn() throws InterruptedException {
        BotPlayer bot = createBot(List.of(Move.parse("B6-A5"), Move.parse("D6-C5")));

        bot.accept(turn(Color.BLACK));

        assertEquals("B6-A5", waitForMove());
    }

    @Test
    void shouldMoveOncePerTurn() throws InterruptedException {
        BotPlayer bot = createBot(List.of(Move.parse("B6-A5")));

        bot.accept(turn(Color.BLACK));
        bot.accept(turn(Color.WHITE));
        bot.accept(turn(Color.BLACK));

        assertEquals("B6-A5", waitForMove());
        assertEquals("B6-A5", waitForMove());
        assertNoMove();
    }

    @Test
    void shouldIgnoreOpponentTurnAndOtherMessages() throws InterruptedException {
        BotPlayer bot = createBot(List.of(Move.parse("B6-A5")));

        bot.accept(turn(Color.WHITE));
        bot.accept(ServerMessage.welcome(Color.BLACK));
        bot.accept(new ServerMessage(MessageType.INFO, "Wykonano ruch: A3-B4"));

        assertNoMove();
    }

    @Test
    void shouldNotSendAnythingWithoutLegalMoves() throws InterruptedException {
        BotPlayer bot = createBot(List.of());

        bot.accept(turn(Color.BLACK));

        assertNoMove();
    }

    @Test
    void shouldNotMoveAfterGameOver() throws InterruptedException {
        BotPlayer bot = createBot(List.of(Move.parse("B6-A5")));

        bot.accept(ServerMessage.gameOver(Color.BLACK, GameEndReason.RESIGNATION));
        bot.accept(turn(Color.BLACK));

        assertNoMove();
    }

    @Test
    void shouldMoveInSeparateThread() throws InterruptedException {
        BlockingQueue<Thread> threads = new LinkedBlockingQueue<>();
        BotPlayer bot = new BotPlayer(Color.BLACK, () -> List.of(Move.parse("B6-A5")), firstMove,
                move -> threads.add(Thread.currentThread()), 0);

        bot.accept(turn(Color.BLACK));

        Thread botThread = threads.poll(2, TimeUnit.SECONDS);
        assertEquals("Bot", botThread.getName());
        assertNotEquals(Thread.currentThread(), botThread);
    }

    @Test
    void shouldRejectNullArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> new BotPlayer(null, List::of, firstMove, sentMoves::add, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new BotPlayer(Color.BLACK, null, firstMove, sentMoves::add, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new BotPlayer(Color.BLACK, List::of, null, sentMoves::add, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new BotPlayer(Color.BLACK, List::of, firstMove, null, 0));
    }

    /** Bot grający czarnymi, bez przerwy przed ruchem. */
    private BotPlayer createBot(List<Move> legalMoves) {
        return new BotPlayer(Color.BLACK, () -> legalMoves, firstMove, sentMoves::add, 0);
    }

    private ServerMessage turn(Color color) {
        return new ServerMessage(MessageType.TURN, color.name());
    }

    private String waitForMove() throws InterruptedException {
        return sentMoves.poll(2, TimeUnit.SECONDS);
    }

    private void assertNoMove() throws InterruptedException {
        assertNull(sentMoves.poll(200, TimeUnit.MILLISECONDS));
    }
}