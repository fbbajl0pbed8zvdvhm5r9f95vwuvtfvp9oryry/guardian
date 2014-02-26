package net.minecraft.scoreboard.criterion;

import java.util.List;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class HealthCriterion extends GenericCriterion {
    public HealthCriterion(String var1) {
        super(var1);
    }

    @Override
    public int countScore(List var1) {
        float var2 = 0.0F;

        for (PlayerEntity var4 : var1) {
            var2 += var4.getHealth() + var4.getAbsorption();
        }

        if (var1.size() > 0) {
            var2 /= var1.size();
        }

        return MathHelper.ceil(var2);
    }

    @Override
    public boolean isReadOnly() {
        return true;
    }

    @Override
    public ScoreboardCriterion__RenderType getRenderType() {
        return ScoreboardCriterion__RenderType.HEARTS;
    }
}

