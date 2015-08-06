package net.minecraft.scoreboard.criterion;

public class HealthCriterion extends GenericCriterion {
    public HealthCriterion(String string) {
        super(string);
    }

    @Override
    public boolean isReadOnly() {
        return true;
    }

    @Override
    public ScoreboardCriterion.RenderType getRenderType() {
        return ScoreboardCriterion.RenderType.HEARTS;
    }
}

