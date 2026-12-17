package ru.checkers.game;

import ru.checkers.model.Color;
import ru.checkers.model.Move;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Прогон партии между двумя участниками. Сам ничего не печатает: события
 * отдаёт слушателю и возвращает списком.
 */
public final class Match {

    /** Страховка от бесконечного прогона. */
    public static final int MAX_PLIES = 1000;

    private final Game game;
    private final Player white;
    private final Player black;
    private final Consumer<List<Event>> listener;

    public Match(Game game, Player white, Player black) {
        this(game, white, black, events -> {
        });
    }

    public Match(Game game, Player white, Player black, Consumer<List<Event>> listener) {
        this.game = Objects.requireNonNull(game, "Партия не задана");
        this.white = Objects.requireNonNull(white, "Белый участник не задан");
        this.black = Objects.requireNonNull(black, "Чёрный участник не задан");
        this.listener = Objects.requireNonNull(listener, "Слушатель не задан");
    }

    public Game game() {
        return game;
    }

    public List<Event> playOut() {
        return playOut(MAX_PLIES);
    }

    public List<Event> playOut(int maxPlies) {
        List<Event> log = new ArrayList<>();

        while (!game.isFinished() && game.ply() < maxPlies) {
            Player mover = game.turn() == Color.WHITE ? white : black;
            Move move = mover.chooseMove(game, game.legalMoves());
            if (move == null) {
                // человек отменил ход — пересчитаем очередь заново
                continue;
            }

            List<Event> events = game.play(move);
            log.addAll(events);
            listener.accept(events);
        }
        return log;
    }
}
