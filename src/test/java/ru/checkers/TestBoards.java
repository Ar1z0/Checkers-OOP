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
        int size = rows.length;
        if (size != 8 && size != 10) {
            throw new IllegalArgumentException("Нужно 8 или 10 строк, получено " + size);
        }

        Board board = new Board(size);
        for (int row = 0; row < size; row++) {
            String line = rows[row];
            if (line.length() != size) {
                throw new IllegalArgumentException("Строка " + row + " должна быть длиной " + size);
            }

            for (int col = 0; col < size; col++) {
                char symbol = line.charAt(col);
                Cell cell = board.cell(row, col);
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
