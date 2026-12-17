package ru.checkers;

import org.junit.jupiter.api.Test;
import ru.checkers.game.Game;
import ru.checkers.game.GameStatus;
import ru.checkers.model.Board;
import ru.checkers.model.Cell;
import ru.checkers.model.Color;
import ru.checkers.model.Move;
import ru.checkers.players.SearchPlayer;
import ru.checkers.rules.RuleVariant;
import ru.checkers.rules.Rules;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Task3Test {


    @Test
    void internationalBoardIsTenByTen() {
        Board board = Board.initial(10);

        assertEquals(10, board.side());
        assertEquals(20, board.count(Color.WHITE));
        assertEquals(20, board.count(Color.BLACK));
        assertEquals(40, board.size());
    }

    @Test
    void internationalRulesAllowAnyCapture() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                ".b......",
                TestBoards.empty(),
                ".b.b....",
                "..w.w...",
                TestBoards.empty(),
                TestBoards.empty());

        List<Move> russian = new Rules(RuleVariant.RUSSIAN).legalMoves(board, Color.WHITE);
        List<Move> international = new Rules(RuleVariant.INTERNATIONAL).legalMoves(board, Color.WHITE);

        assertTrue(russian.stream().allMatch(move -> move.capturedCount() == 2));
        assertTrue(international.stream().anyMatch(move -> move.capturedCount() == 1));
        assertTrue(international.stream().anyMatch(move -> move.capturedCount() == 2));
    }

    @Test
    void internationalPromotesDuringCapture() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                "..b.....",
                ".w...b..",
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty());

        List<Move> international = new Rules(RuleVariant.INTERNATIONAL).legalMoves(board, Color.WHITE);

        assertTrue(international.stream().anyMatch(move ->
                move.from().equals(new Cell(2, 1))
                        && move.capturedCount() == 2
                        && move.isPromotion()));
    }

    @Test
    void russianPromotionWaitsUntilEndOfCapture() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                "..b.....",
                ".w...b..",
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty());

        List<Move> russian = new Rules(RuleVariant.RUSSIAN).legalMoves(board, Color.WHITE);

        assertEquals(1, russian.size());
        assertEquals(1, russian.get(0).capturedCount());
        assertTrue(russian.get(0).isPromotion());
    }

    @Test
    void undoRestoresPositionTurnAndRecord() {
        Game game = new Game();
        List<Cell> whiteBefore = game.board().occupiedBy(Color.WHITE);
        List<Cell> blackBefore = game.board().occupiedBy(Color.BLACK);
        Move move = game.legalMoves().get(0);

        game.play(move);
        assertEquals(1, game.record().size());
        assertTrue(game.canUndo());

        Move undone = game.undo();

        assertEquals(move, undone);
        assertEquals(Color.WHITE, game.turn());
        assertEquals(0, game.ply());
        assertTrue(game.record().isEmpty());
        assertFalse(game.canUndo());
        assertEquals(whiteBefore, game.board().occupiedBy(Color.WHITE));
        assertEquals(blackBefore, game.board().occupiedBy(Color.BLACK));
    }


    @Test
    void undoToReturnsTurnToSamePlayer() {
        Game game = new Game();
        game.play(game.legalMoves().get(0));
        game.play(game.legalMoves().get(0));
        assertEquals(2, game.ply());
        assertEquals(Color.WHITE, game.turn());

        assertTrue(game.undoTo(Color.WHITE));

        assertEquals(0, game.ply());
        assertEquals(Color.WHITE, game.turn());
        assertTrue(game.record().isEmpty());
        assertFalse(game.canUndo());
    }

    @Test
    void undoToWithoutHistoryReturnsFalse() {
        Game game = new Game();

        assertFalse(game.undoTo(Color.WHITE));
        assertFalse(game.canUndo());
    }

    @Test
    void undoWithoutHistoryThrows() {
        Game game = new Game();

        assertThrows(IllegalStateException.class, game::undo);
    }

    @Test
    void searchBotChoosesWinningCapture() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                ".b......",
                "..w.....",
                TestBoards.empty(),
                TestBoards.empty());
        Game game = new Game(board, Color.WHITE, new Rules());
        Move move = new SearchPlayer("бот", 3).chooseMove(game, game.legalMoves());

        assertTrue(game.legalMoves().contains(move));
        game.play(move);
        assertEquals(GameStatus.WHITE_WINS, game.status());
    }

    @Test
    void copyKeepsOriginalUntouched() {
        Game game = new Game();
        Game copy = game.copy();

        copy.play(copy.legalMoves().get(0));

        assertEquals(0, game.ply());
        assertEquals(1, copy.ply());
    }
}
