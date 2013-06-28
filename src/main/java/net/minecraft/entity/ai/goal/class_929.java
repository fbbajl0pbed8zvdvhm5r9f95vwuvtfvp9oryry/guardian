package net.minecraft.entity.ai.goal;

import java.util.Comparator;
import net.minecraft.entity.Entity;

public class class_929 implements Comparator {
    private final Entity field_3631;

    public class_929(Entity var1) {
        this.field_3631 = var1;
    }

    public int compare(Entity var1, Entity var2) {
        double var3 = this.field_3631.squaredDistanceTo(var1);
        double var5 = this.field_3631.squaredDistanceTo(var2);
        if (var3 < var5) {
            return -1;
        } else {
            return var3 > var5 ? 1 : 0;
        }
    }
}

