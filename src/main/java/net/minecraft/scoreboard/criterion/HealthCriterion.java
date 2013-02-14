package net.minecraft.scoreboard.criterion;

import java.util.List;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class HealthCriterion extends GenericCriterion {
    public HealthCriterion(String var1) {
        super(var1);
    }

    @Override
    public int countScore(List<PlayerEntity> var1) {
        float var2 = 0.0F;

        for (PlayerEntity var4 : var1) {
            int var5 = var4.getHealth();
            float var6 = var4.getMaxHealth();
            if (var5 < 0) {
                var5 = 0;
            }

            if (var5 > var6) {
                var5 = var4.getMaxHealth();
            }

            var2 += var5 / var6;
        }

        if (var1.size() > 0) {
            var2 /= var1.size();
        }

        return MathHelper.floor(var2 * 19.0F) + (var2 > 0.0F ? 1 : 0);
    }

    @Override
    public boolean isReadOnly() {
        return true;
    }
}

