package ru.checkers;

import ru.checkers.game.Game;
import ru.checkers.game.Match;
import ru.checkers.game.Player;
import ru.checkers.model.Board;
import ru.checkers.model.Color;
import ru.checkers.players.RandomPlayer;
import ru.checkers.rules.RuleVariant;
import ru.checkers.rules.Rules;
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
                case "3" -> humanVsHuman(scanner, view);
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
        System.out.println(" ШАШКИ");
        System.out.println("=====================================");
        System.out.println("1. Человек против бота");
        System.out.println("2. Бот против бота (симуляция)");
        System.out.println("3. Человек против человека");
        System.out.println("0. Выход");
        System.out.print("Выберите режим: ");
    }

    private static void humanVsBot(Scanner scanner, GameView view) {
        RuleVariant variant = askVariant(scanner);
        long seed = askSeed(scanner);

        Player white = new HumanPlayer("человек", view);
        Player black = new RandomPlayer("бот", seed);
        runMatch(white, black, view, variant);
    }

    private static void botVsBot(Scanner scanner, GameView view) {
        RuleVariant variant = askVariant(scanner);
        long seed = askSeed(scanner);

        Player white = new RandomPlayer("бот-белые", seed);
        Player black = new RandomPlayer("бот-чёрные", seed);
        runMatch(white, black, view, variant);
    }

    private static void humanVsHuman(Scanner scanner, GameView view) {
        RuleVariant variant = askVariant(scanner);

        Player white = new HumanPlayer("белые", view);
        Player black = new HumanPlayer("чёрные", view);
        runMatch(white, black, view, variant);
    }

    private static void runMatch(Player white, Player black, GameView view, RuleVariant variant) {
        Game game = new Game(Board.initial(variant.boardSize()), Color.WHITE, new Rules(variant));
        Match match = new Match(game, white, black, view::printEvents);

        match.playOut();

        view.print("");
        view.printBoard(game.board());
        view.print("Партия окончена: " + view.describe(game.status()));
        view.print("Запись партии: " + String.join(" ", game.record()));
    }

    /** Спрашивает набор правил: по умолчанию русские. */
    private static RuleVariant askVariant(Scanner scanner) {
        System.out.print("Правила (1 — русские, 2 — международные): ");
        String line = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        return line.equals("2") ? RuleVariant.INTERNATIONAL : RuleVariant.RUSSIAN;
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
