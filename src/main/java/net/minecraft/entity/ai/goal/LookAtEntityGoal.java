package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;

public class LookAtEntityGoal extends Goal {
    protected MobEntity mob;
    protected Entity targetEntity;
    protected float range;
    private int lookTime;
    private final float chance;
    protected Class<? extends Entity> tagetType;

    public LookAtEntityGoal(MobEntity mobEntity, Class<? extends Entity> class_, float f) {
        this.mob = mobEntity;
        this.tagetType = class_;
        this.range = f;
        this.chance = 0.02F;
        this.setControls(2);
    }

    public LookAtEntityGoal(MobEntity mobEntity, Class<? extends Entity> class_, float f, float g) {
        this.mob = mobEntity;
        this.tagetType = class_;
        this.range = f;
        this.chance = g;
        this.setControls(2);
    }

    @Override
    public boolean canStart() {
        if (this.mob.getRandom().nextFloat() >= this.chance) {
            return false;
        }

        if (this.mob.getAttackTarget() != null) {
            this.targetEntity = this.mob.getAttackTarget();
        }

        if (this.tagetType == PlayerEntity.class) {
            Predicate<Entity> predicate = Predicates.and(EntityFilter.NOT_SPECTATOR, EntityFilter.isNotMounting(this.mob));
            this.targetEntity = this.mob.world.getNearestPlayer(this.mob.x, this.mob.y, this.mob.z, this.range, predicate);
        } else {
            this.targetEntity = this.mob.world.getNearestEntity(this.tagetType, this.mob.getShape().grown(this.range, 3.0, this.range), this.mob);
        }

        return this.targetEntity != null;
    }

    @Override
    public boolean shouldContinue() {
        if (!this.targetEntity.isAlive()) {
            return false;
        } else {
            return this.mob.squaredDistanceTo(this.targetEntity) > this.range * this.range ? false : this.lookTime > 0;
        }
    }

    @Override
    public void start() {
        this.lookTime = 40 + this.mob.getRandom().nextInt(40);
    }

    @Override
    public void stop() {
        this.targetEntity = null;
    }

    @Override
    public void tick() {
        this.mob
            .getLookControl()
            .lookAt(
                this.targetEntity.x,
                this.targetEntity.y + this.targetEntity.getEyeHeight(),
                this.targetEntity.z,
                this.mob.getMaxHeadRotation(),
                this.mob.getLookPitchSpeed()
            );
        this.lookTime--;
    }
}

