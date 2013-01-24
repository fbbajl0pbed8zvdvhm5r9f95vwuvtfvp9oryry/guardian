package net.minecraft.scoreboard;

import java.util.Comparator;

public class ScoreboardScore {
    public static final Comparator COMPARATOR = new ScoreboardScore__94339314();
    private final Scoreboard scoreboard;
    private final ScoreboardObjective objective;
    private final String owner;
    private int score;

    public ScoreboardScore(Scoreboard var1, ScoreboardObjective var2, String var3) {
        this.scoreboard = var1;
        this.objective = var2;
        this.owner = var3;
    }

    public void increase(int var1) {
        this.score += var1;
        this.getScoreboard().onScoreUpdated(this);
    }

    public void decrease(int var1) {
        this.score -= var1;
        this.getScoreboard().onScoreUpdated(this);
    }

    public void increment() {
        this.increase(1);
    }

    public int get() {
        return this.score;
    }

    public void set(int var1) {
        int var2 = this.score;
        this.score = var1;
        this.getScoreboard().onScoreUpdated(this);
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
}

