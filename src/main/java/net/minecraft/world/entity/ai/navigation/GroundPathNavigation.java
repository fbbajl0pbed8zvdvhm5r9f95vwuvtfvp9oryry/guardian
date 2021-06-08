package net.minecraft.world.entity.ai.navigation;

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

    @Override
    protected PathFinder createPathFinder(int i) {
        this.nodeEvaluator = new WalkNodeEvaluator();
        this.nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(this.nodeEvaluator, i);
    }

    /**
     * If on ground or swimming and can swim
     */
    @Override
    protected boolean canUpdatePath() {
        return this.mob.isOnGround() || this.isInLiquid() || this.mob.isPassenger();
    }

    @Override
    protected Vec3 getTempMobPos() {
        return new Vec3(this.mob.getX(), this.getSurfaceY(), this.mob.getZ());
    }

    /**
     * Returns path to given BlockPos
     */
    @Override
    public Path createPath(BlockPos pos, int accuracy) {
        if (this.level.getBlockState(pos).isAir()) {
            BlockPos blockPos = pos.below();

            while (blockPos.getY() > this.level.getMinBuildHeight() && this.level.getBlockState(blockPos).isAir()) {
                blockPos = blockPos.below();
            }

            if (blockPos.getY() > this.level.getMinBuildHeight()) {
                return super.createPath(blockPos.above(), accuracy);
            }

            while (blockPos.getY() < this.level.getMaxBuildHeight() && this.level.getBlockState(blockPos).isAir()) {
                blockPos = blockPos.above();
            }

            pos = blockPos;
        }

        if (!this.level.getBlockState(pos).getMaterial().isSolid()) {
            return super.createPath(pos, accuracy);
        }

        BlockPos blockPos2 = pos.above();

        while (blockPos2.getY() < this.level.getMaxBuildHeight() && this.level.getBlockState(blockPos2).getMaterial().isSolid()) {
            blockPos2 = blockPos2.above();
        }

        return super.createPath(blockPos2, accuracy);
    }

    /**
     * Returns a path to the given entity or null
     */
    @Override
    public Path createPath(Entity entity, int i) {
        return this.createPath(entity.blockPosition(), i);
    }

    /**
     * Gets the safe pathing Y position for the entity depending on if it can path swim or not
     */
    private int getSurfaceY() {
        if (this.mob.isInWater() && this.canFloat()) {
            int i = this.mob.getBlockY();
            BlockState blockState = this.level.getBlockState(new BlockPos(this.mob.getX(), i, this.mob.getZ()));
            int j = 0;

            while (blockState.is(Blocks.WATER)) {
                blockState = this.level.getBlockState(new BlockPos(this.mob.getX(), ++i, this.mob.getZ()));
                if (++j > 16) {
                    return this.mob.getBlockY();
                }
            }

            return i;
        } else {
            return Mth.floor(this.mob.getY() + 0.5);
        }
    }

    /**
     * Trims path data from the end to the first sun covered block
     */
    @Override
    protected void trimPath() {
        super.trimPath();
        if (this.avoidSun) {
            if (this.level.canSeeSky(new BlockPos(this.mob.getX(), this.mob.getY() + 0.5, this.mob.getZ()))) {
                return;
            }

            for (int i = 0; i < this.path.getNodeCount(); i++) {
                Node node = this.path.getNode(i);
                if (this.level.canSeeSky(new BlockPos(node.x, node.y, node.z))) {
                    this.path.truncateNodes(i);
                    return;
                }
            }
        }
    }

    /**
     * Checks if the specified entity can safely walk to the specified location.
     */
    @Override
    protected boolean canMoveDirectly(Vec3 posVec31, Vec3 posVec32, int sizeX, int sizeY, int sizeZ) {
        int i = Mth.floor(posVec31.x);
        int j = Mth.floor(posVec31.z);
        double d = posVec32.x - posVec31.x;
        double e = posVec32.z - posVec31.z;
        double f = d * d + e * e;
        if (f < 1.0E-8) {
            return false;
        }

        double g = 1.0 / Math.sqrt(f);
        d *= g;
        e *= g;
        sizeX += 2;
        sizeZ += 2;
        if (!this.canWalkOn(i, Mth.floor(posVec31.y), j, sizeX, sizeY, sizeZ, posVec31, d, e)) {
            return false;
        }

        sizeX -= 2;
        sizeZ -= 2;
        double h = 1.0 / Math.abs(d);
        double k = 1.0 / Math.abs(e);
        double l = i - posVec31.x;
        double m = j - posVec31.z;
        if (d >= 0.0) {
            l++;
        }

        if (e >= 0.0) {
            m++;
        }

        l /= d;
        m /= e;
        int n = d < 0.0 ? -1 : 1;
        int o = e < 0.0 ? -1 : 1;
        int p = Mth.floor(posVec32.x);
        int q = Mth.floor(posVec32.z);
        int r = p - i;
        int s = q - j;

        while (r * n > 0 || s * o > 0) {
            if (l < m) {
                l += h;
                i += n;
                r = p - i;
            } else {
                m += k;
                j += o;
                s = q - j;
            }

            if (!this.canWalkOn(i, Mth.floor(posVec31.y), j, sizeX, sizeY, sizeZ, posVec31, d, e)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Returns true when an entity could stand at a position, including solid blocks under the entire entity.
     */
    private boolean canWalkOn(int x, int y, int z, int sizeX, int sizeY, int sizeZ, Vec3 vec31, double d, double e) {
        int i = x - sizeX / 2;
        int j = z - sizeZ / 2;
        if (!this.canWalkAbove(i, y, j, sizeX, sizeY, sizeZ, vec31, d, e)) {
            return false;
        }

        for (int k = i; k < i + sizeX; k++) {
            for (int l = j; l < j + sizeZ; l++) {
                double f = k + 0.5 - vec31.x;
                double g = l + 0.5 - vec31.z;
                if (!(f * d + g * e < 0.0)) {
                    BlockPathTypes blockPathTypes = this.nodeEvaluator.getBlockPathType(this.level, k, y - 1, l, this.mob, sizeX, sizeY, sizeZ, true, true);
                    if (!this.hasValidPathType(blockPathTypes)) {
                        return false;
                    }

                    blockPathTypes = this.nodeEvaluator.getBlockPathType(this.level, k, y, l, this.mob, sizeX, sizeY, sizeZ, true, true);
                    float h = this.mob.getPathfindingMalus(blockPathTypes);
                    if (h < 0.0F || h >= 8.0F) {
                        return false;
                    }

                    if (blockPathTypes == BlockPathTypes.DAMAGE_FIRE
                        || blockPathTypes == BlockPathTypes.DANGER_FIRE
                        || blockPathTypes == BlockPathTypes.DAMAGE_OTHER) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    protected boolean hasValidPathType(BlockPathTypes blockPathTypes) {
        if (blockPathTypes == BlockPathTypes.WATER) {
            return false;
        } else {
            return blockPathTypes == BlockPathTypes.LAVA ? false : blockPathTypes != BlockPathTypes.OPEN;
        }
    }

    /**
     * Returns true if an entity does not collide with any solid blocks at the position.
     */
    private boolean canWalkAbove(int x, int y, int z, int sizeX, int sizeY, int sizeZ, Vec3 vec3, double d, double e) {
        for (BlockPos blockPos : BlockPos.betweenClosed(new BlockPos(x, y, z), new BlockPos(x + sizeX - 1, y + sizeY - 1, z + sizeZ - 1))) {
            double f = blockPos.getX() + 0.5 - vec3.x;
            double g = blockPos.getZ() + 0.5 - vec3.z;
            if (!(f * d + g * e < 0.0) && !this.level.getBlockState(blockPos).isPathfindable(this.level, blockPos, PathComputationType.LAND)) {
                return false;
            }
        }

        return true;
    }

    public void setCanOpenDoors(boolean canBreakDoors) {
        this.nodeEvaluator.setCanOpenDoors(canBreakDoors);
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

    public void setAvoidSun(boolean avoidSun) {
        this.avoidSun = avoidSun;
    }
}

