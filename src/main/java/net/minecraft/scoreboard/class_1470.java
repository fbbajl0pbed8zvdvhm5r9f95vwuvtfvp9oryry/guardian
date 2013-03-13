package net.minecraft.scoreboard;

import java.util.Comparator;

final class class_1470 implements Comparator {
    public int compare(ScoreboardPlayerScore var1, ScoreboardPlayerScore var2) {
        if (var1.getScore() > var2.getScore()) {
            return 1;
        } else {
            return var1.getScore() < var2.getScore() ? -1 : 0;
        }
    }
}

