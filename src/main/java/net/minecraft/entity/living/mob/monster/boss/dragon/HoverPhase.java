package net.minecraft.entity.living.mob.monster.boss.dragon;

import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.util.math.Vec3d;

public class HoverPhase extends AbstractEnderDragonPhaseInstance {
    private Vec3d target;

    public HoverPhase(EnderDragonEntity enderDragonEntity) {
        super(enderDragonEntity);
    }

    @Override
    public void serverTick() {
        if (this.target == null) {
            this.target = new Vec3d(this.dragon.x, this.dragon.y, this.dragon.z);
        }
    }

    @Override
    public boolean isSitting() {
        return true;
    }

    @Override
    public void start() {
        this.target = null;
    }

    @Override
    public float getFlightSpeed() {
        return 1.0F;
    }

    @Nullable
    @Override
    public Vec3d getTarget() {
        return this.target;
    }

    @Override
    public EnderDragonPhase<HoverPhase> getPhase() {
        return EnderDragonPhase.HOVER;
    }
}

