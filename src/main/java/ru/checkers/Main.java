package ru.checkers;

import ru.checkers.game.Game;
import ru.checkers.game.Match;
import ru.checkers.game.Player;
import ru.checkers.players.RandomPlayer;
import ru.checkers.ui.ConsoleView;
import ru.checkers.ui.GameView;
import ru.checkers.ui.HumanPlayer;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Главный класс: меню, запуск партии, журнал.
 */
public final class Main {

    private static final long DEFAULT_SEED = 42L;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        GameView view = new ConsoleView(scanner);

        // бесконечный цикл текстового меню
        while (true) {
            printMenu();

            String cmd = scanner.hasNextLine() ? scanner.nextLine().trim() : "0";
            switch (cmd) {
                case "1" -> humanVsBot(scanner, view);
                case "2" -> botVsBot(scanner, view);
                case "3" -> humanVsHuman(view);
                case "0" -> {
                    view.print("Выход из программы.");
                    return;
                }
                default -> view.print("Неизвестный пункт меню.");
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=====================================");
        System.out.println(" РУССКИЕ ШАШКИ");
        System.out.println("=====================================");
        System.out.println("1. Человек против бота");
        System.out.println("2. Бот против бота (симуляция)");
        System.out.println("3. Человек против человека");
        System.out.println("0. Выход");
        System.out.print("Выберите режим: ");
    }

    private static void humanVsBot(Scanner scanner, GameView view) {
        long seed = askSeed(scanner);

        Player white = new HumanPlayer("человек", view);
        Player black = new RandomPlayer("бот", seed);
        runMatch(white, black, view);
    }

    private static void botVsBot(Scanner scanner, GameView view) {
        long seed = askSeed(scanner);

        Player white = new RandomPlayer("бот-белые", seed);
        Player black = new RandomPlayer("бот-чёрные", seed);
        runMatch(white, black, view);
    }

    private static void humanVsHuman(GameView view) {
        Player white = new HumanPlayer("белые", view);
        Player black = new HumanPlayer("чёрные", view);
        runMatch(white, black, view);
    }

    private static void runMatch(Player white, Player black, GameView view) {
        Game game = new Game();
        Match match = new Match(game, white, black, view::printEvents);

        match.playOut();

        view.print("");
        view.printBoard(game.board());
        view.print("Партия окончена: " + view.describe(game.status()));
    }

    private static long askSeed(Scanner scanner) {
        System.out.print("Зерно генератора (Enter — " + DEFAULT_SEED + "): ");

        String line = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        if (line.isEmpty()) return DEFAULT_SEED;

        try {
            return Long.parseLong(line);
        } catch (NumberFormatException e) {
            return DEFAULT_SEED;
        }
    }
}
