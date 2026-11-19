package ru.checkers.game;

import ru.checkers.model.Board;
import ru.checkers.model.Cell;
import ru.checkers.model.Color;
import ru.checkers.model.Move;
import ru.checkers.model.Piece;
import ru.checkers.rules.Rules;

import java.util.ArrayList;
import java.util.List;

/**
 * Партия в русские шашки. Держит позицию и очередь хода, проверяет ход
 * и собирает события. В консоль ничего не печатает — это задача слоя вывода.
 */
public final class Game {

    /** Сколько полуходов без взятия и без хода простой шашкой терпим до ничьей. */
    public static final int DRAW_PLY_LIMIT = 40;

    private final Rules rules;
    private final Board board;

    private Color turn;
    private GameStatus status = GameStatus.ONGOING;
    private int ply;
    private int idlePlies;

    public Game() {
        this(Board.initial(), Color.WHITE, new Rules());
    }

    public Game(Board board, Color turn) {
        this(board, turn, new Rules());
    }

    public Game(Board board, Color turn, Rules rules) {
        this.board = board;
        this.turn = turn;
        this.rules = rules;
    }

    /** Отдаём копию, чтобы позицию нельзя было поменять в обход play(). */
    public Board board() {
        return board.copy();
    }

    public Color turn() {
        return turn;
    }

    public GameStatus status() {
        return status;
    }

    public int ply() {
        return ply;
    }

    public boolean isFinished() {
        return status.isFinished();
    }

    public List<Move> legalMoves() {
        return rules.legalMoves(board, turn);
    }

    /**
     * Делает ход и возвращает то, что случилось: сам ход, возможное
     * превращение и возможный конец партии.
     */
    public List<Event> play(Move move) {
        if (status.isFinished()) {
            throw new IllegalStateException("Партия уже завершена: " + status);
        }
        if (!legalMoves().contains(move)) {
            throw new IllegalArgumentException("Недопустимый ход: " + move);
        }

        // снимаем побитых и переносим фигуру
        Piece piece = board.remove(move.from());
        boolean wasKing = piece.isKing();
        for (Cell victim : move.captured()) {
            board.remove(victim);
        }

        ply++;
        List<Event> events = new ArrayList<>();
        events.add(new MoveEvent(ply, turn, move));

        if (move.isPromotion()) {
            piece = piece.promote();
            events.add(new PromotionEvent(ply, turn, move.to()));
        }
        board.place(move.to(), piece);

        // прогресс есть, если был бой или ходила простая шашка
        idlePlies = move.isCapture() || !wasKing ? 0 : idlePlies + 1;
        turn = turn.opposite();

        // у нового игрока нет ходов — значит, он проиграл
        if (legalMoves().isEmpty()) {
            status = GameStatus.winFor(turn.opposite());
        } else if (idlePlies >= DRAW_PLY_LIMIT) {
            status = GameStatus.DRAW;
        }

        if (status.isFinished()) {
            events.add(new StatusEvent(ply, status));
        }
        return events;
    }
}
