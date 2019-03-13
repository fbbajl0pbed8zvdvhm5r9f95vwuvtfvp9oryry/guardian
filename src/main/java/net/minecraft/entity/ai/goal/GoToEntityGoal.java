package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;

public class GoToEntityGoal extends LookAtEntityGoal {
    public GoToEntityGoal(MobEntity mobEntity, Class<? extends LivingEntity> class_, float f, float g) {
        super(mobEntity, class_, f, g);
        this.setControls(EnumSet.of(Goal.C_6614172.f_7007310, Goal.C_6614172.f_0740888));
    }
}

