package checkers.server;

import checkers.logic.GameEngine;
import checkers.logic.GameListener;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;
import checkers.protocol.BoardSerializer;
import checkers.protocol.MessageType;
import checkers.protocol.ServerMessage;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Zarządza pojedynczą rozgrywką dwóch graczy po stronie serwera.
 * Nasłuchuje zdarzeń z GameEngine (Observer) i rozsyła komunikaty protokołu do graczy.
 */
public class GameSession implements GameListener {

    private final GameEngine gameEngine;
    private final CommandParser commandParser;
    private final BoardSerializer boardSerializer;
    private final Map<Color, Consumer<ServerMessage>> playerSenders = new EnumMap<>(Color.class);

    public GameSession(GameEngine gameEngine) {
        if (gameEngine == null) {
            throw new IllegalArgumentException("GameEngine nie może być null");
        }
        this.gameEngine = gameEngine;
        this.commandParser = new CommandParser(gameEngine);
        this.boardSerializer = new BoardSerializer();
        this.gameEngine.addListener(this);
    }

    /** Rejestruje kanał wysyłania wiadomości dla gracza o danym kolorze. */
    public void registerPlayer(Color color, Consumer<ServerMessage> sender) {
        if (color == null || sender == null) {
            throw new IllegalArgumentException("Kolor i nadawca nie mogą być null");
        }
        playerSenders.put(color, sender);
        sender.accept(ServerMessage.welcome(color));
    }

    /** Rozpoczyna grę, wysyłając obu graczom początkową planszę i informację o turze. */
    public synchronized void startGame() {
        broadcastBoard();
        // Gracz mógł już wyjść przed startem – wtedy gra jest zakończona i nie ma czyjej tury ogłaszać.
        if (!gameEngine.isFinished()) {
            broadcast(new ServerMessage(MessageType.TURN, gameEngine.getCurrentPlayer().name()));
        }
    }

    /** Rozłączenie gracza traktujemy jak poddanie (jeśli gra jeszcze trwa). */
    public synchronized void handlePlayerDisconnected(Color playerColor) {
        if (!gameEngine.isFinished()) {
            gameEngine.resign(playerColor);
        }
    }

    /** Przetwarza polecenie tekstowe odebrane od konkretnego gracza. */
    public synchronized void handleClientInput(Color playerColor, String rawLine) {
        if (gameEngine.isFinished()) {
            sendTo(playerColor, new ServerMessage(MessageType.ERROR, "Gra została już zakończona"));
            return;
        }
        try {
            Command command = commandParser.parse(playerColor, rawLine);
            command.execute();
        } catch (IllegalArgumentException e) {
            sendTo(playerColor, new ServerMessage(MessageType.ERROR, e.getMessage()));
        }
    }

    @Override
    public void onMoveMade(Move move, MoveResult result) {
        String info = (result != null && result.isCapture())
                ? "Wykonano bicie: " + move + " (zbito pion na polu " + result.getCapturedPosition() + ")"
                : "Wykonano ruch: " + move;
        broadcast(new ServerMessage(MessageType.INFO, info));
        broadcastBoard();
    }

    @Override
    public void onTurnChanged(Color currentPlayer) {
        broadcast(new ServerMessage(MessageType.TURN, currentPlayer.name()));
    }

    @Override
    public void onGameOver(Color winner) {
        String text = (winner == null) ? "Remis" : "Wygrywa gracz: " + winner.name();
        broadcast(new ServerMessage(MessageType.INFO, "KONIEC GRY! " + text));
    }

    private void broadcastBoard() {
        String serialized = boardSerializer.serialize(gameEngine.getBoard());
        broadcast(new ServerMessage(MessageType.BOARD, serialized));
    }

    private void broadcast(ServerMessage message) {
        for (Consumer<ServerMessage> sender : playerSenders.values()) {
            sender.accept(message);
        }
    }

    private void sendTo(Color color, ServerMessage message) {
        Consumer<ServerMessage> sender = playerSenders.get(color);
        if (sender != null) {
            sender.accept(message);
        }
    }
}