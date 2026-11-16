package ru.checkers.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardTest {

    @Test
    void initialPositionHasTwelvePiecesPerSide() {
        Board board = Board.initial();

        assertEquals(12, board.count(Color.WHITE));
        assertEquals(12, board.count(Color.BLACK));
        assertEquals(24, board.size());
    }

    @Test
    void initialPiecesStandOnDarkCellsOnly() {
        Board board = Board.initial();

        for (Cell cell : board.occupiedBy(Color.WHITE)) {
            assertTrue(cell.isDark(), "Белая шашка на светлой клетке: " + cell);
        }
        for (Cell cell : board.occupiedBy(Color.BLACK)) {
            assertTrue(cell.isDark(), "Чёрная шашка на светлой клетке: " + cell);
        }
    }

    @Test
    void copyDoesNotShareStateWithOriginal() {
        Board board = Board.initial();
        Cell cell = new Cell(5, 0);

        Board copy = board.copy();
        copy.remove(cell);

        assertFalse(board.isEmpty(cell), "Оригинал не должен меняться");
        assertTrue(copy.isEmpty(cell), "Копия должна быть независимой");
    }

    @Test
    void cellIsPrintedInChessNotation() {
        assertEquals("a1", new Cell(7, 0).toString());
        assertEquals("h8", new Cell(0, 7).toString());
        assertEquals("c3", new Cell(5, 2).toString());
    }

    @Test
    void cellRejectsCoordinatesOutsideBoard() {
        assertThrows(IllegalArgumentException.class, () -> new Cell(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Cell(0, 8));
    }

    @Test
    void kingAndManReportTheirKind() {
        Piece man = new Man(Color.WHITE);
        Piece king = new King(Color.BLACK);

        assertFalse(man.isKing());
        assertTrue(king.isKing());
        assertTrue(man.promote().isKing(), "Простая шашка превращается в дамку");
        assertEquals('B', king.symbol(), "Чёрная дамка печатается заглавной B");
    }

    @Test
    void removeReturnsPieceAndClearsCell() {
        Board board = Board.initial();
        Cell cell = new Cell(7, 0);

        Piece removed = board.remove(cell);

        assertEquals(Color.WHITE, removed.getColor());
        assertNull(board.get(cell));
    }
}
