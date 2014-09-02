package net.minecraft.scoreboard;

import java.util.List;
import net.minecraft.class_2292;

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

    @Override
    public class_2292 method_9367() {
        return class_2292.INTEGER;
    }
}

