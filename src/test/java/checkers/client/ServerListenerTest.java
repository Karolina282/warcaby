package checkers.client;

import checkers.model.BoardFactory;
import checkers.protocol.BoardSerializer;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServerListenerTest {

    @Test
    void shouldRejectNullArguments() {
        ConsoleView view = new ConsoleView();
        BufferedReader reader = new BufferedReader(new StringReader(""));

        assertThrows(IllegalArgumentException.class, () -> new ServerListener(null, view, null));
        assertThrows(IllegalArgumentException.class, () -> new ServerListener(reader, null, null));
    }

    @Test
    void shouldRenderAllProtocolMessagesAndTriggerDisconnectOnGameOver() {
        BoardSerializer serializer = new BoardSerializer();
        String serializedBoard = serializer.serialize(BoardFactory.create());
        String incomingStream = String.join("\n",
                "WELCOME WHITE",
                "BOARD " + serializedBoard,
                "TURN WHITE",
                "INFO Wykonano ruch: A3-B4",
                "ERROR Niedozwolony ruch",
                "INFO Koniec gry! Zwycięzca: WHITE"
        ) + "\n";

        PrintStream originalOut = System.out;
        ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputBuffer, true, StandardCharsets.UTF_8));

        try {
            AtomicBoolean disconnected = new AtomicBoolean(false);
            ServerListener listener = new ServerListener(
                    new BufferedReader(new StringReader(incomingStream)),
                    new ConsoleView(),
                    () -> disconnected.set(true)
            );

            listener.run();

            String consoleOutput = outputBuffer.toString(StandardCharsets.UTF_8);
            assertTrue(consoleOutput.contains("BIAŁYMI"));
            assertTrue(consoleOutput.contains("A B C D E F G H"));
            assertTrue(consoleOutput.contains("Tura gracza"));
            assertTrue(consoleOutput.contains("A3-B4"));
            assertTrue(consoleOutput.contains("Niedozwolony ruch"));
            assertTrue(consoleOutput.contains("Koniec gry"));
            assertTrue(disconnected.get());
        } finally {
            System.setOut(originalOut);
        }
    }
}