package net.minecraft.entity.mob;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.Entity;

public class MobVisibilityCache {
    MobEntity owner;
    List visibleEntities = Lists.newArrayList();
    List invisibleEntities = Lists.newArrayList();

    public MobVisibilityCache(MobEntity var1) {
        this.owner = var1;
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

        this.owner.world.profiler.push("canSee");
        boolean var2 = this.owner.canSee(var1);
        this.owner.world.profiler.pop();
        if (var2) {
            this.visibleEntities.add(var1);
        } else {
            this.invisibleEntities.add(var1);
        }

        return var2;
    }
}

