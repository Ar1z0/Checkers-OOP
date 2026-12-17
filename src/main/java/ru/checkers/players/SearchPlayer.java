package ru.checkers.players;

import ru.checkers.game.Game;
import ru.checkers.game.GameStatus;
import ru.checkers.game.Player;
import ru.checkers.model.Board;
import ru.checkers.model.Cell;
import ru.checkers.model.Color;
import ru.checkers.model.Move;
import ru.checkers.model.Piece;

import java.util.ArrayList;
import java.util.List;

/**
 * Бот с перебором вариантов на несколько полуходов. Оценивает материал:
 * простая шашка 1, дамка 3. Сначала пробует взятия и превращения,
 * лишние ветки отсекает альфа-бетой.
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
        int alpha = Integer.MIN_VALUE + 1;
        int beta = Integer.MAX_VALUE;

        for (Move move : ordered(legalMoves)) {
            Game next = game.copy();
            next.play(move);
            int score = -minimax(next, depth - 1, -beta, -alpha);
            if (score > bestScore) {
                bestScore = score;
                best = move;
            }
            if (score > alpha) alpha = score;
        }
        return best;
    }

    // если ветка уже хуже найденного, дальше не идём
    private int minimax(Game game, int depth, int alpha, int beta) {
        if (depth == 0 || game.isFinished()) {
            return evaluate(game);
        }

        int best = Integer.MIN_VALUE + 1;
        for (Move move : ordered(game.legalMoves())) {
            Game next = game.copy();
            next.play(move);
            int score = -minimax(next, depth - 1, -beta, -alpha);
            if (score > best) best = score;
            if (best > alpha) alpha = best;
            if (alpha >= beta) break;
        }
        return best;
    }

    // сначала взятия (чем больше побитых, тем раньше), потом превращения
    private List<Move> ordered(List<Move> moves) {
        List<Move> sorted = new ArrayList<>(moves);
        sorted.sort((a, b) -> Integer.compare(orderScore(b), orderScore(a)));
        return sorted;
    }

    private int orderScore(Move move) {
        int score = move.capturedCount() * 10;
        if (move.isPromotion()) score += 5;
        return score;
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
