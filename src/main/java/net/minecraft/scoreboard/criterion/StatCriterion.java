package net.minecraft.scoreboard.criterion;

import net.minecraft.stat.Stat;

public class StatCriterion extends GenericCriterion {
    private final Stat stat;

    public StatCriterion(Stat var1) {
        super(var1.key);
        this.stat = var1;
    }
}

