package net.minecraft.scoreboard;

import net.minecraft.stat.Stat;

public class StartupParameter extends GenericScoreboardCriteria {
    private final Stat stat;

    public StartupParameter(Stat var1) {
        super(var1.name);
        this.stat = var1;
    }
}

