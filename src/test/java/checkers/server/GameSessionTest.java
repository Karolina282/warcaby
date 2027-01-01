package checkers.server;

import checkers.logic.Game;
import checkers.model.BoardFactory;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;
import checkers.model.Position;
import checkers.protocol.MessageType;
import checkers.protocol.ServerMessage;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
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
        assertTrue(blackInbox.stream().anyMatch(m -> m.toString().equals("TURN BLACK")));

        // Poddanie kończy grę
        session.handleClientInput(Color.WHITE, "QUIT");
        assertTrue(blackInbox.stream().anyMatch(m -> m.getType() == MessageType.INFO && m.getPayload().contains("BLACK")));
    }

    @Test
    void shouldNotCrashWhenPlayerQuitsBeforeGameStarts() {
        GameSession session = new GameSession(new Game(BoardFactory.create()));
        List<ServerMessage> whiteInbox = new ArrayList<>();
        session.registerPlayer(Color.WHITE, whiteInbox::add);
        session.registerPlayer(Color.BLACK, m -> { });

        session.handleClientInput(Color.WHITE, "QUIT");

        assertDoesNotThrow(session::startGame);
        assertTrue(whiteInbox.stream().noneMatch(m -> m.getType() == MessageType.TURN));
    }

    @Test
    void shouldResignOnlyOnceWhenPlayerQuitsAndThenDisconnects() {
        GameSession session = new GameSession(new Game(BoardFactory.create()));
        List<ServerMessage> whiteInbox = new ArrayList<>();
        List<ServerMessage> blackInbox = new ArrayList<>();
        session.registerPlayer(Color.WHITE, whiteInbox::add);
        session.registerPlayer(Color.BLACK, blackInbox::add);
        session.startGame();

        session.handleClientInput(Color.WHITE, "QUIT");
        session.handlePlayerDisconnected(Color.WHITE);

        assertEquals(1, blackInbox.stream().filter(m -> m.getPayload().contains("KONIEC GRY")).count());
        assertTrue(whiteInbox.stream().noneMatch(m -> m.getType() == MessageType.ERROR));
    }

    @Test
    void shouldSendLegalMovesOnlyToPlayerOnTurn() {
        FakeGameEngine engine = new FakeGameEngine();
        engine.legalMoves = List.of(Move.parse("A3-B4"), Move.parse("C3-E5-G7"));
        GameSession session = new GameSession(engine);
        List<ServerMessage> whiteInbox = new ArrayList<>();
        List<ServerMessage> blackInbox = new ArrayList<>();
        session.registerPlayer(Color.WHITE, whiteInbox::add);
        session.registerPlayer(Color.BLACK, blackInbox::add);

        session.startGame();
        assertEquals("MOVES A3-B4;C3-E5-G7", last(whiteInbox));
        assertEquals("TURN WHITE", last(blackInbox));

        session.handleClientInput(Color.WHITE, "A3-B4");
        assertEquals("TURN BLACK", last(whiteInbox));
        assertEquals("MOVES A3-B4;C3-E5-G7", last(blackInbox));
    }

    @Test
    void shouldListAllCapturedPositions() {
        FakeGameEngine engine = new FakeGameEngine();
        engine.nextResult = MoveResult.capture(List.of(Position.parse("D4"), Position.parse("F6")));
        GameSession session = new GameSession(engine);
        List<ServerMessage> blackInbox = new ArrayList<>();
        session.registerPlayer(Color.BLACK, blackInbox::add);

        session.handleClientInput(Color.WHITE, "C3-E5-G7");

        assertTrue(blackInbox.stream().anyMatch(m -> m.toString()
                .equals("INFO Wykonano bicie: C3-E5-G7 (zbite pola: D4, F6)")));
    }

    @Test
    void shouldSendGameOverWithReasonToBothPlayers() {
        GameSession session = new GameSession(new FakeGameEngine());
        List<ServerMessage> whiteInbox = new ArrayList<>();
        List<ServerMessage> blackInbox = new ArrayList<>();
        session.registerPlayer(Color.WHITE, whiteInbox::add);
        session.registerPlayer(Color.BLACK, blackInbox::add);

        session.handleClientInput(Color.WHITE, "RESIGN");

        assertEquals("GAME_OVER BLACK RESIGNATION", last(whiteInbox));
        assertEquals("GAME_OVER BLACK RESIGNATION", last(blackInbox));
    }

    private String last(List<ServerMessage> inbox) {
        return inbox.get(inbox.size() - 1).toString();
    }
}