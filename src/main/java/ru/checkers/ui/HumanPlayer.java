package ru.checkers.ui;

import ru.checkers.game.Game;
import ru.checkers.game.Player;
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
        return view.askMove(legalMoves);
    }
}
