package net.minecraft.scoreboard.criterion;

import java.util.List;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class HealthCriterion extends GenericCriterion {
    public HealthCriterion(String string) {
        super(string);
    }

    @Override
    public int countScore(List<PlayerEntity> list) {
        float f = 0.0F;

        for (PlayerEntity playerEntity : list) {
            f += playerEntity.getHealth() + playerEntity.getAbsorption();
        }

        if (list.size() > 0) {
            f /= list.size();
        }

        return MathHelper.ceil(f);
    }

    @Override
    public boolean isReadOnly() {
        return true;
    }

    @Override
    public ScoreboardCriterion.RenderType getRenderType() {
        return ScoreboardCriterion.RenderType.HEARTS;
    }
}

