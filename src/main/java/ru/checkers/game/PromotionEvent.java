package ru.checkers.game;

import ru.checkers.model.Cell;
import ru.checkers.model.Color;

/**
 * Шашка дошла до последнего ряда и стала дамкой.
 */
public record PromotionEvent(int ply, Color color, Cell cell) implements Event {
}
