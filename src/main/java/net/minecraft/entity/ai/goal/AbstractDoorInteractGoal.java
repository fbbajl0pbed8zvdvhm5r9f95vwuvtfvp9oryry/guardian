package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.BlockPos;

public abstract class AbstractDoorInteractGoal extends Goal {
    protected MobEntity mob;
    protected BlockPos doorPos = BlockPos.ORIGIN;
    protected DoorBlock doorBlock;
    boolean shouldStop;
    float offsetX;
    float offsetZ;

    public AbstractDoorInteractGoal(MobEntity mobEntity) {
        this.mob = mobEntity;
        if (!(mobEntity.getNavigation() instanceof GroundPathNavigation)) {
            throw new IllegalArgumentException("Unsupported mob type for DoorInteractGoal");
        }
    }

    @Override
    public boolean canStart() {
        if (!this.mob.collidingHorizontally) {
            return false;
        }

        GroundPathNavigation groundPathNavigation = (GroundPathNavigation)this.mob.getNavigation();
        Path path = groundPathNavigation.getPath();
        if (path != null && !path.isDone() && groundPathNavigation.canPassThroughDoors()) {
            for (int i = 0; i < Math.min(path.getCurrentIndex() + 2, path.length()); i++) {
                PathNode pathNode = path.getNode(i);
                this.doorPos = new BlockPos(pathNode.x, pathNode.y + 1, pathNode.z);
                if (!(this.mob.squaredDistanceTo(this.doorPos.getX(), this.mob.y, this.doorPos.getZ()) > 2.25)) {
                    this.doorBlock = this.getDoorBlock(this.doorPos);
                    if (this.doorBlock != null) {
                        return true;
                    }
                }
            }

            this.doorPos = new BlockPos(this.mob).up();
            this.doorBlock = this.getDoorBlock(this.doorPos);
            return this.doorBlock != null;
        } else {
            return false;
        }
    }

    @Override
    public boolean shouldContinue() {
        return !this.shouldStop;
    }

    @Override
    public void start() {
        this.shouldStop = false;
        this.offsetX = (float)(this.doorPos.getX() + 0.5F - this.mob.x);
        this.offsetZ = (float)(this.doorPos.getZ() + 0.5F - this.mob.z);
    }

    @Override
    public void tick() {
        float f = (float)(this.doorPos.getX() + 0.5F - this.mob.x);
        float g = (float)(this.doorPos.getZ() + 0.5F - this.mob.z);
        float h = this.offsetX * f + this.offsetZ * g;
        if (h < 0.0F) {
            this.shouldStop = true;
        }
    }

    private DoorBlock getDoorBlock(BlockPos blockPos) {
        BlockState blockState = this.mob.world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        return block instanceof DoorBlock && blockState.getMaterial() == Material.WOOD ? (DoorBlock)block : null;
    }
}

