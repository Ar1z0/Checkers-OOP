package ru.checkers.players;

import ru.checkers.game.Game;
import ru.checkers.game.Player;
import ru.checkers.model.Move;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Бот, который выбирает ход случайно. Генератор приходит с зерном,
 * поэтому партия воспроизводится один в один.
 */
public final class RandomPlayer implements Player {

    private final String name;
    private final Random random;

    public RandomPlayer(String name, long seed) {
        this.name = name;
        this.random = new Random(seed);
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public Move chooseMove(Game game, List<Move> legalMoves) {
        Objects.requireNonNull(legalMoves, "Список ходов не задан");
        if (legalMoves.isEmpty()) {
            throw new IllegalStateException("Нет допустимых ходов для " + name);
        }
        return legalMoves.get(random.nextInt(legalMoves.size()));
    }
}
