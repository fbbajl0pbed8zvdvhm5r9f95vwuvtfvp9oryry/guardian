package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.player.PlayerEntity;

class class_2650 implements Predicate {
    private GuardianEntity field_12084;

    public class_2650(GuardianEntity var1) {
        this.field_12084 = var1;
    }

    public boolean apply(LivingEntity var1) {
        return (var1 instanceof PlayerEntity || var1 instanceof SquidEntity) && var1.squaredDistanceTo(this.field_12084) > 9.0;
    }
}

