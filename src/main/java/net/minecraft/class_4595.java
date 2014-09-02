package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;

final class class_4595 implements Predicate {
    class_4595(int var1, int var2) {
        this.field_11875 = var1;
        this.field_11876 = var2;
    }

    public boolean apply(Entity var1) {
        if (!(var1 instanceof ServerPlayerEntity)) {
            return false;
        }

        ServerPlayerEntity var2 = (ServerPlayerEntity)var1;
        return (this.field_11875 <= -1 || var2.experienceLevel >= this.field_11875) && (this.field_11876 <= -1 || var2.experienceLevel <= this.field_11876);
    }
}

