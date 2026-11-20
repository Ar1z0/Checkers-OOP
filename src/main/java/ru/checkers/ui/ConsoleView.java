package ru.checkers.ui;

import ru.checkers.game.Event;
import ru.checkers.game.Game;
import ru.checkers.game.GameStatus;
import ru.checkers.game.MoveEvent;
import ru.checkers.game.PromotionEvent;
import ru.checkers.game.StatusEvent;
import ru.checkers.model.Board;
import ru.checkers.model.Cell;
import ru.checkers.model.Color;
import ru.checkers.model.Move;
import ru.checkers.model.Piece;

import java.util.List;
import java.util.Scanner;

/**
 * Консольный вид: печатает доску и читает номер хода. Единственное место
 * в коде, которое знает про System.out.
 */
public final class ConsoleView implements GameView {

    private final Scanner scanner;

    public ConsoleView(Scanner scanner) {
        this.scanner = scanner;
    }

    // доска с буквами вертикалей и номерами горизонталей
    @Override
    public void printBoard(Board board) {
        System.out.println("    a b c d e f g h");

        for (int row = 0; row < Cell.SIZE; row++) {
            StringBuilder line = new StringBuilder();
            line.append(' ').append(Cell.SIZE - row).append("  ");

            for (int col = 0; col < Cell.SIZE; col++) {
                Piece piece = board.get(new Cell(row, col));
                line.append(piece == null ? '.' : piece.symbol()).append(' ');
            }
            line.append(' ').append(Cell.SIZE - row);
            System.out.println(line);
        }
        System.out.println("    a b c d e f g h");
    }

    @Override
    public void printPosition(Game game) {
        System.out.println();
        System.out.println("Ход " + (game.ply() + 1) + ", играют " + sideName(game.turn()));
        printBoard(game.board());
    }

    // печатаем события одного хода
    @Override
    public void printEvents(List<Event> events) {
        for (Event event : events) {
            if (event instanceof MoveEvent moved) {
                System.out.printf("  %2d. %-5s %s%n", moved.ply(), sideName(moved.color()), moved.move());
            } else if (event instanceof PromotionEvent promoted) {
                System.out.println("      превращение в дамку: " + promoted.cell());
            } else if (event instanceof StatusEvent finished) {
                System.out.println("  Итог: " + describe(finished.status()));
            }
        }
    }

    @Override
    public Move askMove(List<Move> legalMoves) {
        while (true) {
            System.out.println("Допустимые ходы:");
            for (int i = 0; i < legalMoves.size(); i++) {
                System.out.printf("  %d) %s%n", i + 1, legalMoves.get(i));
            }
            System.out.print("Номер хода: ");

            String line = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
            try {
                int index = Integer.parseInt(line);
                if (index >= 1 && index <= legalMoves.size()) {
                    return legalMoves.get(index - 1);
                }
            } catch (NumberFormatException ignored) {
                // просто спросим ещё раз
            }
            System.out.println("Нужно число от 1 до " + legalMoves.size() + ".");
        }
    }

    @Override
    public void print(String text) {
        System.out.println(text);
    }

    @Override
    public String describe(GameStatus status) {
        return switch (status) {
            case WHITE_WINS -> "победа белых";
            case BLACK_WINS -> "победа чёрных";
            case DRAW -> "ничья";
            case ONGOING -> "партия продолжается";
        };
    }

    private String sideName(Color color) {
        return color == Color.WHITE ? "белые" : "чёрные";
    }
}
