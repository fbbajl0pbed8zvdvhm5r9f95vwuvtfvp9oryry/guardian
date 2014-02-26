package net.minecraft.scoreboard.criterion;

import java.util.List;

public class GenericCriterion implements ScoreboardCriterion {
    private final String name;

    public GenericCriterion(String var1) {
        this.name = var1;
        ScoreboardCriterion.BY_NAME.put(var1, this);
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

