package ru.checkers.ui;

import ru.checkers.game.Event;
import ru.checkers.game.Game;
import ru.checkers.game.GameStatus;
import ru.checkers.model.Board;
import ru.checkers.model.Move;

import java.util.List;

/**
 * Всё общение партии с человеком: показать позицию, напечатать журнал,
 * спросить ход. Консоль — одна из реализаций, окно можно добавить потом
 * и правила при этом не трогать.
 */
public interface GameView {

    void printBoard(Board board);

    void printPosition(Game game);

    void printEvents(List<Event> events);

    Move askMove(List<Move> legalMoves);

    /** То же самое, но с возможностью отменить последний ход. */
    default Move askMove(Game game, List<Move> legalMoves) {
        return askMove(legalMoves);
    }

    void print(String text);

    String describe(GameStatus status);
}
