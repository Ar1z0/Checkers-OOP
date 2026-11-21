package ru.checkers.game;

import org.junit.jupiter.api.Test;
import ru.checkers.model.Move;
import ru.checkers.players.RandomPlayer;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchTest {

    @Test
    void sameSeedProducesSameGame() {
        List<Move> first = movesOfSeed(7L);
        List<Move> second = movesOfSeed(7L);

        assertFalse(first.isEmpty(), "Партия должна состоять из ходов");
        assertEquals(first, second, "Одно зерно должно давать одну и ту же партию");
    }

    @Test
    void differentSeedsProduceDifferentGames() {
        List<Move> first = movesOfSeed(1L);
        List<Move> second = movesOfSeed(2L);

        assertNotEquals(first, second);
    }

    @Test
    void botMatchFinishesWithinLimit() {
        Game game = new Game();
        Match match = new Match(game,
                new RandomPlayer("белые", 11L),
                new RandomPlayer("чёрные", 12L));

        List<Event> log = match.playOut();

        assertTrue(game.isFinished(), "Партия должна закончиться");
        assertTrue(game.ply() <= Match.MAX_PLIES);
        assertFalse(log.isEmpty());
        assertTrue(log.get(log.size() - 1) instanceof StatusEvent);
    }

    @Test
    void allGeneratedMovesAreLegal() {
        Game game = new Game();
        match(game, 99L).playOut(30);

        assertEquals(30, game.ply(), "Все тридцать полуходов должны быть сыграны");
    }

    @Test
    void listenerReceivesEventsOfEveryMove() {
        List<Event> collected = new ArrayList<>();
        Game game = new Game();
        Match match = new Match(game,
                new RandomPlayer("белые", 5L),
                new RandomPlayer("чёрные", 6L),
                collected::addAll);

        match.playOut(10);

        long moves = collected.stream().filter(event -> event instanceof MoveEvent).count();
        assertEquals(10, moves);
    }

    private List<Move> movesOfSeed(long seed) {
        Game game = new Game();
        Match match = match(game, seed);
        List<Move> moves = new ArrayList<>();
        for (Event event : match.playOut()) {
            if (event instanceof MoveEvent moved) {
                moves.add(moved.move());
            }
        }
        return moves;
    }

    private Match match(Game game, long seed) {
        return new Match(game,
                new RandomPlayer("белые", seed),
                new RandomPlayer("чёрные", seed));
    }
}
