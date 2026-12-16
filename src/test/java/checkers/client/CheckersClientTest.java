package checkers.client;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CheckersClientTest {

    @Test
    void shouldRejectNullArguments() {
        ConsoleView view = new ConsoleView();
        ConsoleInput input = new ConsoleInput();

        assertThrows(IllegalArgumentException.class, () -> new CheckersClient(null, 5000, view, input));
        assertThrows(IllegalArgumentException.class, () -> new CheckersClient("localhost", 5000, null, input));
        assertThrows(IllegalArgumentException.class, () -> new CheckersClient("localhost", 5000, view, null));
    }

    @Test
    void shouldValidateInputLocallyAndSendNormalizedCommandsToServer() throws Exception {
        try (ServerSocket fakeServer = new ServerSocket(0)) {
            int port = fakeServer.getLocalPort();

            String simulatedUserTyping = String.join("\n",
                    "niepoprawny_ruch",
                    "a3-b4",
                    "quit"
            ) + "\n";

            CheckersClient client = new CheckersClient(
                    "localhost",
                    port,
                    new ConsoleView(),
                    new ConsoleInput(),
                    new StringReader(simulatedUserTyping)
            );

            Thread clientThread = new Thread(() -> {
                try {
                    client.start();
                } catch (Exception ignored) {
                }
            });
            clientThread.setDaemon(true);
            clientThread.start();

            try (Socket accepted = fakeServer.accept();
                 BufferedReader serverIn = new BufferedReader(
                         new InputStreamReader(accepted.getInputStream(), StandardCharsets.UTF_8))) {

                assertEquals("A3-B4", serverIn.readLine());
                assertEquals("QUIT", serverIn.readLine());
            }

            clientThread.join(1000);
        }
    }
}