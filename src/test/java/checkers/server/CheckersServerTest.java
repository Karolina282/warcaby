package checkers.server;

import checkers.logic.Game;
import checkers.model.BoardFactory;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CheckersServerTest {

    @Test
    void shouldRejectNullEngineSupplier() {
        assertThrows(IllegalArgumentException.class, () -> new CheckersServer(0, null));
    }

    @Test
    void shouldPairTwoClientsAndPlayRealGameOverNetwork() throws Exception {
        CheckersServer server = startTestServer();
        int port = server.getLocalPort();

        try (Socket whiteSocket = new Socket("localhost", port);
             BufferedReader whiteIn = reader(whiteSocket);
             PrintWriter whiteOut = writer(whiteSocket);
             Socket blackSocket = new Socket("localhost", port);
             BufferedReader blackIn = reader(blackSocket)) {

            assertEquals("WELCOME WHITE", whiteIn.readLine());
            assertEquals("WELCOME BLACK", blackIn.readLine());

            assertTrue(whiteIn.readLine().startsWith("BOARD "));
            assertEquals("TURN WHITE", whiteIn.readLine());
            assertTrue(whiteIn.readLine().startsWith("MOVES"));

            assertTrue(blackIn.readLine().startsWith("BOARD "));
            assertEquals("TURN WHITE", blackIn.readLine());

            // Niepoprawny ruch zwraca ERROR
            whiteOut.println("A3-A4");
            assertTrue(whiteIn.readLine().startsWith("ERROR "));

            // Poprawny ruch otwierający białych zmienia stan gry i turę
            whiteOut.println("A3-B4");
            assertEquals("INFO Wykonano ruch: A3-B4", blackIn.readLine());
            assertTrue(blackIn.readLine().startsWith("BOARD "));
            assertEquals("TURN BLACK", blackIn.readLine());
        } finally {
            server.stop();
        }
    }

    @Test
    void shouldHandleMultipleGamesSimultaneously() throws Exception {
        CheckersServer server = startTestServer();
        int port = server.getLocalPort();

        try (Socket g1White = new Socket("localhost", port);
             BufferedReader g1WhiteIn = reader(g1White);
             Socket g1Black = new Socket("localhost", port);
             BufferedReader g1BlackIn = reader(g1Black);
             Socket g2White = new Socket("localhost", port);
             BufferedReader g2WhiteIn = reader(g2White);
             Socket g2Black = new Socket("localhost", port);
             BufferedReader g2BlackIn = reader(g2Black)) {

            assertEquals("WELCOME WHITE", g1WhiteIn.readLine());
            assertEquals("WELCOME BLACK", g1BlackIn.readLine());
            assertEquals("WELCOME WHITE", g2WhiteIn.readLine());
            assertEquals("WELCOME BLACK", g2BlackIn.readLine());
        } finally {
            server.stop();
        }
    }

    private CheckersServer startTestServer() throws InterruptedException {
        CheckersServer server = new CheckersServer(0, () -> new Game(BoardFactory.create()));
        Thread serverThread = new Thread(() -> {
            try {
                server.start();
            } catch (Exception ignored) {
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();

        while (server.getLocalPort() == 0) {
            Thread.sleep(10);
        }
        return server;
    }

    private BufferedReader reader(Socket socket) throws Exception {
        return new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
    }

    private PrintWriter writer(Socket socket) throws Exception {
        return new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }
}