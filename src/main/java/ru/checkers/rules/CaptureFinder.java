package ru.checkers.rules;

import ru.checkers.model.Board;
import ru.checkers.model.Cell;
import ru.checkers.model.Move;
import ru.checkers.model.Piece;

import java.util.ArrayList;
import java.util.List;

/**
 * Поиск цепочек взятий. Шашка обязана бить до конца, поэтому на каждом
 * прыжке рекурсивно смотрим, есть ли следующий.
 */
public final class CaptureFinder {

    private final RuleVariant variant;

    public CaptureFinder() {
        this(RuleVariant.RUSSIAN);
    }

    public CaptureFinder(RuleVariant variant) {
        this.variant = variant;
    }

    public List<Move> captureChains(Board board, Cell from) {
        List<Move> chains = new ArrayList<>();
        Piece piece = board.get(from);
        if (piece == null) return chains;

        search(board, piece, from, from, new ArrayList<>(), false, chains);
        return chains;
    }

    // в captured накапливаем жертв, в out складываем готовые цепочки
    private void search(Board board, Piece piece, Cell start, Cell current,
                        List<Cell> captured, boolean promoted, List<Move> out) {
        List<Move> steps = piece.captureSteps(board, current);

        // бить больше нечем — то, что накопили, и есть целый ход
        if (steps.isEmpty()) {
            if (!captured.isEmpty()) {
                boolean promotion = promoted || Piece.isPromotionRow(piece.getColor(), current);
                out.add(new Move(start, current, captured, promotion));
            }
            return;
        }

        for (Move step : steps) {
            Cell victim = step.captured().get(0);

            // пробуем этот прыжок на копии доски, чтобы не портить исходную
            Board next = board.copy();
            next.remove(current);
            next.remove(victim);

            Piece moved = piece;
            boolean becameKing = promoted;
            // в международных шашках шашка превращается сразу и бьёт уже как дамка
            if (variant == RuleVariant.INTERNATIONAL && !moved.isKing()
                    && Piece.isPromotionRow(moved.getColor(), step.to())) {
                moved = moved.promote();
                becameKing = true;
            }
            next.place(step.to(), moved);

            captured.add(victim);
            search(next, moved, start, step.to(), captured, becameKing, out);
            captured.remove(captured.size() - 1);
        }
    }
}
