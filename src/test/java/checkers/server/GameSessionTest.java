package checkers.server;

import checkers.model.Color;
import checkers.model.MoveResult;
import checkers.model.Position;
import checkers.protocol.MessageType;
import checkers.protocol.ServerMessage;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSessionTest {

    @Test
    void shouldHandleStartMovesErrorsAndResign() {
        FakeGameEngine engine = new FakeGameEngine();
        GameSession session = new GameSession(engine);

        List<ServerMessage> whiteInbox = new ArrayList<>();
        List<ServerMessage> blackInbox = new ArrayList<>();

        session.registerPlayer(Color.WHITE, whiteInbox::add);
        session.registerPlayer(Color.BLACK, blackInbox::add);
        session.startGame();

        assertEquals("WELCOME WHITE", whiteInbox.get(0).toString());
        assertEquals("WELCOME BLACK", blackInbox.get(0).toString());
        assertEquals(MessageType.BOARD, whiteInbox.get(1).getType());
        assertEquals("TURN WHITE", whiteInbox.get(2).toString());

        // Błędny ruch wysyła ERROR tylko do autora ruchu
        engine.nextResult = MoveResult.invalid("Ruch musi być po przekątnej");
        session.handleClientInput(Color.WHITE, "A3-A4");
        assertEquals("ERROR Ruch musi być po przekątnej", whiteInbox.get(whiteInbox.size() - 1).toString());

        // Poprawne bicie aktualizuje planszę i zmienia turę
        engine.nextResult = MoveResult.capture(Position.parse("B4"));
        session.handleClientInput(Color.WHITE, "A3-C5");
        assertTrue(blackInbox.stream().anyMatch(m -> m.getPayload().contains("Wykonano bicie: A3-C5")));
        assertEquals("TURN BLACK", blackInbox.get(blackInbox.size() - 1).toString());

        // Poddanie kończy grę
        session.handleClientInput(Color.WHITE, "QUIT");
        assertTrue(blackInbox.stream().anyMatch(m -> m.getType() == MessageType.INFO && m.getPayload().contains("BLACK")));
    }
}