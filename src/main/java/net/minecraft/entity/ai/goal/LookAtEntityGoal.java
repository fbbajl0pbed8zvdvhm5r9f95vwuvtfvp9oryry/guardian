package net.minecraft.entity.ai.goal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;

public class LookAtEntityGoal extends Goal {
    protected MobEntity mob;
    protected Entity target;
    protected float range;
    private int lookTime;
    private float chance;
    protected Class targetType;

    public LookAtEntityGoal(MobEntity var1, Class var2, float var3) {
        this.mob = var1;
        this.targetType = var2;
        this.range = var3;
        this.chance = 0.02F;
        this.setCategoryBits(2);
    }

    public LookAtEntityGoal(MobEntity var1, Class var2, float var3, float var4) {
        this.mob = var1;
        this.targetType = var2;
        this.range = var3;
        this.chance = var4;
        this.setCategoryBits(2);
    }

    @Override
    public boolean canStart() {
        if (this.mob.getRandom().nextFloat() >= this.chance) {
            return false;
        }

        if (this.mob.getTarget() != null) {
            this.target = this.mob.getTarget();
        }

        if (this.targetType == PlayerEntity.class) {
            this.target = this.mob.world.getClosestPlayer(this.mob, this.range);
        } else {
            this.target = this.mob.world.getEntitiesByClass(this.targetType, this.mob.getBoundingBox().expand(this.range, 3.0, this.range), this.mob);
        }

        return this.target != null;
    }

    @Override
    public boolean shouldContinue() {
        if (!this.target.isAlive()) {
            return false;
        } else {
            return this.mob.squaredDistanceTo(this.target) > this.range * this.range ? false : this.lookTime > 0;
        }
    }

    @Override
    public void start() {
        this.lookTime = 40 + this.mob.getRandom().nextInt(40);
    }

    @Override
    public void stop() {
        this.target = null;
    }

    @Override
    public void tick() {
        this.mob.getLookControl().lookAt(this.target.x, this.target.y + this.target.getEyeHeight(), this.target.z, 10.0F, this.mob.getLookPitchSpeed());
        this.lookTime--;
    }
}

