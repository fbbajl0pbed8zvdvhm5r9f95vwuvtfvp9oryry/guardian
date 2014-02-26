package net.minecraft.scoreboard;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion__RenderType;

public class ScoreboardObjective {
    private final Scoreboard scoreboard;
    private final String name;
    private final ScoreboardCriterion criterion;
    private ScoreboardCriterion__RenderType renderType;
    private String displayName;

    public ScoreboardObjective(Scoreboard var1, String var2, ScoreboardCriterion var3) {
        this.scoreboard = var1;
        this.name = var2;
        this.criterion = var3;
        this.displayName = var2;
        this.renderType = var3.getRenderType();
    }

    @Environment(EnvType.CLIENT)
    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

    public String getName() {
        return this.name;
    }

    public ScoreboardCriterion getCriterion() {
        return this.criterion;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public void setDisplayName(String var1) {
        this.displayName = var1;
        this.scoreboard.onObjectiveUpdated(this);
    }

    public ScoreboardCriterion__RenderType getRenderType() {
        return this.renderType;
    }

    public void setRenderType(ScoreboardCriterion__RenderType var1) {
        this.renderType = var1;
        this.scoreboard.onObjectiveUpdated(this);
    }
}

