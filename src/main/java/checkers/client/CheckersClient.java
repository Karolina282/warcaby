package checkers.client;

import checkers.model.Move;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Klient konsolowy gry w warcaby. Łączy się z serwerem, odbiera stan gry,
 * waliduje lokalnie komendy przez ConsoleInput i wysyła je do serwera.
 */
public class CheckersClient {

    public static final String DEFAULT_HOST = "localhost";
    public static final int DEFAULT_PORT = 5000;

    private final String host;
    private final int port;
    private final ConsoleView view;
    private final ConsoleInput input;
    private final Readable userInputSource;

    public CheckersClient(String host, int port, ConsoleView view, ConsoleInput input) {
        this(host, port, view, input, new InputStreamReader(System.in, StandardCharsets.UTF_8));
    }

    /** Konstruktor ułatwiający testowanie klienta z podstawionym źródłem wejścia. */
    CheckersClient(String host, int port, ConsoleView view, ConsoleInput input, Readable userInputSource) {
        if (host == null || view == null || input == null || userInputSource == null) {
            throw new IllegalArgumentException("Argumenty klienta nie mogą być null");
        }
        this.host = host;
        this.port = port;
        this.view = view;
        this.input = input;
        this.userInputSource = userInputSource;
    }

    /** Uruchamia klienta i obsługuje pętlę wprowadzania ruchów przez gracza. */
    public void start() throws IOException {
        AtomicBoolean connected = new AtomicBoolean(true);

        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     socket.getOutputStream(), true, StandardCharsets.UTF_8);
             Scanner scanner = new Scanner(userInputSource)) {

            view.printMessage("Połączono z serwerem " + host + ":" + port + ". Oczekiwanie na drugiego gracza...");

            ServerListener listener = new ServerListener(in, view, () -> {
                connected.set(false);
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            });

            Thread listenerThread = new Thread(listener, "Server-Listener");
            listenerThread.setDaemon(true);
            listenerThread.start();

            while (connected.get() && scanner.hasNextLine()) {
                String rawLine = scanner.nextLine();

                if (input.isQuitCommand(rawLine)) {
                    out.println("QUIT");
                    listener.stop();
                    break;
                }

                try {
                    Move move = input.parseMove(rawLine);
                    out.println(move.toString());
                } catch (IllegalArgumentException e) {
                    view.printMessage("[BŁĄD] " + e.getMessage());
                }
            }
        }
    }

    /** Punkt startowy klienta warcabów. */
    public static void main(String[] args) {
        String host = (args.length > 0) ? args[0] : DEFAULT_HOST;
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : DEFAULT_PORT;

        CheckersClient client = new CheckersClient(host, port, new ConsoleView(), new ConsoleInput());
        try {
            client.start();
        } catch (IOException e) {
            System.err.println("Nie udało się połączyć z serwerem: " + e.getMessage());
        }
    }
}