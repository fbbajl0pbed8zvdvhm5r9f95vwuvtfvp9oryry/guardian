package net.minecraft.scoreboard;

import java.util.Comparator;

final class ScoreboardScore__94339314 implements Comparator {
    public int compare(ScoreboardScore var1, ScoreboardScore var2) {
        if (var1.get() > var2.get()) {
            return 1;
        } else {
            return var1.get() < var2.get() ? -1 : var2.getOwner().compareToIgnoreCase(var1.getOwner());
        }
    }
}

