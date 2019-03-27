package net.minecraft.entity.ai.goal;

import net.minecraft.block.DoorBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class AbstractDoorInteractGoal extends Goal {
    protected MobEntity mob;
    protected BlockPos doorPos = BlockPos.ORIGIN;
    protected boolean f_78828961;
    private boolean shouldStop;
    private float offsetX;
    private float offsetZ;

    public AbstractDoorInteractGoal(MobEntity mobEntity) {
        this.mob = mobEntity;
        if (!(mobEntity.getNavigation() instanceof GroundPathNavigation)) {
            throw new IllegalArgumentException("Unsupported mob type for DoorInteractGoal");
        }
    }

    protected boolean m_98408320() {
        if (!this.f_78828961) {
            return false;
        } else {
            BlockState blockState = this.mob.world.getBlockState(this.doorPos);
            if (!(blockState.getBlock() instanceof DoorBlock)) {
                this.f_78828961 = false;
                return false;
            } else {
                return blockState.get(DoorBlock.OPEN);
            }
        }
    }

    protected void m_25874961(boolean bl) {
        if (this.f_78828961) {
            BlockState blockState = this.mob.world.getBlockState(this.doorPos);
            if (blockState.getBlock() instanceof DoorBlock) {
                ((DoorBlock)blockState.getBlock()).updateOpenState(this.mob.world, this.doorPos, bl);
            }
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
                    this.f_78828961 = getDoorBlock(this.mob.world, this.doorPos);
                    if (this.f_78828961) {
                        return true;
                    }
                }
            }

            this.doorPos = new BlockPos(this.mob).up();
            this.f_78828961 = getDoorBlock(this.mob.world, this.doorPos);
            return this.f_78828961;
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

    public static boolean getDoorBlock(World world, BlockPos blockPos) {
        BlockState blockState = world.getBlockState(blockPos);
        return blockState.getBlock() instanceof DoorBlock && blockState.getMaterial() == Material.WOOD;
    }
}

