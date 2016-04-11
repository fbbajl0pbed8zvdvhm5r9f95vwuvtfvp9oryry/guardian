package net.minecraft.entity.living.mob.monster.boss.dragon;

import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.util.math.Vec3d;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChargingPlayerPhase extends AbstractEnderDragonPhaseInstance {
    private static final Logger LOGGER = LogManager.getLogger();
    private Vec3d target;
    private int targetTime = 0;

    public ChargingPlayerPhase(EnderDragonEntity enderDragonEntity) {
        super(enderDragonEntity);
    }

    @Override
    public void serverTick() {
        if (this.target == null) {
            LOGGER.warn("Aborting charge player as no target was set.");
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
        } else if (this.targetTime > 0 && this.targetTime++ >= 10) {
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
        } else {
            double d = this.target.squaredDistanceTo(this.dragon.x, this.dragon.y, this.dragon.z);
            if (d < 100.0 || d > 22500.0 || this.dragon.collidingHorizontally || this.dragon.collidingVertically) {
                this.targetTime++;
            }
        }
    }

    @Override
    public void start() {
        this.target = null;
        this.targetTime = 0;
    }

    public void setTarget(Vec3d vec3d) {
        this.target = vec3d;
    }

    @Override
    public float getFlightSpeed() {
        return 3.0F;
    }

    @Nullable
    @Override
    public Vec3d getTarget() {
        return this.target;
    }

    @Override
    public EnderDragonPhase<ChargingPlayerPhase> getPhase() {
        return EnderDragonPhase.CHARGING_PLAYER;
    }
}

