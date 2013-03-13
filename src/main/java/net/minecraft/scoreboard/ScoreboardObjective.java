package net.minecraft.scoreboard;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ScoreboardObjective {
    private final Scoreboard scoreboard;
    private final String name;
    private final ScoreboardCriterion criteria;
    private String displayName;

    public ScoreboardObjective(Scoreboard var1, String var2, ScoreboardCriterion var3) {
        this.scoreboard = var1;
        this.name = var2;
        this.criteria = var3;
        this.displayName = var2;
    }

    @Environment(EnvType.CLIENT)
    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

    public String getName() {
        return this.name;
    }

    public ScoreboardCriterion getCriterion() {
        return this.criteria;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public void setDisplayName(String var1) {
        this.displayName = var1;
        this.scoreboard.updateExistingObjective(this);
    }
}

