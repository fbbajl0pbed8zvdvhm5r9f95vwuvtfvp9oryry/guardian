package net.minecraft.scoreboard.criterion;

import net.minecraft.text.Formatting;

public class ColoredCriterion implements ScoreboardCriterion {
    private final String name;

    public ColoredCriterion(String string, Formatting formatting) {
        this.name = string + formatting.getName();
        ScoreboardCriterion.BY_NAME.put(this.name, this);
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

