package ru.checkers.players;

import ru.checkers.game.Game;
import ru.checkers.game.GameStatus;
import ru.checkers.game.Player;
import ru.checkers.model.Board;
import ru.checkers.model.Cell;
import ru.checkers.model.Color;
import ru.checkers.model.Move;
import ru.checkers.model.Piece;

import java.util.List;

/**
 * Бот с перебором вариантов на несколько полуходов. Оценивает материал:
 * простая шашка 1, дамка 3.
 */
public final class SearchPlayer implements Player {

    private final String name;
    private final int depth;

    public SearchPlayer(String name, int depth) {
        if (depth < 1) {
            throw new IllegalArgumentException("Глубина должна быть хотя бы 1");
        }
        this.name = name;
        this.depth = depth;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public Move chooseMove(Game game, List<Move> legalMoves) {
        if (legalMoves.isEmpty()) {
            throw new IllegalStateException("Нет допустимых ходов для " + name);
        }

        Move best = legalMoves.get(0);
        int bestScore = Integer.MIN_VALUE;

        for (Move move : legalMoves) {
            Game next = game.copy();
            next.play(move);
            int score = -minimax(next, depth - 1);
            if (score > bestScore) {
                bestScore = score;
                best = move;
            }
        }
        return best;
    }

    // negamax: оценка всегда с точки зрения того, чей ход
    private int minimax(Game game, int depth) {
        if (depth == 0 || game.isFinished()) {
            return evaluate(game);
        }

        int best = Integer.MIN_VALUE;
        for (Move move : game.legalMoves()) {
            Game next = game.copy();
            next.play(move);
            int score = -minimax(next, depth - 1);
            if (score > best) best = score;
        }
        return best;
    }

    // победа и ничья важнее материала
    private int evaluate(Game game) {
        if (game.status() == GameStatus.DRAW) return 0;
        if (game.status() == GameStatus.WHITE_WINS || game.status() == GameStatus.BLACK_WINS) {
            Color winner = game.status() == GameStatus.WHITE_WINS ? Color.WHITE : Color.BLACK;
            return winner == game.turn() ? 10000 : -10000;
        }

        Board board = game.board();
        Color me = game.turn();
        return score(board, me) - score(board, me.opposite());
    }

    // материал на стороне цвета
    private int score(Board board, Color color) {
        int total = 0;
        for (Cell cell : board.occupiedBy(color)) {
            Piece piece = board.get(cell);
            total += piece.isKing() ? 3 : 1;
        }
        return total;
    }
}
