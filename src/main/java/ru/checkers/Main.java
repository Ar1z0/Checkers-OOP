package ru.checkers;

import ru.checkers.game.Game;
import ru.checkers.game.Match;
import ru.checkers.game.Player;
import ru.checkers.ui.ConsoleView;
import ru.checkers.ui.GameView;
import ru.checkers.ui.HumanPlayer;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Главный класс: меню, запуск партии, журнал.
 */
public final class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        GameView view = new ConsoleView(scanner);

        // бесконечный цикл текстового меню
        while (true) {
            printMenu();

            String cmd = scanner.hasNextLine() ? scanner.nextLine().trim() : "0";
            switch (cmd) {
                case "1" -> humanVsHuman(view);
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
        System.out.println("1. Человек против человека");
        System.out.println("0. Выход");
        System.out.print("Выберите режим: ");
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
}
