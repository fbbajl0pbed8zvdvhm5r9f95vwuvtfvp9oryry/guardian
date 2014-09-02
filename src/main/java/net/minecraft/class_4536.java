package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.player.PlayerEntity;

class class_4536 implements Predicate {
    class_4536(class_2633 var1, Predicate var2, PathAwareEntity var3) {
        this.field_12010 = var1;
        this.field_12008 = var2;
        this.field_12009 = var3;
    }

    public boolean apply(LivingEntity var1) {
        if (this.field_12008 != null && !this.field_12008.apply(var1)) {
            return false;
        }

        if (var1 instanceof CreeperEntity) {
            return false;
        }

        if (var1 instanceof PlayerEntity) {
            double var2 = class_2633.method_11107(this.field_12010);
            if (var1.isSneaking()) {
                var2 *= 0.8F;
            }

            if (var1.isInvisible()) {
                float var4 = ((PlayerEntity)var1).method_4575();
                if (var4 < 0.1F) {
                    var4 = 0.1F;
                }

                var2 *= 0.7F * var4;
            }

            if (var1.distanceTo(this.field_12009) > var2) {
                return false;
            }
        }

        return class_2633.method_11108(this.field_12010, var1, false);
    }
}

