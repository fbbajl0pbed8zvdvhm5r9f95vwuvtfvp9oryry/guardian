package net.minecraft.scoreboard.criterion;

import java.util.List;
import net.minecraft.entity.mob.player.PlayerEntity;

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
    public int countScore(List<PlayerEntity> var1) {
        return 0;
    }

    @Override
    public boolean isReadOnly() {
        return false;
    }
}

