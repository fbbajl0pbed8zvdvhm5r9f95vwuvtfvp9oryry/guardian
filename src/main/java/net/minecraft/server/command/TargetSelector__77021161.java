package net.minecraft.server.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;

final class TargetSelector__77021161 implements Predicate {
    TargetSelector__77021161(Box var1) {
        this.f_84257850 = var1;
    }

    public boolean apply(Entity var1) {
        return var1.x < this.f_84257850.minX || var1.y < this.f_84257850.minY || var1.z < this.f_84257850.minZ
            ? false
            : !(var1.x >= this.f_84257850.maxX) && !(var1.y >= this.f_84257850.maxY) && !(var1.z >= this.f_84257850.maxZ);
    }
}

