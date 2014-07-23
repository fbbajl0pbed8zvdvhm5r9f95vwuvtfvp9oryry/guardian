package net.minecraft.server.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;

final class TargetSelector__6485688 implements Predicate {
    TargetSelector__6485688(Box var1) {
        this.f_9513546 = var1;
    }

    public boolean apply(Entity var1) {
        return var1.x < this.f_9513546.minX || var1.y < this.f_9513546.minY || var1.z < this.f_9513546.minZ
            ? false
            : !(var1.x >= this.f_9513546.maxX) && !(var1.y >= this.f_9513546.maxY) && !(var1.z >= this.f_9513546.maxZ);
    }
}

