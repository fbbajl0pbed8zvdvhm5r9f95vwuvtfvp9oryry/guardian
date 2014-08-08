package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.material.Material;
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

    public AbstractDoorInteractGoal(MobEntity var1) {
        this.mob = var1;
        if (!(var1.getNavigation() instanceof GroundPathNavigation)) {
            throw new IllegalArgumentException("Unsupported mob type for DoorInteractGoal");
        }
    }

    @Override
    public boolean canStart() {
        if (!this.mob.collidingHorizontally) {
            return false;
        }

        GroundPathNavigation var1 = (GroundPathNavigation)this.mob.getNavigation();
        Path var2 = var1.getPath();
        if (var2 != null && !var2.isDone() && var1.canPassThroughDoors()) {
            for (int var3 = 0; var3 < Math.min(var2.getCurrentIndex() + 2, var2.length()); var3++) {
                PathNode var4 = var2.getNode(var3);
                this.doorPos = new BlockPos(var4.x, var4.y + 1, var4.z);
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
        float var1 = (float)(this.doorPos.getX() + 0.5F - this.mob.x);
        float var2 = (float)(this.doorPos.getZ() + 0.5F - this.mob.z);
        float var3 = this.offsetX * var1 + this.offsetZ * var2;
        if (var3 < 0.0F) {
            this.shouldStop = true;
        }
    }

    private DoorBlock getDoorBlock(BlockPos var1) {
        Block var2 = this.mob.world.getBlockState(var1).getBlock();
        return var2 instanceof DoorBlock && var2.getMaterial() == Material.WOOD ? (DoorBlock)var2 : null;
    }
}

