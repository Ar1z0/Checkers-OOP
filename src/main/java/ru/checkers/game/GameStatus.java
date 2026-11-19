package ru.checkers.game;

import ru.checkers.model.Color;

/**
 * Состояние партии.
 */
public enum GameStatus {

    ONGOING,
    WHITE_WINS,
    BLACK_WINS,
    DRAW;

    public boolean isFinished() {
        return this != ONGOING;
    }

    /** Победа нужной стороны. */
    public static GameStatus winFor(Color color) {
        return color == Color.WHITE ? WHITE_WINS : BLACK_WINS;
    }
}
