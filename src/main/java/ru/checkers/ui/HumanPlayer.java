package ru.checkers.ui;

import ru.checkers.game.Game;
import ru.checkers.game.Player;
import ru.checkers.model.Color;
import ru.checkers.model.Move;

import java.util.List;
import java.util.Objects;

/**
 * Участник-человек: показывает позицию и спрашивает ход у вида.
 */
public final class HumanPlayer implements Player {

    private final String name;
    private final GameView view;

    public HumanPlayer(String name, GameView view) {
        this.name = Objects.requireNonNull(name, "Имя не задано");
        this.view = Objects.requireNonNull(view, "Слой вывода не задан");
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public Move chooseMove(Game game, List<Move> legalMoves) {
        view.printPosition(game);
        Move move = view.askMove(game, legalMoves);
        if (move == null) {
            Color me = game.turn();
            if (game.undoTo(me)) {
                view.print("Ход отменён.");
            } else if (game.canUndo()) {
                // ходов этого игрока ещё не было — отменяем последний ход соперника
                game.undo();
                view.print("Ход отменён.");
            } else {
                view.print("Отменять нечего.");
            }
        }
        return move;
    }
}
