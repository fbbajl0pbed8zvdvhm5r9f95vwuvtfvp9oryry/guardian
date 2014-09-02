package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.scoreboard.AbstractTeam;

final class class_4599 implements Predicate {
    class_4599(String var1, boolean var2) {
        this.field_11878 = var1;
        this.field_11879 = var2;
    }

    public boolean apply(Entity var1) {
        if (!(var1 instanceof LivingEntity)) {
            return false;
        }

        LivingEntity var2 = (LivingEntity)var1;
        AbstractTeam var3 = var2.getScoreboardTeam();
        String var4 = var3 == null ? "" : var3.getName();
        return var4.equals(this.field_11878) != this.field_11879;
    }
}

