package checkers.server;

import checkers.model.Color;
import checkers.protocol.ServerMessage;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClientHandlerTest {

    @Test
    void shouldForwardIncomingMoveAndSendMessagesToClient() throws Exception {
        FakeGameEngine engine = new FakeGameEngine();
        GameSession session = new GameSession(engine);

        try (ServerSocket serverSocket = new ServerSocket(0);
             Socket clientSocket = new Socket("localhost", serverSocket.getLocalPort());
             Socket serverSideSocket = serverSocket.accept();
             BufferedReader clientIn = new BufferedReader(
                     new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter clientOut = new PrintWriter(
                     clientSocket.getOutputStream(), true, StandardCharsets.UTF_8)) {

            ClientHandler handler = new ClientHandler(serverSideSocket, Color.WHITE, session);
            Thread handlerThread = new Thread(handler);
            handlerThread.setDaemon(true);
            handlerThread.start();

            handler.sendMessage(ServerMessage.welcome(Color.WHITE));
            assertEquals("WELCOME WHITE", clientIn.readLine());

            clientOut.println("A3-B4");
            // Krótkie oczekiwanie, aż wątek handlera zdąży odczytać linię przed zamknięciem
            for (int i = 0; i < 50 && engine.lastMove == null; i++) {
                Thread.sleep(10);
            }
            handler.close();
            handlerThread.join(1000);

            assertEquals(Color.WHITE, engine.lastPlayer);
            assertEquals("A3-B4", engine.lastMove.toString());
        }
    }

    @Test
    void shouldResignPlayerWhenSocketDisconnectsUnexpectedly() throws Exception {
        FakeGameEngine engine = new FakeGameEngine();
        GameSession session = new GameSession(engine);

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            Socket clientSocket = new Socket("localhost", serverSocket.getLocalPort());
            Socket serverSideSocket = serverSocket.accept();

            ClientHandler handler = new ClientHandler(serverSideSocket, Color.BLACK, session);
            Thread handlerThread = new Thread(handler);
            handlerThread.setDaemon(true);
            handlerThread.start();

            clientSocket.close();
            handlerThread.join(1000);

            assertEquals(Color.BLACK, engine.resignedPlayer);
        }
    }

    @Test
    void shouldRejectNullArguments() throws Exception {
        GameSession session = new GameSession(new FakeGameEngine());
        try (ServerSocket serverSocket = new ServerSocket(0);
             Socket clientSocket = new Socket("localhost", serverSocket.getLocalPort());
             Socket serverSideSocket = serverSocket.accept()) {

            assertThrows(IllegalArgumentException.class,
                    () -> new ClientHandler(null, Color.WHITE, session));
            assertThrows(IllegalArgumentException.class,
                    () -> new ClientHandler(serverSideSocket, null, session));
            assertThrows(IllegalArgumentException.class,
                    () -> new ClientHandler(serverSideSocket, Color.WHITE, null));
        }
    }
}