package ru.checkers.game;

import ru.checkers.model.Color;
import ru.checkers.model.Move;

/**
 * Сделан ход.
 */
public record MoveEvent(int ply, Color color, Move move) implements Event {
}
