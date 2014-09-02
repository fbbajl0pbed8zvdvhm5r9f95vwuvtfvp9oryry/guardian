package net.minecraft.scoreboard;

import java.util.Comparator;
import java.util.List;
import net.minecraft.class_4715;

public class ScoreboardPlayerScore {
    public static final Comparator field_5683 = new class_4715();
    private final Scoreboard scoreboard;
    private final ScoreboardObjective objective;
    private final String playerName;
    private int score;
    private boolean locked;
    private boolean forceUpdate;

    public ScoreboardPlayerScore(Scoreboard var1, ScoreboardObjective var2, String var3) {
        this.scoreboard = var1;
        this.objective = var2;
        this.playerName = var3;
        this.forceUpdate = true;
    }

    public void incrementScore(int var1) {
        if (this.objective.getCriterion().isReadOnly()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }

        this.setScore(this.getScore() + var1);
    }

    public void decrementScore(int var1) {
        if (this.objective.getCriterion().isReadOnly()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }

        this.setScore(this.getScore() - var1);
    }

    public void incrementScore() {
        if (this.objective.getCriterion().isReadOnly()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }

        this.incrementScore(1);
    }

    public int getScore() {
        return this.score;
    }

    public void setScore(int var1) {
        int var2 = this.score;
        this.score = var1;
        if (var2 != var1 || this.forceUpdate) {
            this.forceUpdate = false;
            this.getScoreboard().updateScore(this);
        }
    }

    public ScoreboardObjective getObjective() {
        return this.objective;
    }

    public String getPlayerName() {
        return this.playerName;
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

    public void method_4867(List var1) {
        this.setScore(this.objective.getCriterion().method_4918(var1));
    }
}

