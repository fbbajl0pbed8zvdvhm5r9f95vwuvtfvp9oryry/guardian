package net.minecraft.entity.living.mob.monster.boss.dragon;

import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.feature.EndExitPortalFeature;

public class DyingPhase extends AbstractEnderDragonPhaseInstance {
    private Vec3d target;
    private int dyingTime;

    public DyingPhase(EnderDragonEntity enderDragonEntity) {
        super(enderDragonEntity);
    }

    @Override
    public void clientTick() {
        if (this.dyingTime++ % 10 == 0) {
            float f = (this.dragon.getRandom().nextFloat() - 0.5F) * 8.0F;
            float g = (this.dragon.getRandom().nextFloat() - 0.5F) * 4.0F;
            float h = (this.dragon.getRandom().nextFloat() - 0.5F) * 8.0F;
            this.dragon.world.addParticle(ParticleTypes.EXPLOSION_EMITTER, this.dragon.x + f, this.dragon.y + 2.0 + g, this.dragon.z + h, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public void serverTick() {
        this.dyingTime++;
        if (this.target == null) {
            BlockPos blockPos = this.dragon.world.getHeight(HeightMap.Type.MOTION_BLOCKING, EndExitPortalFeature.PORTAL_POS);
            this.target = new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        }

        double d = this.target.squaredDistanceTo(this.dragon.x, this.dragon.y, this.dragon.z);
        if (!(d < 100.0) && !(d > 22500.0) && !this.dragon.collidingHorizontally && !this.dragon.collidingVertically) {
            this.dragon.setHealth(1.0F);
        } else {
            this.dragon.setHealth(0.0F);
        }
    }

    @Override
    public void start() {
        this.target = null;
        this.dyingTime = 0;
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
    public EnderDragonPhase<DyingPhase> getPhase() {
        return EnderDragonPhase.DYING;
    }
}

