package ru.checkers.rules;

/**
 * Набор правил. Русские и международные идут на одном движке,
 * различаются выбором боя и моментом превращения в дамку.
 */
public enum RuleVariant {

    RUSSIAN("русские", 8),
    INTERNATIONAL("международные", 10);

    private final String title;
    private final int boardSize;

    RuleVariant(String title, int boardSize) {
        this.title = title;
        this.boardSize = boardSize;
    }

    public String title() {
        return title;
    }

    public int boardSize() {
        return boardSize;
    }
}
