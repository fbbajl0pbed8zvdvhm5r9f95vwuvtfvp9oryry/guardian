package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Predicate;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.entity.living.player.PlayerEntity;

class GuardianEntity__GuardianTargetValidator implements Predicate {
    private GuardianEntity guardianEntity;

    public GuardianEntity__GuardianTargetValidator(GuardianEntity var1) {
        this.guardianEntity = var1;
    }

    public boolean apply(LivingEntity var1) {
        return (var1 instanceof PlayerEntity || var1 instanceof SquidEntity) && var1.squaredDistanceTo(this.guardianEntity) > 9.0;
    }
}

