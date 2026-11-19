package ru.checkers.game;

/**
 * Партия закончилась.
 */
public record StatusEvent(int ply, GameStatus status) implements Event {
}
