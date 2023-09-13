package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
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
        return this.mob.onGround() || this.mob.isInLiquid() || this.mob.isPassenger();
    }

    protected Vec3 getTempMobPos() {
        return new Vec3(this.mob.getX(), (double)this.getSurfaceY(), this.mob.getZ());
    }

    public Path createPath(BlockPos blockPos, int i) {
        LevelChunk levelChunk = this.level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(blockPos.getX()), SectionPos.blockToSectionCoord(blockPos.getZ()));
        if (levelChunk == null) {
            return null;
        } else {
            BlockPos blockPos3;
            if (levelChunk.getBlockState(blockPos).isAir()) {
                for(blockPos3 = blockPos.below(); blockPos3.getY() > this.level.getMinBuildHeight() && levelChunk.getBlockState(blockPos3).isAir(); blockPos3 = blockPos3.below()) {
                }

                if (blockPos3.getY() > this.level.getMinBuildHeight()) {
                    return super.createPath(blockPos3.above(), i);
                }

                while(blockPos3.getY() < this.level.getMaxBuildHeight() && levelChunk.getBlockState(blockPos3).isAir()) {
                    blockPos3 = blockPos3.above();
                }

                blockPos = blockPos3;
            }

            if (!levelChunk.getBlockState(blockPos).isSolid()) {
                return super.createPath(blockPos, i);
            } else {
                for(blockPos3 = blockPos.above(); blockPos3.getY() < this.level.getMaxBuildHeight() && levelChunk.getBlockState(blockPos3).isSolid(); blockPos3 = blockPos3.above()) {
                }

                return super.createPath(blockPos3, i);
            }
        }
    }

    public Path createPath(Entity entity, int i) {
        return this.createPath(entity.blockPosition(), i);
    }

    private int getSurfaceY() {
        if (this.mob.isInWater() && this.canFloat()) {
            int i = this.mob.getBlockY();
            BlockState blockState = this.level.getBlockState(BlockPos.containing(this.mob.getX(), (double)i, this.mob.getZ()));
            int j = 0;

            do {
                if (!blockState.is(Blocks.WATER)) {
                    return i;
                }

                ++i;
                blockState = this.level.getBlockState(BlockPos.containing(this.mob.getX(), (double)i, this.mob.getZ()));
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
            if (this.level.canSeeSky(BlockPos.containing(this.mob.getX(), this.mob.getY() + 0.5, this.mob.getZ()))) {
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

    protected boolean hasValidPathType(BlockPathTypes blockPathTypes) {
        if (blockPathTypes == BlockPathTypes.WATER) {
            return false;
        } else if (blockPathTypes == BlockPathTypes.LAVA) {
            return false;
        } else {
            return blockPathTypes != BlockPathTypes.OPEN;
        }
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

    public void setCanWalkOverFences(boolean bl) {
        this.nodeEvaluator.setCanWalkOverFences(bl);
    }
}

