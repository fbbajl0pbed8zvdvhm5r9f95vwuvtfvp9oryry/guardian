package net.minecraft.entity.living.mob;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.Entity;

public class MobVisibilityCache {
    MobEntity mob;
    List visibleEntities = Lists.newArrayList();
    List invisibleEntities = Lists.newArrayList();

    public MobVisibilityCache(MobEntity var1) {
        this.mob = var1;
    }

    public void clear() {
        this.visibleEntities.clear();
        this.invisibleEntities.clear();
    }

    public boolean canSee(Entity var1) {
        if (this.visibleEntities.contains(var1)) {
            return true;
        }

        if (this.invisibleEntities.contains(var1)) {
            return false;
        }

        this.mob.world.profiler.push("canSee");
        boolean var2 = this.mob.canSee(var1);
        this.mob.world.profiler.pop();
        if (var2) {
            this.visibleEntities.add(var1);
        } else {
            this.invisibleEntities.add(var1);
        }

        return var2;
    }
}

