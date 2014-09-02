package net.minecraft.scoreboard;

import java.util.List;
import net.minecraft.class_2292;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class HealthScoreboardCriteria extends GenericScoreboardCriteria {
    public HealthScoreboardCriteria(String var1) {
        super(var1);
    }

    @Override
    public int method_4918(List var1) {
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
    public class_2292 method_9367() {
        return class_2292.HEARTS;
    }
}

