package net.minecraft.entity.living.mob.monster.boss.dragon;

import javax.annotation.Nullable;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.feature.EndExitPortalFeature;

public class TakeoffPhase extends AbstractEnderDragonPhaseInstance {
    private boolean ticked;
    private Path path;
    private Vec3d target;

    public TakeoffPhase(EnderDragonEntity enderDragonEntity) {
        super(enderDragonEntity);
    }

    @Override
    public void serverTick() {
        if (!this.ticked && this.path != null) {
            BlockPos blockPos = this.dragon.world.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, EndExitPortalFeature.PORTAL_POS);
            if (!blockPos.m_69706092(this.dragon.m_91583273(), 10.0)) {
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
            }
        } else {
            this.ticked = false;
            this.findTarget();
        }
    }

    @Override
    public void start() {
        this.ticked = true;
        this.path = null;
        this.target = null;
    }

    private void findTarget() {
        int i = this.dragon.getNearestPathNodeIndex();
        Vec3d vec3d = this.dragon.getRotationVectorFromPhase(1.0F);
        int j = this.dragon.getNearestPathNodeIndex(-vec3d.x * 40.0, 105.0, -vec3d.z * 40.0);
        if (this.dragon.getFight() != null && this.dragon.getFight().getAliveCrystalCount() > 0) {
            j %= 12;
            if (j < 0) {
                j += 12;
            }
        } else {
            j -= 12;
            j &= 7;
            j += 12;
        }

        this.path = this.dragon.findPath(i, j, null);
        this.followPath();
    }

    private void followPath() {
        if (this.path != null) {
            this.path.advance();
            if (!this.path.isDone()) {
                Vec3d vec3d = this.path.getCurrentPos();
                this.path.advance();

                double d;
                do {
                    d = vec3d.y + this.dragon.getRandom().nextFloat() * 20.0F;
                } while (d < vec3d.y);

                this.target = new Vec3d(vec3d.x, d, vec3d.z);
            }
        }
    }

    @Nullable
    @Override
    public Vec3d getTarget() {
        return this.target;
    }

    @Override
    public EnderDragonPhase<TakeoffPhase> getPhase() {
        return EnderDragonPhase.TAKEOFF;
    }
}

