package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;

final class class_4560 implements Predicate {
    class_4560(Box var1) {
        this.field_11873 = var1;
    }

    public boolean apply(Entity var1) {
        return var1.x < this.field_11873.minX || var1.y < this.field_11873.minY || var1.z < this.field_11873.minZ
            ? false
            : !(var1.x >= this.field_11873.maxX) && !(var1.y >= this.field_11873.maxY) && !(var1.z >= this.field_11873.maxZ);
    }
}

