package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public abstract class AbstractDoorInteractGoal extends Goal {
    protected MobEntity mob;
    protected int doorX;
    protected int doorY;
    protected int doorZ;
    protected DoorBlock doorBlock;
    boolean shouldStop;
    float offsetX;
    float offsetZ;

    public AbstractDoorInteractGoal(MobEntity var1) {
        this.mob = var1;
    }

    @Override
    public boolean canStart() {
        if (!this.mob.collidingHorizontally) {
            return false;
        }

        PathNavigation var1 = this.mob.getNavigation();
        Path var2 = var1.getPath();
        if (var2 != null && !var2.isDone() && var1.canOpenDoors()) {
            for (int var3 = 0; var3 < Math.min(var2.getCurrentIndex() + 2, var2.length()); var3++) {
                PathNode var4 = var2.getNode(var3);
                this.doorX = var4.x;
                this.doorY = var4.y + 1;
                this.doorZ = var4.z;
                if (!(this.mob.squaredDistanceTo(this.doorX, this.mob.y, this.doorZ) > 2.25)) {
                    this.doorBlock = this.getDoorBlock(this.doorX, this.doorY, this.doorZ);
                    if (this.doorBlock != null) {
                        return true;
                    }
                }
            }

            this.doorX = MathHelper.floor(this.mob.x);
            this.doorY = MathHelper.floor(this.mob.y + 1.0);
            this.doorZ = MathHelper.floor(this.mob.z);
            this.doorBlock = this.getDoorBlock(this.doorX, this.doorY, this.doorZ);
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
        this.offsetX = (float)(this.doorX + 0.5F - this.mob.x);
        this.offsetZ = (float)(this.doorZ + 0.5F - this.mob.z);
    }

    @Override
    public void tick() {
        float var1 = (float)(this.doorX + 0.5F - this.mob.x);
        float var2 = (float)(this.doorZ + 0.5F - this.mob.z);
        float var3 = this.offsetX * var1 + this.offsetZ * var2;
        if (var3 < 0.0F) {
            this.shouldStop = true;
        }
    }

    private DoorBlock getDoorBlock(int var1, int var2, int var3) {
        Block var4 = this.mob.world.getBlock(var1, var2, var3);
        return var4 != Blocks.WOODEN_DOOR ? null : (DoorBlock)var4;
    }
}

