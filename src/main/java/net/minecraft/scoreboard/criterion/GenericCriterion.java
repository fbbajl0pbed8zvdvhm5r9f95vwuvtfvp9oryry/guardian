package net.minecraft.scoreboard.criterion;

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
}

