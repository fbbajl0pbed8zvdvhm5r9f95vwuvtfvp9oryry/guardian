package net.minecraft.scoreboard;

import java.util.Comparator;
import java.util.List;

public class ScoreboardScore {
    public static final Comparator COMPARATOR = new ScoreboardScore__94339314();
    private final Scoreboard scoreboard;
    private final ScoreboardObjective objective;
    private final String owner;
    private int score;
    private boolean locked;
    private boolean forceUpdate;

    public ScoreboardScore(Scoreboard var1, ScoreboardObjective var2, String var3) {
        this.scoreboard = var1;
        this.objective = var2;
        this.owner = var3;
        this.forceUpdate = true;
    }

    public void increase(int var1) {
        if (this.objective.getCriterion().isReadOnly()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }

        this.set(this.get() + var1);
    }

    public void decrease(int var1) {
        if (this.objective.getCriterion().isReadOnly()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }

        this.set(this.get() - var1);
    }

    public void increment() {
        if (this.objective.getCriterion().isReadOnly()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }

        this.increase(1);
    }

    public int get() {
        return this.score;
    }

    public void set(int var1) {
        int var2 = this.score;
        this.score = var1;
        if (var2 != var1 || this.forceUpdate) {
            this.forceUpdate = false;
            this.getScoreboard().onScoreUpdated(this);
        }
    }

    public ScoreboardObjective getObjective() {
        return this.objective;
    }

    public String getOwner() {
        return this.owner;
    }

    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

    public boolean isLocked() {
        return this.locked;
    }

    public void setLocked(boolean var1) {
        this.locked = var1;
    }

    public void setToTotalOf(List var1) {
        this.set(this.objective.getCriterion().countScore(var1));
    }
}

