package net.minecraft.scoreboard;

import java.util.Comparator;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;

public class ScoreboardPlayerScore {
    public static final Comparator<ScoreboardPlayerScore> field_5683 = new Comparator<ScoreboardPlayerScore>() {
        public int compare(ScoreboardPlayerScore scoreboardPlayerScore, ScoreboardPlayerScore scoreboardPlayerScore2) {
            if (scoreboardPlayerScore.getScore() > scoreboardPlayerScore2.getScore()) {
                return 1;
            } else {
                return scoreboardPlayerScore.getScore() < scoreboardPlayerScore2.getScore()
                    ? -1
                    : scoreboardPlayerScore2.getPlayerName().compareToIgnoreCase(scoreboardPlayerScore.getPlayerName());
            }
        }
    };
    private final Scoreboard scoreboard;
    private final ScoreboardObjective objective;
    private final String playerName;
    private int score;
    private boolean locked;
    private boolean forceUpdate;

    public ScoreboardPlayerScore(Scoreboard scoreboard, ScoreboardObjective scoreboardObjective, String string) {
        this.scoreboard = scoreboard;
        this.objective = scoreboardObjective;
        this.playerName = string;
        this.forceUpdate = true;
    }

    public void incrementScore(int score) {
        if (this.objective.getCriterion().isReadOnly()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }

        this.setScore(this.getScore() + score);
    }

    public void decrementScore(int score) {
        if (this.objective.getCriterion().isReadOnly()) {
            throw new IllegalStateException("Cannot modify read-only score");
        }

        this.setScore(this.getScore() - score);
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

    public void setScore(int score) {
        int i = this.score;
        this.score = score;
        if (i != score || this.forceUpdate) {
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

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public void method_4867(List<PlayerEntity> list) {
        this.setScore(this.objective.getCriterion().method_4918(list));
    }
}

