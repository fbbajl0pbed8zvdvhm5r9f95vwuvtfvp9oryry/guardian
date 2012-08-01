package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.MobEntity;

public class LookAroundGoal extends Goal {
    private MobEntity mob;
    private double deltaX;
    private double deltaZ;
    private int lookTime = 0;

    public LookAroundGoal(MobEntity var1) {
        this.mob = var1;
        this.setCategoryBits(3);
    }

    @Override
    public boolean canStart() {
        return this.mob.method_2618().nextFloat() < 0.02F;
    }

    @Override
    public boolean shouldContinue() {
        return this.lookTime >= 0;
    }

    @Override
    public void start() {
        double var1 = (Math.PI * 2) * this.mob.method_2618().nextDouble();
        this.deltaX = Math.cos(var1);
        this.deltaZ = Math.sin(var1);
        this.lookTime = 20 + this.mob.method_2618().nextInt(20);
    }

    @Override
    public void tick() {
        this.lookTime--;
        this.mob
            .getLookControl()
            .lookAt(this.mob.x + this.deltaX, this.mob.y + this.mob.getEyeHeight(), this.mob.z + this.deltaZ, 10.0F, this.mob.getLookPitchSpeed());
    }
}

