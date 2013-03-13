package net.minecraft.block.entity;

import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;

public class EnderChestBlockEntity extends BlockEntity {
    public float animationProgress;
    public float lastAnimationProgress;
    public int viewerCount;
    private int ticks;

    @Override
    public void method_545() {
        super.method_545();
        if (++this.ticks % 20 * 4 == 0) {
            this.world.method_3654(this.x, this.y, this.z, Block.ENDERCHEST.id, 1, this.viewerCount);
        }

        this.lastAnimationProgress = this.animationProgress;
        float var1 = 0.1F;
        if (this.viewerCount > 0 && this.animationProgress == 0.0F) {
            double var2 = this.x + 0.5;
            double var4 = this.z + 0.5;
            this.world.playSound(var2, this.y + 0.5, var4, "random.chestopen", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
        }

        if (this.viewerCount == 0 && this.animationProgress > 0.0F || this.viewerCount > 0 && this.animationProgress < 1.0F) {
            float var8 = this.animationProgress;
            if (this.viewerCount > 0) {
                this.animationProgress += var1;
            } else {
                this.animationProgress -= var1;
            }

            if (this.animationProgress > 1.0F) {
                this.animationProgress = 1.0F;
            }

            float var3 = 0.5F;
            if (this.animationProgress < var3 && var8 >= var3) {
                double var9 = this.x + 0.5;
                double var6 = this.z + 0.5;
                this.world.playSound(var9, this.y + 0.5, var6, "random.chestclosed", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
            }

            if (this.animationProgress < 0.0F) {
                this.animationProgress = 0.0F;
            }
        }
    }

    @Override
    public boolean onBlockAction(int var1, int var2) {
        if (var1 == 1) {
            this.viewerCount = var2;
            return true;
        } else {
            return super.onBlockAction(var1, var2);
        }
    }

    @Override
    public void markRemoved() {
        this.resetBlock();
        super.markRemoved();
    }

    public void onOpen() {
        this.viewerCount++;
        this.world.method_3654(this.x, this.y, this.z, Block.ENDERCHEST.id, 1, this.viewerCount);
    }

    public void onClose() {
        this.viewerCount--;
        this.world.method_3654(this.x, this.y, this.z, Block.ENDERCHEST.id, 1, this.viewerCount);
    }

    public boolean canPlayerUse(PlayerEntity var1) {
        return this.world.getBlockEntity(this.x, this.y, this.z) != this ? false : !(var1.squaredDistanceTo(this.x + 0.5, this.y + 0.5, this.z + 0.5) > 64.0);
    }
}

