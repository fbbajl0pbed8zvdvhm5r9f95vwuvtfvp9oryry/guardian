package net.minecraft.scoreboard.criterion;

import java.util.List;
import net.minecraft.text.Formatting;

public class ColoredCriterion implements ScoreboardCriterion {
    private final String name;

    public ColoredCriterion(String var1, Formatting var2) {
        this.name = var1 + var2.getName();
        ScoreboardCriterion.BY_NAME.put(this.name, this);
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public int countScore(List var1) {
        return 0;
    }

    @Override
    public boolean isReadOnly() {
        return false;
    }

    @Override
    public ScoreboardCriterion__RenderType getRenderType() {
        return ScoreboardCriterion__RenderType.INTEGER;
    }
}

