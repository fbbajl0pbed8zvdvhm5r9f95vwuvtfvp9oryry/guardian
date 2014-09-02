package net.minecraft;

import java.util.Comparator;
import net.minecraft.scoreboard.ScoreboardPlayerScore;

final class class_4715 implements Comparator {
    public int compare(ScoreboardPlayerScore var1, ScoreboardPlayerScore var2) {
        if (var1.getScore() > var2.getScore()) {
            return 1;
        } else {
            return var1.getScore() < var2.getScore() ? -1 : var2.getPlayerName().compareToIgnoreCase(var1.getPlayerName());
        }
    }
}

