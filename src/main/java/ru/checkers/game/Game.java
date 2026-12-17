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
 * Партия. Держит позицию и очередь хода, проверяет ход, пишет запись
 * и умеет отменять последний ход. В консоль ничего не печатает.
 */
public final class Game {

    /** Сколько полуходов без взятия и без хода простой шашкой терпим до ничьей. */
    public static final int DRAW_PLY_LIMIT = 40;

    private final Rules rules;
    private Board board;

    private Color turn;
    private GameStatus status = GameStatus.ONGOING;
    private int ply;
    private int idlePlies;

    // ходы в алгебраической нотации и снимки для отмены
    private final List<String> record = new ArrayList<>();
    private final List<Snapshot> history = new ArrayList<>();

    private record Snapshot(Board board, Color turn, GameStatus status,
                            int ply, int idlePlies, Move move) {
    }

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

    /** Копия партии для перебора ходов ботом. */
    public Game copy() {
        Game clone = new Game(board.copy(), turn, rules);
        clone.status = status;
        clone.ply = ply;
        clone.idlePlies = idlePlies;
        return clone;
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

    /** Запись партии: ходы по порядку в нотации вида c3-d4 или e3-g5x2. */
    public List<String> record() {
        return List.copyOf(record);
    }

    /** Можно ли отменить ход. */
    public boolean canUndo() {
        return !history.isEmpty();
    }

    /** Отменяет последний ход и возвращает его. */
    public Move undo() {
        if (history.isEmpty()) {
            throw new IllegalStateException("Отменять нечего");
        }

        Snapshot last = history.remove(history.size() - 1);
        board = last.board.copy();
        turn = last.turn;
        status = last.status;
        ply = last.ply;
        idlePlies = last.idlePlies;
        record.remove(record.size() - 1);
        return last.move;
    }

    /**
     * Отменяет ходы до тех пор, пока очередь снова не вернётся к указанному
     * цвету. Так против бота отменяется и его ответ, и предыдущий ход человека.
     */
    public boolean undoTo(Color color) {
        int index = -1;
        for (int i = history.size() - 1; i >= 0; i--) {
            if (history.get(i).turn == color) {
                index = i;
                break;
            }
        }
        if (index < 0) return false;

        while (history.size() > index) {
            undo();
        }
        return true;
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

        history.add(new Snapshot(board.copy(), turn, status, ply, idlePlies, move));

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
        record.add(move.toString());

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
