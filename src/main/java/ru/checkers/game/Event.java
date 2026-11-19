package ru.checkers.game;

/**
 * Событие партии. Механика их только порождает, а как показать — решает
 * слой вывода.
 */
public sealed interface Event permits MoveEvent, PromotionEvent, StatusEvent {

    int ply();
}
