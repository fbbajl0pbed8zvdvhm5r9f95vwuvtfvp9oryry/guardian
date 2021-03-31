package net.minecraft.world.entity.ai.navigation;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;

public class GroundPathNavigation extends PathNavigation {
    private boolean avoidSun;

    public GroundPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    protected PathFinder createPathFinder(int i) {
        this.nodeEvaluator = new WalkNodeEvaluator();
        this.nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(this.nodeEvaluator, i);
    }

    protected boolean canUpdatePath() {
        return this.mob.isOnGround() || this.isInLiquid() || this.mob.isPassenger();
    }

    protected Vec3 getTempMobPos() {
        return new Vec3(this.mob.getX(), (double)this.getSurfaceY(), this.mob.getZ());
    }

    public Path createPath(BlockPos blockPos, int i) {
        BlockPos blockPos3;
        if (this.level.getBlockState(blockPos).isAir()) {
            for(blockPos3 = blockPos.below(); blockPos3.getY() > this.level.getMinBuildHeight() && this.level.getBlockState(blockPos3).isAir(); blockPos3 = blockPos3.below()) {
            }

            if (blockPos3.getY() > this.level.getMinBuildHeight()) {
                return super.createPath(blockPos3.above(), i);
            }

            while(blockPos3.getY() < this.level.getMaxBuildHeight() && this.level.getBlockState(blockPos3).isAir()) {
                blockPos3 = blockPos3.above();
            }

            blockPos = blockPos3;
        }

        if (!this.level.getBlockState(blockPos).getMaterial().isSolid()) {
            return super.createPath(blockPos, i);
        } else {
            for(blockPos3 = blockPos.above(); blockPos3.getY() < this.level.getMaxBuildHeight() && this.level.getBlockState(blockPos3).getMaterial().isSolid(); blockPos3 = blockPos3.above()) {
            }

            return super.createPath(blockPos3, i);
        }
    }

    public Path createPath(Entity entity, int i) {
        return this.createPath(entity.blockPosition(), i);
    }

    private int getSurfaceY() {
        if (this.mob.isInWater() && this.canFloat()) {
            int i = this.mob.getBlockY();
            BlockState blockState = this.level.getBlockState(new BlockPos(this.mob.getX(), (double)i, this.mob.getZ()));
            int j = 0;

            do {
                if (!blockState.is(Blocks.WATER)) {
                    return i;
                }

                ++i;
                blockState = this.level.getBlockState(new BlockPos(this.mob.getX(), (double)i, this.mob.getZ()));
                ++j;
            } while(j <= 16);

            return this.mob.getBlockY();
        } else {
            return Mth.floor(this.mob.getY() + 0.5);
        }
    }

    protected void trimPath() {
        super.trimPath();
        if (this.avoidSun) {
            if (this.level.canSeeSky(new BlockPos(this.mob.getX(), this.mob.getY() + 0.5, this.mob.getZ()))) {
                return;
            }

            for(int i = 0; i < this.path.getNodeCount(); ++i) {
                Node node = this.path.getNode(i);
                if (this.level.canSeeSky(new BlockPos(node.x, node.y, node.z))) {
                    this.path.truncateNodes(i);
                    return;
                }
            }
        }

    }

    protected boolean canMoveDirectly(Vec3 vec3, Vec3 vec32, int i, int j, int k) {
        int l = Mth.floor(vec3.x);
        int m = Mth.floor(vec3.z);
        double d = vec32.x - vec3.x;
        double e = vec32.z - vec3.z;
        double f = d * d + e * e;
        if (f < 1.0E-8) {
            return false;
        } else {
            double g = 1.0 / Math.sqrt(f);
            d *= g;
            e *= g;
            i += 2;
            k += 2;
            if (!this.canWalkOn(l, Mth.floor(vec3.y), m, i, j, k, vec3, d, e)) {
                return false;
            } else {
                i -= 2;
                k -= 2;
                double h = 1.0 / Math.abs(d);
                double n = 1.0 / Math.abs(e);
                double o = (double)l - vec3.x;
                double p = (double)m - vec3.z;
                if (d >= 0.0) {
                    ++o;
                }

                if (e >= 0.0) {
                    ++p;
                }

                o /= d;
                p /= e;
                int q = d < 0.0 ? -1 : 1;
                int r = e < 0.0 ? -1 : 1;
                int s = Mth.floor(vec32.x);
                int t = Mth.floor(vec32.z);
                int u = s - l;
                int v = t - m;

                do {
                    if (u * q <= 0 && v * r <= 0) {
                        return true;
                    }

                    if (o < p) {
                        o += h;
                        l += q;
                        u = s - l;
                    } else {
                        p += n;
                        m += r;
                        v = t - m;
                    }
                } while(this.canWalkOn(l, Mth.floor(vec3.y), m, i, j, k, vec3, d, e));

                return false;
            }
        }
    }

    private boolean canWalkOn(int i, int j, int k, int l, int m, int n, Vec3 vec3, double d, double e) {
        int o = i - l / 2;
        int p = k - n / 2;
        if (!this.canWalkAbove(o, j, p, l, m, n, vec3, d, e)) {
            return false;
        } else {
            for(int q = o; q < o + l; ++q) {
                for(int r = p; r < p + n; ++r) {
                    double f = (double)q + 0.5 - vec3.x;
                    double g = (double)r + 0.5 - vec3.z;
                    if (!(f * d + g * e < 0.0)) {
                        BlockPathTypes blockPathTypes = this.nodeEvaluator.getBlockPathType(this.level, q, j - 1, r, this.mob, l, m, n, true, true);
                        if (!this.hasValidPathType(blockPathTypes)) {
                            return false;
                        }

                        blockPathTypes = this.nodeEvaluator.getBlockPathType(this.level, q, j, r, this.mob, l, m, n, true, true);
                        float h = this.mob.getPathfindingMalus(blockPathTypes);
                        if (h < 0.0F || h >= 8.0F) {
                            return false;
                        }

                        if (blockPathTypes == BlockPathTypes.DAMAGE_FIRE || blockPathTypes == BlockPathTypes.DANGER_FIRE || blockPathTypes == BlockPathTypes.DAMAGE_OTHER) {
                            return false;
                        }
                    }
                }
            }

            return true;
        }
    }

    protected boolean hasValidPathType(BlockPathTypes blockPathTypes) {
        if (blockPathTypes == BlockPathTypes.WATER) {
            return false;
        } else if (blockPathTypes == BlockPathTypes.LAVA) {
            return false;
        } else {
            return blockPathTypes != BlockPathTypes.OPEN;
        }
    }

    private boolean canWalkAbove(int i, int j, int k, int l, int m, int n, Vec3 vec3, double d, double e) {
        Iterator var12 = BlockPos.betweenClosed(new BlockPos(i, j, k), new BlockPos(i + l - 1, j + m - 1, k + n - 1)).iterator();

        BlockPos blockPos;
        double f;
        double g;
        do {
            if (!var12.hasNext()) {
                return true;
            }

            blockPos = (BlockPos)var12.next();
            f = (double)blockPos.getX() + 0.5 - vec3.x;
            g = (double)blockPos.getZ() + 0.5 - vec3.z;
        } while(f * d + g * e < 0.0 || this.level.getBlockState(blockPos).isPathfindable(this.level, blockPos, PathComputationType.LAND));

        return false;
    }

    public void setCanOpenDoors(boolean bl) {
        this.nodeEvaluator.setCanOpenDoors(bl);
    }

    public boolean canPassDoors() {
        return this.nodeEvaluator.canPassDoors();
    }

    public void setCanPassDoors(boolean bl) {
        this.nodeEvaluator.setCanPassDoors(bl);
    }

    public boolean canOpenDoors() {
        return this.nodeEvaluator.canPassDoors();
    }

    public void setAvoidSun(boolean bl) {
        this.avoidSun = bl;
    }
}

