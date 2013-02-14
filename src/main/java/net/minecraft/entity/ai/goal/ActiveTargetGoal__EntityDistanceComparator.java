package net.minecraft.entity.ai.goal;

import java.util.Comparator;
import net.minecraft.entity.Entity;

public class ActiveTargetGoal__EntityDistanceComparator implements Comparator<Entity> {
    private Entity entity;

    public ActiveTargetGoal__EntityDistanceComparator(ActiveTargetGoal var1, Entity var2) {
        this.f_16185569 = var1;
        this.entity = var2;
    }

    public int compare(Entity var1, Entity var2) {
        double var3 = this.entity.squaredDistanceTo(var1);
        double var5 = this.entity.squaredDistanceTo(var2);
        if (var3 < var5) {
            return -1;
        } else {
            return var3 > var5 ? 1 : 0;
        }
    }
}

