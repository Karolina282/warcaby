package checkers.server.bot;

import checkers.model.Color;
import checkers.model.Move;
import checkers.protocol.MessageType;
import checkers.protocol.ServerMessage;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Bot grający po stronie serwera. Dla sesji gry wygląda jak zwykły gracz:
 * dostaje te same komunikaty i odsyła ruchy jako tekst, np. "A3-B4".
 * Ruch wykonuje w osobnym wątku, żeby nie wywoływać gry w trakcie rozsyłania komunikatów.
 */
public class BotPlayer implements Consumer<ServerMessage> {

    /** Przerwa przed ruchem, żeby człowiek zdążył zobaczyć, co się dzieje na planszy. */
    public static final long DEFAULT_DELAY_MILLIS = 500;

    private final Color color;
    private final Supplier<List<Move>> legalMoves;
    private final MoveStrategy strategy;
    private final Consumer<String> moveSender;
    private final long delayMillis;
    private final ScheduledExecutorService executor;

    /**
     * @param color       kolor, którym gra bot
     * @param legalMoves  źródło aktualnych legalnych ruchów bota
     * @param strategy    sposób wyboru ruchu
     * @param moveSender  odbiorca ruchu zapisanego jako tekst
     * @param delayMillis przerwa przed ruchem w milisekundach
     */
    public BotPlayer(Color color, Supplier<List<Move>> legalMoves, MoveStrategy strategy,
                     Consumer<String> moveSender, long delayMillis) {
        if (color == null || legalMoves == null || strategy == null || moveSender == null) {
            throw new IllegalArgumentException("Argumenty BotPlayer nie mogą być null");
        }
        this.color = color;
        this.legalMoves = legalMoves;
        this.strategy = strategy;
        this.moveSender = moveSender;
        this.delayMillis = delayMillis;
        this.executor = Executors.newSingleThreadScheduledExecutor(BotPlayer::createThread);
    }

    /** Odbiera komunikat z sesji gry. Bota interesuje tylko jego tura i koniec gry. */
    @Override
    public void accept(ServerMessage message) {
        if (message.getType() == MessageType.GAME_OVER) {
            executor.shutdown();
        } else if (isMyTurn(message) && !executor.isShutdown()) {
            executor.schedule(this::playTurn, delayMillis, TimeUnit.MILLISECONDS);
        }
    }

    private boolean isMyTurn(ServerMessage message) {
        return message.getType() == MessageType.TURN && color.name().equals(message.getPayload());
    }

    private void playTurn() {
        List<Move> moves = legalMoves.get();
        if (!moves.isEmpty()) {
            moveSender.accept(strategy.chooseMove(moves).toString());
        }
    }

    /** Wątek typu daemon nie blokuje zamknięcia serwera. */
    private static Thread createThread(Runnable task) {
        Thread thread = new Thread(task, "Bot");
        thread.setDaemon(true);
        return thread;
    }
}