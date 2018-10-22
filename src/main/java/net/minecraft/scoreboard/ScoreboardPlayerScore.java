package net.minecraft.scoreboard;

import java.util.Comparator;
import javax.annotation.Nullable;

public class ScoreboardPlayerScore {
    public static final Comparator<ScoreboardPlayerScore> field_5683 = (scoreboardPlayerScore, scoreboardPlayerScore2) -> {
        if (scoreboardPlayerScore.getScore() > scoreboardPlayerScore2.getScore()) {
            return 1;
        } else {
            return scoreboardPlayerScore.getScore() < scoreboardPlayerScore2.getScore()
                ? -1
                : scoreboardPlayerScore2.getPlayerName().compareToIgnoreCase(scoreboardPlayerScore.getPlayerName());
        }
    };
    private final Scoreboard scoreboard;
    @Nullable
    private final ScoreboardObjective objective;
    private final String playerName;
    private int score;
    private boolean locked;
    private boolean forceUpdate;

    public ScoreboardPlayerScore(Scoreboard scoreboard, ScoreboardObjective scoreboardObjective, String string) {
        this.scoreboard = scoreboard;
        this.objective = scoreboardObjective;
        this.playerName = string;
        this.locked = true;
        this.forceUpdate = true;
    }

    public void incrementScore(int score) {
        if (this.objective.method_4848().method_4919()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }

        this.setScore(this.getScore() + score);
    }

    public void incrementScore() {
        this.incrementScore(1);
    }

    public int getScore() {
        return this.score;
    }

    public void method_18107() {
        this.setScore(0);
    }

    public void setScore(int score) {
        int i = this.score;
        this.score = score;
        if (i != score || this.forceUpdate) {
            this.forceUpdate = false;
            this.getScoreboard().updateScore(this);
        }
    }

    @Nullable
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

    public void setLocked(boolean locked) {
        this.locked = locked;
    }
}

