package ru.checkers.game;

import org.junit.jupiter.api.Test;
import ru.checkers.TestBoards;
import ru.checkers.model.Board;
import ru.checkers.model.Cell;
import ru.checkers.model.Color;
import ru.checkers.model.Move;
import ru.checkers.rules.Rules;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    @Test
    void moveSwitchesTurnAndCountsPly() {
        Game game = new Game();

        game.play(game.legalMoves().get(0));

        assertEquals(Color.BLACK, game.turn());
        assertEquals(1, game.ply());
        assertEquals(GameStatus.ONGOING, game.status());
    }

    @Test
    void illegalMoveIsRejected() {
        Game game = new Game();
        Move impossible = new Move(new Cell(7, 0), new Cell(0, 7), List.of());

        assertThrows(IllegalArgumentException.class, () -> game.play(impossible));
    }

    @Test
    void moveOfOtherSideIsRejected() {
        Game game = new Game();
        Move blackMove = new Rules().legalMoves(game.board(), Color.BLACK).get(0);

        assertThrows(IllegalArgumentException.class, () -> game.play(blackMove));
    }

    @Test
    void captureRemovesPiecesAndEndsGame() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                ".b......",
                "..w.....",
                TestBoards.empty(),
                TestBoards.empty());
        Game game = new Game(board, Color.WHITE);

        game.play(game.legalMoves().get(0));

        assertEquals(0, game.board().count(Color.BLACK));
        assertEquals(1, game.board().count(Color.WHITE));
        assertEquals(Color.WHITE, game.board().get(new Cell(3, 0)).getColor());
        assertEquals(GameStatus.WHITE_WINS, game.status());
    }

    @Test
    void promotionTurnsManIntoKing() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                ".w......",
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty());
        Game game = new Game(board, Color.WHITE);

        List<Event> events = game.play(game.legalMoves().get(0));

        assertTrue(game.board().get(new Cell(0, 0)).isKing(), "На последнем ряду шашка становится дамкой");
        assertTrue(events.stream().anyMatch(event -> event instanceof PromotionEvent));
    }

    @Test
    void moveEventsCarryPlyAndColor() {
        Game game = new Game();

        List<Event> events = game.play(game.legalMoves().get(0));

        assertFalse(events.isEmpty());
        assertTrue(events.get(0) instanceof MoveEvent);
        MoveEvent first = (MoveEvent) events.get(0);
        assertEquals(1, first.ply());
        assertEquals(Color.WHITE, first.color());
    }

    @Test
    void sideWithoutPiecesLoses() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                "..b.....",
                TestBoards.empty(),
                TestBoards.empty());
        Game game = new Game(board, Color.BLACK);

        game.play(game.legalMoves().get(0));

        assertEquals(GameStatus.BLACK_WINS, game.status());
        assertTrue(game.isFinished());
    }

    @Test
    void playAfterFinishThrows() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                ".b......",
                "..w.....",
                TestBoards.empty(),
                TestBoards.empty());
        Game game = new Game(board, Color.WHITE);
        game.play(game.legalMoves().get(0));
        Move anyMove = new Move(new Cell(7, 0), new Cell(6, 1), List.of());

        assertThrows(IllegalStateException.class, () -> game.play(anyMove));
    }

    @Test
    void longShuffleWithoutProgressEndsInDraw() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                "W......B");
        Game game = new Game(board, Color.WHITE);

        int guard = 0;
        while (!game.isFinished() && guard < 200) {
            game.play(game.legalMoves().get(0));
            guard++;
        }

        assertEquals(GameStatus.DRAW, game.status());
        assertEquals(Game.DRAW_PLY_LIMIT, game.ply());
    }
}
