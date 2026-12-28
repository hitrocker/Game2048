package com.hitrocker.game2048.viewmodel

/**
 * One-shot feedback events emitted by [GameViewModel] for the UI layer to turn into haptics and
 * sound. These are deliberately kept separate from [GameUiState]: state describes *what the board
 * looks like now* (and survives recomposition/rotation), whereas an event is a *thing that just
 * happened* and should fire its feedback exactly once.
 */
enum class GameEvent {
    /** A swipe successfully moved at least one tile. */
    MOVE,

    /** At least one pair of tiles merged during the move. */
    MERGE,

    /** A 2048 tile was created for the first time this game. */
    WIN,

    /** The board filled up with no moves left. */
    GAME_OVER,

    /**
     * A good moment to ask for a Play rating: the player just won, or just finished a game with a
     * new best. Emitted at most once every [REVIEW_COOLDOWN_DAYS] days, and only for players who
     * have finished a few games; Play applies its own limits on top.
     */
    REQUEST_REVIEW
}

/** Minimum days between two rating prompts from this app. */
const val REVIEW_COOLDOWN_DAYS = 60L

/** Finished games a player needs before the app ever asks for a rating. */
const val REVIEW_MIN_GAMES = 3
