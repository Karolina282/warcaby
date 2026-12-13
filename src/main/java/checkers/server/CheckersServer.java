package checkers.server;

import checkers.logic.Game;
import checkers.logic.GameEngine;
import checkers.model.BoardFactory;
import checkers.model.Color;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.Supplier;

/**
 * Główny serwer gry w warcaby. Przyjmuje połączenia klientów i paruje ich w sesje gry.
 */
public class CheckersServer {

    public static final int DEFAULT_PORT = 5000;

    private final int port;
    private final Supplier<GameEngine> engineSupplier;
    private ServerSocket serverSocket;
    private volatile boolean running;

    public CheckersServer(int port, Supplier<GameEngine> engineSupplier) {
        if (engineSupplier == null) {
            throw new IllegalArgumentException("Fabryka GameEngine nie może być null");
        }
        this.port = port;
        this.engineSupplier = engineSupplier;
    }

    /** Uruchamia serwer i w pętli paruje kolejnych dwóch graczy w rozgrywki. */
    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;
        System.out.println("Serwer warcabów nasłuchuje na porcie " + getLocalPort());

        while (running) {
            try {
                acceptAndStartSession();
            } catch (IOException e) {
                if (running) {
                    throw e;
                }
            }
        }
    }

    /** Zwraca faktyczny port, na którym nasłuchuje serwer */
    public int getLocalPort() {
        return (serverSocket != null) ? serverSocket.getLocalPort() : port;
    }

    /** Zatrzymuje serwer i zamyka gniazdo nasłuchujące. */
    public void stop() {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
            }
        }
    }

    private void acceptAndStartSession() throws IOException {
        Socket whiteSocket = serverSocket.accept();
        GameSession session = new GameSession(engineSupplier.get());
        ClientHandler whiteHandler = new ClientHandler(whiteSocket, Color.WHITE, session);
        session.registerPlayer(Color.WHITE, whiteHandler::sendMessage);

        Socket blackSocket = serverSocket.accept();
        ClientHandler blackHandler = new ClientHandler(blackSocket, Color.BLACK, session);
        session.registerPlayer(Color.BLACK, blackHandler::sendMessage);

        new Thread(whiteHandler, "Player-WHITE").start();
        new Thread(blackHandler, "Player-BLACK").start();
        session.startGame();
    }

    /**
     * Punkt startowy serwera warcabów
     */
    public static void main(String[] args) {
        int port = (args.length > 0) ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        CheckersServer server = new CheckersServer(port, () -> new Game(BoardFactory.create()));
        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Błąd uruchomienia serwera: " + e.getMessage());
        }
    }
}