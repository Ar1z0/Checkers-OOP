package ru.checkers.game;

import ru.checkers.model.Move;

import java.util.List;

/**
 * Участник партии. Реализации отличаются только тем, откуда берётся решение:
 * от человека за консолью или от бота.
 */
public interface Player {

    String name();

    Move chooseMove(Game game, List<Move> legalMoves);
}
