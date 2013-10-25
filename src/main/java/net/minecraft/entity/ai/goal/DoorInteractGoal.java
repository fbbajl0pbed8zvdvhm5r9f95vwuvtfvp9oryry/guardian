package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public abstract class DoorInteractGoal extends Goal {
    protected MobEntity mob;
    protected int field_3475;
    protected int field_3476;
    protected int field_3477;
    protected DoorBlock doorBlock;
    boolean shouldStop;
    float xOffset;
    float zOffset;

    public DoorInteractGoal(MobEntity var1) {
        this.mob = var1;
    }

    @Override
    public boolean canStart() {
        if (!this.mob.horizontalCollision) {
            return false;
        }

        EntityNavigation var1 = this.mob.getNavigation();
        Path var2 = var1.getCurrentPath();
        if (var2 != null && !var2.isFinished() && var1.method_2783()) {
            for (int var3 = 0; var3 < Math.min(var2.getCurrentNode() + 2, var2.getNodeCount()); var3++) {
                PathNode var4 = var2.getNode(var3);
                this.field_3475 = var4.posX;
                this.field_3476 = var4.posY + 1;
                this.field_3477 = var4.posZ;
                if (!(this.mob.squaredDistanceTo(this.field_3475, this.mob.y, this.field_3477) > 2.25)) {
                    this.doorBlock = this.method_2739(this.field_3475, this.field_3476, this.field_3477);
                    if (this.doorBlock != null) {
                        return true;
                    }
                }
            }

            this.field_3475 = MathHelper.floor(this.mob.x);
            this.field_3476 = MathHelper.floor(this.mob.y + 1.0);
            this.field_3477 = MathHelper.floor(this.mob.z);
            this.doorBlock = this.method_2739(this.field_3475, this.field_3476, this.field_3477);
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
        this.xOffset = (float)(this.field_3475 + 0.5F - this.mob.x);
        this.zOffset = (float)(this.field_3477 + 0.5F - this.mob.z);
    }

    @Override
    public void tick() {
        float var1 = (float)(this.field_3475 + 0.5F - this.mob.x);
        float var2 = (float)(this.field_3477 + 0.5F - this.mob.z);
        float var3 = this.xOffset * var1 + this.zOffset * var2;
        if (var3 < 0.0F) {
            this.shouldStop = true;
        }
    }

    private DoorBlock method_2739(int var1, int var2, int var3) {
        Block var4 = this.mob.world.getBlock(var1, var2, var3);
        return var4 != Blocks.WOODEN_DOOR ? null : (DoorBlock)var4;
    }
}

