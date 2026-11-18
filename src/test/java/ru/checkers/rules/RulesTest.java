package ru.checkers.rules;

import org.junit.jupiter.api.Test;
import ru.checkers.TestBoards;
import ru.checkers.model.Board;
import ru.checkers.model.Cell;
import ru.checkers.model.Color;
import ru.checkers.model.Move;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RulesTest {

    private final Rules rules = new Rules();

    @Test
    void manMovesOnlyForwardDiagonally() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                "..w.....",
                TestBoards.empty(),
                TestBoards.empty());

        List<Move> moves = rules.legalMoves(board, Color.WHITE);

        assertEquals(2, moves.size());
        assertTrue(moves.contains(new Move(new Cell(5, 2), new Cell(4, 1), List.of())));
        assertTrue(moves.contains(new Move(new Cell(5, 2), new Cell(4, 3), List.of())));
    }

    @Test
    void manCannotMoveBackwardsWhenNothingToCapture() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                "..w.....",
                TestBoards.empty(),
                TestBoards.empty());

        List<Move> moves = rules.legalMoves(board, Color.WHITE);

        assertTrue(moves.stream().allMatch(move -> move.to().row() == 4),
                "Простая шашка ходит только вперёд");
    }

    @Test
    void manCapturesBackwards() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                "..w.....",
                ".b......",
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty());

        List<Move> moves = rules.legalMoves(board, Color.WHITE);

        assertEquals(1, moves.size());
        Move capture = moves.get(0);
        assertEquals(new Cell(5, 0), capture.to());
        assertEquals(List.of(new Cell(4, 1)), capture.captured());
        assertTrue(capture.isCapture());
    }

    @Test
    void captureIsMandatoryEvenWhenQuietMovesExist() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                ".b......",
                "..w.....",
                TestBoards.empty(),
                TestBoards.empty());

        List<Move> moves = rules.legalMoves(board, Color.WHITE);

        assertEquals(1, moves.size());
        assertTrue(moves.get(0).isCapture());
        assertEquals(1, moves.get(0).capturedCount());
    }

    @Test
    void onlyLongestCaptureChainIsAllowed() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                ".b......",
                TestBoards.empty(),
                ".b.b....",
                "..w.w...",
                TestBoards.empty(),
                TestBoards.empty());

        List<Move> moves = rules.legalMoves(board, Color.WHITE);

        assertTrue(moves.stream().allMatch(move -> move.capturedCount() == 2),
                "Должны остаться только цепочки из двух взятий");
        assertTrue(moves.stream().anyMatch(move ->
                        move.from().equals(new Cell(5, 2)) && move.to().equals(new Cell(1, 2))),
                "Цепочка c3-c7 должна быть среди допустимых ходов");
    }

    @Test
    void multiJumpIsOneMoveWithAllCapturedCells() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                ".b......",
                TestBoards.empty(),
                ".b.b....",
                "..w.w...",
                TestBoards.empty(),
                TestBoards.empty());

        List<Move> moves = rules.legalMoves(board, Color.WHITE);
        Move multiJump = moves.stream()
                .filter(move -> move.to().equals(new Cell(1, 2)))
                .findFirst()
                .orElseThrow();

        assertEquals(List.of(new Cell(4, 1), new Cell(2, 1)), multiJump.captured());
        assertFalse(multiJump.isPromotion());
    }

    @Test
    void kingMovesAnyDistanceAlongDiagonal() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                "..W.....",
                TestBoards.empty(),
                TestBoards.empty());

        List<Move> moves = rules.legalMoves(board, Color.WHITE);

        assertEquals(11, moves.size(), "Дамка в центре видит 11 клеток на пустой доске");
    }

    @Test
    void kingMayLandOnAnyFreeCellBehindCapturedPiece() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                "....b...",
                TestBoards.empty(),
                "..W.....",
                TestBoards.empty(),
                TestBoards.empty());

        List<Move> moves = rules.legalMoves(board, Color.WHITE);

        assertEquals(3, moves.size(), "Три поля за побитой шашкой");
        assertTrue(moves.stream().allMatch(move -> move.to().col() > 4));
        assertTrue(moves.stream().allMatch(move -> move.captured().equals(List.of(new Cell(3, 4)))));
    }

    @Test
    void kingCannotJumpOverTwoPieces() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                "....b...",
                "...b....",
                "..W.....",
                TestBoards.empty(),
                TestBoards.empty());

        List<Move> moves = rules.legalMoves(board, Color.WHITE);

        assertTrue(moves.stream().noneMatch(move -> move.isCapture()),
                "Через две подряд стоящие шашки дамка не бьёт");
    }

    @Test
    void manGetsPromotionFlagWhenReachingLastRow() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                ".w......",
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty());

        List<Move> moves = rules.legalMoves(board, Color.WHITE);

        assertEquals(2, moves.size(), "С b7 шашка может уйти на a8 или c8");
        assertTrue(moves.stream().allMatch(Move::isPromotion));
        assertTrue(moves.stream().anyMatch(move -> move.to().equals(new Cell(0, 0))));
    }

    @Test
    void chainEndingOnLastRowPromotesOnce() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                "..b.....",
                TestBoards.empty(),
                "..b.....",
                ".w......",
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty());

        List<Move> moves = rules.legalMoves(board, Color.WHITE);

        assertEquals(1, moves.size());
        Move chain = moves.get(0);
        assertEquals(2, chain.capturedCount());
        assertTrue(chain.isPromotion(), "Превращение наступает только в конце цепочки");
        assertEquals(new Cell(0, 1), chain.to());
    }

    @Test
    void pieceWithoutAnyMoveHasNoOptions() {
        Board board = TestBoards.of(
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                TestBoards.empty(),
                "..b.....",
                ".b......",
                "w.......");

        assertTrue(rules.legalMoves(board, Color.WHITE).isEmpty());
    }
}
