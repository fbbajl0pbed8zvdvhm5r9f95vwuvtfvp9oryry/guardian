package net.minecraft.scoreboard;

import java.util.List;
import net.minecraft.class_2292;
import net.minecraft.util.Formatting;

public class TeamScoreboardCriteria implements ScoreboardCriterion {
    private final String name;

    public TeamScoreboardCriteria(String var1, Formatting var2) {
        this.name = var1 + var2.getName();
        ScoreboardCriterion.OBJECTIVES.put(this.name, this);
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

