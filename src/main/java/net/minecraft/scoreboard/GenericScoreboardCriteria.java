package net.minecraft.scoreboard;

import java.util.List;

public class GenericScoreboardCriteria implements ScoreboardCriterion {
    private final String name;

    public GenericScoreboardCriteria(String var1) {
        this.name = var1;
        ScoreboardCriterion.OBJECTIVES.put(var1, this);
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public int method_4918(List var1) {
        return 0;
    }

    @Override
    public boolean isReadOnly() {
        return false;
    }
}

