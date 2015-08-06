package net.minecraft.scoreboard.criterion;

public class GenericCriterion implements ScoreboardCriterion {
    private final String name;

    public GenericCriterion(String string) {
        this.name = string;
        ScoreboardCriterion.BY_NAME.put(string, this);
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public boolean isReadOnly() {
        return false;
    }

    @Override
    public ScoreboardCriterion.RenderType getRenderType() {
        return ScoreboardCriterion.RenderType.INTEGER;
    }
}

