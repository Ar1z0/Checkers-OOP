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
        int side = board.side();
        StringBuilder header = new StringBuilder("   ");
        for (int col = 0; col < side; col++) {
            header.append(' ').append((char) ('a' + col));
        }
        System.out.println(header);

        for (int row = 0; row < side; row++) {
            StringBuilder line = new StringBuilder();
            line.append(' ').append(side - row).append("  ");

            for (int col = 0; col < side; col++) {
                Piece piece = board.get(board.cell(row, col));
                line.append(piece == null ? '.' : piece.symbol()).append(' ');
            }
            line.append(' ').append(side - row);
            System.out.println(line);
        }
        System.out.println(header);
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
        return askMove(null, legalMoves);
    }

    @Override
    public Move askMove(Game game, List<Move> legalMoves) {
        while (true) {
            System.out.println("Допустимые ходы:");
            for (int i = 0; i < legalMoves.size(); i++) {
                System.out.printf("  %d) %s%n", i + 1, legalMoves.get(i));
            }
            if (game != null && game.canUndo()) {
                System.out.println("  u — отменить свой последний ход");
            }
            System.out.print("Номер хода: ");

            String line = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
            if (game != null && line.equalsIgnoreCase("u")) {
                if (game.canUndo()) return null;
                System.out.println("Отменять нечего.");
                continue;
            }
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
