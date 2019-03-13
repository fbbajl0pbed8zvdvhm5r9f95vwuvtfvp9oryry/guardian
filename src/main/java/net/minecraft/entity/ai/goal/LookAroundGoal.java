package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.mob.MobEntity;

public class LookAroundGoal extends Goal {
    private final MobEntity entity;
    private double deltaX;
    private double deltaZ;
    private int lookTime;

    public LookAroundGoal(MobEntity mobEntity) {
        this.entity = mobEntity;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888, Goal.C_6614172.f_7007310));
    }

    @Override
    public boolean canStart() {
        return this.entity.getRandom().nextFloat() < 0.02F;
    }

    @Override
    public boolean shouldContinue() {
        return this.lookTime >= 0;
    }

    @Override
    public void start() {
        double d = (Math.PI * 2) * this.entity.getRandom().nextDouble();
        this.deltaX = Math.cos(d);
        this.deltaZ = Math.sin(d);
        this.lookTime = 20 + this.entity.getRandom().nextInt(20);
    }

    @Override
    public void tick() {
        this.lookTime--;
        this.entity
            .getLookControl()
            .lookAt(
                this.entity.x + this.deltaX,
                this.entity.y + this.entity.getEyeHeight(),
                this.entity.z + this.deltaZ,
                this.entity.getMaxHeadRotation(),
                this.entity.getLookPitchSpeed()
            );
    }
}

