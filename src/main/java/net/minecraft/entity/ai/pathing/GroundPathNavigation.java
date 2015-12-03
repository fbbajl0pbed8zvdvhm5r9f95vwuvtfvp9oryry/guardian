package net.minecraft.entity.ai.pathing;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class GroundPathNavigation extends PathNavigation {
    protected WalkNodeEvaluator nodeEvaluator;
    private boolean avoidSunLight;

    public GroundPathNavigation(MobEntity mobEntity, World world) {
        super(mobEntity, world);
    }

    @Override
    protected PathFinder createPathFinder() {
        this.nodeEvaluator = new WalkNodeEvaluator();
        this.nodeEvaluator.setCanPassThroughDoors(true);
        return new PathFinder(this.nodeEvaluator);
    }

    @Override
    protected boolean canUpdatePath() {
        return this.mob.onGround || this.canFloat() && this.isInLiquid() || this.mob.isRiding();
    }

    @Override
    protected Vec3d getTempPos() {
        return new Vec3d(this.mob.x, this.getSurfaceY(), this.mob.z);
    }

    @Override
    public Path findPath(BlockPos blockPos) {
        if (this.world.getBlockState(blockPos).getMaterial() == Material.AIR) {
            BlockPos blockPos2 = blockPos.down();

            while (blockPos2.getY() > 0 && this.world.getBlockState(blockPos2).getMaterial() == Material.AIR) {
                blockPos2 = blockPos2.down();
            }

            if (blockPos2.getY() > 0) {
                return super.findPath(blockPos2.up());
            }

            while (blockPos2.getY() < this.world.getHeight() && this.world.getBlockState(blockPos2).getMaterial() == Material.AIR) {
                blockPos2 = blockPos2.up();
            }

            blockPos = blockPos2;
        }

        if (!this.world.getBlockState(blockPos).getMaterial().isSolid()) {
            return super.findPath(blockPos);
        }

        BlockPos blockPos3 = blockPos.up();

        while (blockPos3.getY() < this.world.getHeight() && this.world.getBlockState(blockPos3).getMaterial().isSolid()) {
            blockPos3 = blockPos3.up();
        }

        return super.findPath(blockPos3);
    }

    @Override
    public Path findPath(Entity entity) {
        BlockPos blockPos = new BlockPos(entity);
        return this.findPath(blockPos);
    }

    private int getSurfaceY() {
        if (this.mob.isInWater() && this.canFloat()) {
            int i = (int)this.mob.getShape().minY;
            Block block = this.world.getBlockState(new BlockPos(MathHelper.floor(this.mob.x), i, MathHelper.floor(this.mob.z))).getBlock();
            int j = 0;

            while (block == Blocks.FLOWING_WATER || block == Blocks.WATER) {
                block = this.world.getBlockState(new BlockPos(MathHelper.floor(this.mob.x), ++i, MathHelper.floor(this.mob.z))).getBlock();
                if (++j > 16) {
                    return (int)this.mob.getShape().minY;
                }
            }

            return i;
        } else {
            return (int)(this.mob.getShape().minY + 0.5);
        }
    }

    @Override
    protected void trimPath() {
        super.trimPath();

        for (int i = 0; i < this.path.length(); i++) {
            PathNode pathNode = this.path.getNode(i);
            PathNode pathNode2 = i + 1 < this.path.length() ? this.path.getNode(i + 1) : null;
            BlockState blockState = this.world.getBlockState(new BlockPos(pathNode.x, pathNode.y, pathNode.z));
            Block block = blockState.getBlock();
            if (block == Blocks.CAULDRON) {
                this.path.setNode(i, pathNode.clone(pathNode.x, pathNode.y + 1, pathNode.z));
                if (pathNode2 != null && pathNode.y >= pathNode2.y) {
                    this.path.setNode(i + 1, pathNode2.clone(pathNode2.x, pathNode.y + 1, pathNode2.z));
                }
            }
        }

        if (this.avoidSunLight) {
            if (this.world.hasSkyAccess(new BlockPos(MathHelper.floor(this.mob.x), (int)(this.mob.getShape().minY + 0.5), MathHelper.floor(this.mob.z)))) {
                return;
            }

            for (int j = 0; j < this.path.length(); j++) {
                PathNode pathNode3 = this.path.getNode(j);
                if (this.world.hasSkyAccess(new BlockPos(pathNode3.x, pathNode3.y, pathNode3.z))) {
                    this.path.truncate(j - 1);
                    return;
                }
            }
        }
    }

    @Override
    protected boolean canMoveDirectly(Vec3d vec3d, Vec3d vec3d2, int i, int j, int k) {
        int l = MathHelper.floor(vec3d.x);
        int m = MathHelper.floor(vec3d.z);
        double d = vec3d2.x - vec3d.x;
        double e = vec3d2.z - vec3d.z;
        double f = d * d + e * e;
        if (f < 1.0E-8) {
            return false;
        }

        double g = 1.0 / Math.sqrt(f);
        d *= g;
        e *= g;
        i += 2;
        k += 2;
        if (!this.canWalkOn(l, (int)vec3d.y, m, i, j, k, vec3d, d, e)) {
            return false;
        }

        i -= 2;
        k -= 2;
        double h = 1.0 / Math.abs(d);
        double n = 1.0 / Math.abs(e);
        double o = l * 1 - vec3d.x;
        double p = m * 1 - vec3d.z;
        if (d >= 0.0) {
            o++;
        }

        if (e >= 0.0) {
            p++;
        }

        o /= d;
        p /= e;
        int q = d < 0.0 ? -1 : 1;
        int r = e < 0.0 ? -1 : 1;
        int s = MathHelper.floor(vec3d2.x);
        int t = MathHelper.floor(vec3d2.z);
        int u = s - l;
        int v = t - m;

        while (u * q > 0 || v * r > 0) {
            if (o < p) {
                o += h;
                l += q;
                u = s - l;
            } else {
                p += n;
                m += r;
                v = t - m;
            }

            if (!this.canWalkOn(l, (int)vec3d.y, m, i, j, k, vec3d, d, e)) {
                return false;
            }
        }

        return true;
    }

    private boolean canWalkOn(int i, int j, int k, int l, int m, int n, Vec3d vec3d, double d, double e) {
        int o = i - l / 2;
        int p = k - n / 2;
        if (!this.canWalkAbove(o, j, p, l, m, n, vec3d, d, e)) {
            return false;
        }

        for (int q = o; q < o + l; q++) {
            for (int r = p; r < p + n; r++) {
                double f = q + 0.5 - vec3d.x;
                double g = r + 0.5 - vec3d.z;
                if (!(f * d + g * e < 0.0)) {
                    PathBlockingType pathBlockingType = WalkNodeEvaluator.getBlockingType(this.world, this.mob, q, j - 1, r, l, m, n, true, true);
                    if (pathBlockingType == PathBlockingType.WATER) {
                        return false;
                    }

                    if (pathBlockingType == PathBlockingType.LAVA) {
                        return false;
                    }

                    if (pathBlockingType == PathBlockingType.OPEN) {
                        return false;
                    }

                    pathBlockingType = WalkNodeEvaluator.getBlockingType(this.world, this.mob, q, j, r, l, m, n, true, true);
                    float h = this.mob.getPathfindingPenalty(pathBlockingType);
                    if (h < 0.0F || h >= 8.0F) {
                        return false;
                    }

                    if (pathBlockingType == PathBlockingType.DAMAGE_FIRE || pathBlockingType == PathBlockingType.DANGER_FIRE) {
                        return false;
                    }

                    if (pathBlockingType == PathBlockingType.DAMAGE_OTHER || pathBlockingType == PathBlockingType.DANGER_OTHER) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private boolean canWalkAbove(int i, int j, int k, int l, int m, int n, Vec3d vec3d, double d, double e) {
        for (BlockPos blockPos : BlockPos.iterateRegion(new BlockPos(i, j, k), new BlockPos(i + l - 1, j + m - 1, k + n - 1))) {
            double f = blockPos.getX() + 0.5 - vec3d.x;
            double g = blockPos.getZ() + 0.5 - vec3d.z;
            if (!(f * d + g * e < 0.0)) {
                Block block = this.world.getBlockState(blockPos).getBlock();
                if (!block.canWalkThrough(this.world, blockPos)) {
                    return false;
                }
            }
        }

        return true;
    }

    public void setCanOpenDoors(boolean bl) {
        this.nodeEvaluator.setCanOpenDoors(bl);
    }

    public void setCanPassThroughDoors(boolean bl) {
        this.nodeEvaluator.setCanPassThroughDoors(bl);
    }

    public boolean canPassThroughDoors() {
        return this.nodeEvaluator.canPassThroughDoors();
    }

    public void setCanFloat(boolean bl) {
        this.nodeEvaluator.setCanFloat(bl);
    }

    public boolean canFloat() {
        return this.nodeEvaluator.canFloat();
    }

    public void setAvoidSunLight(boolean bl) {
        this.avoidSunLight = bl;
    }
}

