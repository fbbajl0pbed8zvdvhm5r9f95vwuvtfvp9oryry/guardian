package net.minecraft.entity.living.mob;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.Entity;

public class MobVisibilityCache {
    private final MobEntity mob;
    private final List<Entity> visibleEntities = Lists.newArrayList();
    private final List<Entity> invisibleEntities = Lists.newArrayList();

    public MobVisibilityCache(MobEntity mobEntity) {
        this.mob = mobEntity;
    }

    public void clear() {
        this.visibleEntities.clear();
        this.invisibleEntities.clear();
    }

    public boolean canSee(Entity entity) {
        if (this.visibleEntities.contains(entity)) {
            return true;
        }

        if (this.invisibleEntities.contains(entity)) {
            return false;
        }

        this.mob.world.m_29372137().push("canSee");
        boolean bl = this.mob.canSee(entity);
        this.mob.world.m_29372137().pop();
        if (bl) {
            this.visibleEntities.add(entity);
        } else {
            this.invisibleEntities.add(entity);
        }

        return bl;
    }
}

