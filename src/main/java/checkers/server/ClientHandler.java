package checkers.server;

import checkers.model.Color;
import checkers.protocol.ServerMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Obsługuje połączenie sieciowe pojedynczego klienta po stronie serwera.
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final Color playerColor;
    private final GameSession session;
    private final BufferedReader in;
    private final PrintWriter out;
    private volatile boolean running = true;

    public ClientHandler(Socket socket, Color playerColor, GameSession session) throws IOException {
        if (socket == null || playerColor == null || session == null) {
            throw new IllegalArgumentException("Argumenty ClientHandler nie mogą być null");
        }
        this.socket = socket;
        this.playerColor = playerColor;
        this.session = session;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    /** Wysyła komunikat protokołu do podłączonego klienta. */
    public void sendMessage(ServerMessage message) {
        if (message != null && !socket.isClosed()) {
            out.println(message.toString());
        }
    }

    @Override
    public void run() {
        try {
            String line;
            while (running && (line = in.readLine()) != null) {
                session.handleClientInput(playerColor, line);
            }
        } catch (IOException ignored) {
            // Błąd odczytu gniazda (nagłe zerwanie połączenia)
        } finally {
            if (running) {
                session.handleClientInput(playerColor, "QUIT");
            }
            close();
        }
    }

    /** Zamyka gniazdo i strumienie tego klienta. */
    public void close() {
        running = false;
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }
}