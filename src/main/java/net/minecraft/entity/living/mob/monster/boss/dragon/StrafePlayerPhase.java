package net.minecraft.entity.living.mob.monster.boss.dragon;

import javax.annotation.Nullable;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.projectile.DragonFireballEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StrafePlayerPhase extends AbstractEnderDragonPhaseInstance {
    private static final Logger LOGGER = LogManager.getLogger();
    private int fireballCount;
    private Path path;
    private Vec3d target;
    private LivingEntity attackTarget;
    private boolean clockwise;

    public StrafePlayerPhase(EnderDragonEntity enderDragonEntity) {
        super(enderDragonEntity);
    }

    @Override
    public void serverTick() {
        if (this.attackTarget == null) {
            LOGGER.warn("Skipping player strafe phase because no player was found");
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
        } else {
            if (this.path != null && this.path.isDone()) {
                double d = this.attackTarget.x;
                double e = this.attackTarget.z;
                double f = d - this.dragon.x;
                double g = e - this.dragon.z;
                double h = MathHelper.sqrt(f * f + g * g);
                double i = Math.min(0.4F + h / 80.0 - 1.0, 10.0);
                this.target = new Vec3d(d, this.attackTarget.y + i, e);
            }

            double j = this.target == null ? 0.0 : this.target.squaredDistanceTo(this.dragon.x, this.dragon.y, this.dragon.z);
            if (j < 100.0 || j > 22500.0) {
                this.findTarget();
            }

            double k = 64.0;
            if (this.attackTarget.squaredDistanceTo(this.dragon) < 4096.0) {
                if (this.dragon.canSee(this.attackTarget)) {
                    this.fireballCount++;
                    Vec3d vec3d = new Vec3d(this.attackTarget.x - this.dragon.x, 0.0, this.attackTarget.z - this.dragon.z).normalize();
                    Vec3d vec3d2 = new Vec3d(
                            MathHelper.sin(this.dragon.yaw * (float) (Math.PI / 180.0)), 0.0, -MathHelper.cos(this.dragon.yaw * (float) (Math.PI / 180.0))
                        )
                        .normalize();
                    float l = (float)vec3d2.dot(vec3d);
                    float m = (float)(Math.acos(l) * 180.0F / (float)Math.PI);
                    m += 0.5F;
                    if (this.fireballCount >= 5 && m >= 0.0F && m < 10.0F) {
                        double n = 1.0;
                        Vec3d vec3d3 = this.dragon.getRotationVec(1.0F);
                        double o = this.dragon.head.x - vec3d3.x * 1.0;
                        double p = this.dragon.head.y + this.dragon.head.height / 2.0F + 0.5;
                        double q = this.dragon.head.z - vec3d3.z * 1.0;
                        double r = this.attackTarget.x - o;
                        double s = this.attackTarget.y + this.attackTarget.height / 2.0F - (p + this.dragon.head.height / 2.0F);
                        double t = this.attackTarget.z - q;
                        this.dragon.world.doEvent(null, 1017, new BlockPos(this.dragon), 0);
                        DragonFireballEntity dragonFireballEntity = new DragonFireballEntity(this.dragon.world, this.dragon, r, s, t);
                        dragonFireballEntity.x = o;
                        dragonFireballEntity.y = p;
                        dragonFireballEntity.z = q;
                        this.dragon.world.addEntity(dragonFireballEntity);
                        this.fireballCount = 0;
                        if (this.path != null) {
                            while (!this.path.isDone()) {
                                this.path.advance();
                            }
                        }

                        this.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
                    }
                } else if (this.fireballCount > 0) {
                    this.fireballCount--;
                }
            } else if (this.fireballCount > 0) {
                this.fireballCount--;
            }
        }
    }

    private void findTarget() {
        if (this.path == null || this.path.isDone()) {
            int i = this.dragon.getNearestPathNodeIndex();
            int j = i;
            if (this.dragon.getRandom().nextInt(8) == 0) {
                this.clockwise = !this.clockwise;
                j += 6;
            }

            if (this.clockwise) {
                j++;
            } else {
                j--;
            }

            if (this.dragon.getFight() != null && this.dragon.getFight().getAliveCrystalCount() >= 0) {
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
            if (this.path != null) {
                this.path.advance();
            }
        }

        this.followPath();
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

    @Override
    public void start() {
        this.fireballCount = 0;
        this.target = null;
        this.path = null;
        this.attackTarget = null;
    }

    public void setTarget(LivingEntity livingEntity) {
        this.attackTarget = livingEntity;
        int i = this.dragon.getNearestPathNodeIndex();
        int j = this.dragon.getNearestPathNodeIndex(this.attackTarget.x, this.attackTarget.y, this.attackTarget.z);
        int k = MathHelper.floor(this.attackTarget.x);
        int l = MathHelper.floor(this.attackTarget.z);
        double d = k - this.dragon.x;
        double e = l - this.dragon.z;
        double f = MathHelper.sqrt(d * d + e * e);
        double g = Math.min(0.4F + f / 80.0 - 1.0, 10.0);
        int m = MathHelper.floor(this.attackTarget.y + g);
        PathNode pathNode = new PathNode(k, m, l);
        this.path = this.dragon.findPath(i, j, pathNode);
        if (this.path != null) {
            this.path.advance();
            this.followPath();
        }
    }

    @Nullable
    @Override
    public Vec3d getTarget() {
        return this.target;
    }

    @Override
    public EnderDragonPhase<StrafePlayerPhase> getPhase() {
        return EnderDragonPhase.STRAFE_PLAYER;
    }
}

