package net.minecraft.scoreboard;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;

public class ScoreboardObjective {
    private final Scoreboard scoreboard;
    private final String name;
    private final ScoreboardCriterion criterion;
    private String displayName;
    private ScoreboardCriterion.RenderType renderType;

    public ScoreboardObjective(Scoreboard scoreboard, String string, ScoreboardCriterion scoreboardCriterion, String string2) {
        this.scoreboard = scoreboard;
        this.name = string;
        this.criterion = scoreboardCriterion;
        this.displayName = string2;
        this.renderType = scoreboardCriterion.getRenderType();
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

    public Text generateBracketedDisplayName() {
        Text text = TextUtils.wrapInSquareBrackets(new LiteralText(this.displayName));
        text.getStyle().setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new LiteralText(this.getName())));
        return text;
    }

    @Environment(EnvType.CLIENT)
    public void setDisplayName(String string) {
        this.displayName = string;
        this.scoreboard.onObjectiveChanged(this);
    }

    @Environment(EnvType.CLIENT)
    public ScoreboardCriterion.RenderType getRenderType() {
        return this.renderType;
    }

    @Environment(EnvType.CLIENT)
    public void setRenderType(ScoreboardCriterion.RenderType renderType) {
        this.renderType = renderType;
        this.scoreboard.onObjectiveChanged(this);
    }
}

