package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.BlockPos;

public abstract class DoorInteractGoal extends Goal {
    protected MobEntity mob;
    protected BlockPos pos = BlockPos.ORIGIN;
    protected DoorBlock doorBlock;
    boolean shouldStop;
    float xOffset;
    float zOffset;

    public DoorInteractGoal(MobEntity var1) {
        this.mob = var1;
        if (!(var1.getNavigation() instanceof MobNavigation)) {
            throw new IllegalArgumentException("Unsupported mob type for DoorInteractGoal");
        }
    }

    @Override
    public boolean canStart() {
        if (!this.mob.horizontalCollision) {
            return false;
        }

        MobNavigation var1 = (MobNavigation)this.mob.getNavigation();
        Path var2 = var1.getCurrentPath();
        if (var2 != null && !var2.isFinished() && var1.canEnterOpenDoors()) {
            for (int var3 = 0; var3 < Math.min(var2.getCurrentNode() + 2, var2.getNodeCount()); var3++) {
                PathNode var4 = var2.getNode(var3);
                this.pos = new BlockPos(var4.posX, var4.posY + 1, var4.posZ);
                if (!(this.mob.squaredDistanceTo(this.pos.getX(), this.mob.y, this.pos.getZ()) > 2.25)) {
                    this.doorBlock = this.getDoorAt(this.pos);
                    if (this.doorBlock != null) {
                        return true;
                    }
                }
            }

            this.pos = new BlockPos(this.mob).up();
            this.doorBlock = this.getDoorAt(this.pos);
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
        this.xOffset = (float)(this.pos.getX() + 0.5F - this.mob.x);
        this.zOffset = (float)(this.pos.getZ() + 0.5F - this.mob.z);
    }

    @Override
    public void tick() {
        float var1 = (float)(this.pos.getX() + 0.5F - this.mob.x);
        float var2 = (float)(this.pos.getZ() + 0.5F - this.mob.z);
        float var3 = this.xOffset * var1 + this.zOffset * var2;
        if (var3 < 0.0F) {
            this.shouldStop = true;
        }
    }

    private DoorBlock getDoorAt(BlockPos var1) {
        Block var2 = this.mob.world.getBlockState(var1).getBlock();
        return var2 instanceof DoorBlock && var2.getMaterial() == Material.WOOD ? (DoorBlock)var2 : null;
    }
}

