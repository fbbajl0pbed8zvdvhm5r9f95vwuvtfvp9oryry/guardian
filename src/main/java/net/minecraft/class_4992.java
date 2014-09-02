package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.HostileEntity;

class class_4992 implements Predicate {
    class_4992(HostileEntity var1) {
        this.field_22425 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof CreeperEntity && ((CreeperEntity)var1).getFuseSpeed() > 0;
    }
}

