package checkers.client;

import checkers.model.Board;
import checkers.model.Color;
import checkers.protocol.BoardSerializer;
import checkers.protocol.ServerMessage;

import java.io.BufferedReader;
import java.io.IOException;

/**
 * Nasłuchuje w osobnym wątku wiadomości wysyłanych przez serwer i aktualizuje widok konsoli.
 */
public class ServerListener implements Runnable {

    private final BufferedReader in;
    private final ConsoleView view;
    private final Runnable onDisconnect;
    private final BoardSerializer boardSerializer = new BoardSerializer();
    private volatile boolean running = true;

    public ServerListener(BufferedReader in, ConsoleView view, Runnable onDisconnect) {
        if (in == null || view == null) {
            throw new IllegalArgumentException("Strumień wejściowy i widok nie mogą być null");
        }
        this.in = in;
        this.view = view;
        this.onDisconnect = onDisconnect;
    }

    @Override
    public void run() {
        try {
            String line;
            while (running && (line = in.readLine()) != null) {
                handleMessage(ServerMessage.parse(line));
            }
        } catch (IOException e) {
            if (running) {
                view.printMessage("[BŁĄD] Utracono połączenie z serwerem.");
            }
        } finally {
            running = false;
            if (onDisconnect != null) {
                onDisconnect.run();
            }
        }
    }

    /** Zatrzymuje nasłuchiwanie wiadomości z serwera. */
    public void stop() {
        running = false;
    }

    private void handleMessage(ServerMessage message) {
        switch (message.getType()) {
            case WELCOME -> {
                Color color = Color.valueOf(message.getPayload());
                String label = (color == Color.WHITE) ? "BIAŁYMI (w)" : "CZARNYMI (b)";
                view.printMessage("Witaj w grze! Grasz pionami: " + label);
            }
            case BOARD -> {
                Board board = boardSerializer.deserialize(message.getPayload());
                view.printBoard(board);
            }
            case TURN -> {
                Color currentTurn = Color.valueOf(message.getPayload());
                String label = (currentTurn == Color.WHITE) ? "BIAŁYCH (w)" : "CZARNYCH (b)";
                view.printMessage("Tura gracza: " + label + " — wpisz ruch (np. A3-B4) lub QUIT:");
            }
            case INFO -> {
                String info = message.getPayload();
                view.printMessage("[INFO] " + info);
                if (info.toLowerCase().contains("koniec gry") || info.toLowerCase().contains("wygra")) {
                    running = false;
                }
            }
            case ERROR -> view.printMessage("[BŁĄD] " + message.getPayload());
            case MOVE, QUIT -> {
                // Komendy klienta — serwer nie wysyła ich do gracza
            }
        }
    }
}