package net.minecraft.entity.living.mob.monster.boss.dragon;

import javax.annotation.Nullable;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.feature.EndExitPortalFeature;

public class LandingApproachPhase extends AbstractEnderDragonPhaseInstance {
    private static final C_33411697 f_07187273 = new C_33411697().m_19840068(128.0);
    private Path path;
    private Vec3d target;

    public LandingApproachPhase(EnderDragonEntity enderDragonEntity) {
        super(enderDragonEntity);
    }

    @Override
    public EnderDragonPhase<LandingApproachPhase> getPhase() {
        return EnderDragonPhase.LANDING_APPROACH;
    }

    @Override
    public void start() {
        this.path = null;
        this.target = null;
    }

    @Override
    public void serverTick() {
        double d = this.target == null ? 0.0 : this.target.squaredDistanceTo(this.dragon.x, this.dragon.y, this.dragon.z);
        if (d < 100.0 || d > 22500.0 || this.dragon.collidingHorizontally || this.dragon.collidingVertically) {
            this.findTarget();
        }
    }

    @Nullable
    @Override
    public Vec3d getTarget() {
        return this.target;
    }

    private void findTarget() {
        if (this.path == null || this.path.isDone()) {
            int i = this.dragon.getNearestPathNodeIndex();
            BlockPos blockPos = this.dragon.world.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, EndExitPortalFeature.PORTAL_POS);
            PlayerEntity playerEntity = this.dragon.world.m_74058616(f_07187273, blockPos.getX(), blockPos.getY(), blockPos.getZ());
            int j;
            if (playerEntity != null) {
                Vec3d vec3d = new Vec3d(playerEntity.x, 0.0, playerEntity.z).normalize();
                j = this.dragon.getNearestPathNodeIndex(-vec3d.x * 40.0, 105.0, -vec3d.z * 40.0);
            } else {
                j = this.dragon.getNearestPathNodeIndex(40.0, blockPos.getY(), 0.0);
            }

            PathNode pathNode = new PathNode(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            this.path = this.dragon.findPath(i, j, pathNode);
            if (this.path != null) {
                this.path.advance();
            }
        }

        this.followPath();
        if (this.path != null && this.path.isDone()) {
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.LANDING);
        }
    }

    private void followPath() {
        if (this.path != null && !this.path.isDone()) {
            Vec3d vec3d = this.path.getCurrentPos();
            this.path.advance();
            double d = vec3d.x;
            double e = vec3d.z;

            double f;
            do {
                f = vec3d.y + this.dragon.getRandom().nextFloat() * 20.0F;
            } while (f < vec3d.y);

            this.target = new Vec3d(d, f, e);
        }
    }
}

