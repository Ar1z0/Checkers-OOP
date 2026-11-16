package ru.checkers;

import ru.checkers.model.Board;
import ru.checkers.model.Cell;
import ru.checkers.model.Color;
import ru.checkers.model.King;
import ru.checkers.model.Man;

/**
 * Сборка позиций из строк. Верхняя строка — восьмой ряд,
 * w/b — шашка, W/B — дамка, точка — пустая клетка.
 */
public final class TestBoards {

    private TestBoards() {
    }

    public static Board of(String... rows) {
        if (rows.length != Cell.SIZE) {
            throw new IllegalArgumentException("Нужно ровно 8 строк, получено " + rows.length);
        }

        Board board = new Board();
        for (int row = 0; row < Cell.SIZE; row++) {
            String line = rows[row];
            if (line.length() != Cell.SIZE) {
                throw new IllegalArgumentException("Строка " + row + " должна быть длиной 8");
            }

            for (int col = 0; col < Cell.SIZE; col++) {
                char symbol = line.charAt(col);
                Cell cell = new Cell(row, col);
                switch (symbol) {
                    case 'w' -> board.place(cell, new Man(Color.WHITE));
                    case 'b' -> board.place(cell, new Man(Color.BLACK));
                    case 'W' -> board.place(cell, new King(Color.WHITE));
                    case 'B' -> board.place(cell, new King(Color.BLACK));
                    case '.' -> {
                    }
                    default -> throw new IllegalArgumentException("Неизвестный символ: " + symbol);
                }
            }
        }
        return board;
    }

    public static String empty() {
        return "........";
    }
}
