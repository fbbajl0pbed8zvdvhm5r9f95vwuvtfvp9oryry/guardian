package net.minecraft.world.scores;

import java.util.Comparator;
import javax.annotation.Nullable;

public class Score {
    public static final Comparator<Score> SCORE_COMPARATOR = (score1, score2) -> {
        if (score1.getScore() > score2.getScore()) {
            return 1;
        } else {
            return score1.getScore() < score2.getScore() ? -1 : score2.getOwner().compareToIgnoreCase(score1.getOwner());
        }
    };
    private final Scoreboard scoreboard;
    @Nullable
    private final Objective objective;
    private final String owner;
    private int count;
    private boolean locked;
    private boolean forceUpdate;

    public Score(Scoreboard scoreboard, Objective objective, String owner) {
        this.scoreboard = scoreboard;
        this.objective = objective;
        this.owner = owner;
        this.locked = true;
        this.forceUpdate = true;
    }

    public void add(int amount) {
        if (this.objective.getCriteria().isReadOnly()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }

        this.setScore(this.getScore() + amount);
    }

    public void increment() {
        this.add(1);
    }

    public int getScore() {
        return this.count;
    }

    public void reset() {
        this.setScore(0);
    }

    public void setScore(int points) {
        int i = this.count;
        this.count = points;
        if (i != points || this.forceUpdate) {
            this.forceUpdate = false;
            this.getScoreboard().onScoreChanged(this);
        }
    }

    @Nullable
    public Objective getObjective() {
        return this.objective;
    }

    /**
     * Returns the name of the player this score belongs to
     */
    public String getOwner() {
        return this.owner;
    }

    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

    public boolean isLocked() {
        return this.locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }
}

