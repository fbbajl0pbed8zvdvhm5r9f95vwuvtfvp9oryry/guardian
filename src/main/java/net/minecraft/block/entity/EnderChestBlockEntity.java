package net.minecraft.block.entity;

import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Tickable;

public class EnderChestBlockEntity extends BlockEntity implements Tickable {
    public float animationProgress;
    public float lastAnimationProgress;
    public int viewerCount;
    private int ticks;

    @Override
    public void tick() {
        if (++this.ticks % 20 * 4 == 0) {
            this.world.addBlockAction(this.pos, Blocks.ENDERCHEST, 1, this.viewerCount);
        }

        this.lastAnimationProgress = this.animationProgress;
        int var1 = this.pos.getX();
        int var2 = this.pos.getY();
        int var3 = this.pos.getZ();
        float var4 = 0.1F;
        if (this.viewerCount > 0 && this.animationProgress == 0.0F) {
            double var5 = var1 + 0.5;
            double var7 = var3 + 0.5;
            this.world.playSound(var5, var2 + 0.5, var7, "random.chestopen", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
        }

        if (this.viewerCount == 0 && this.animationProgress > 0.0F || this.viewerCount > 0 && this.animationProgress < 1.0F) {
            float var11 = this.animationProgress;
            if (this.viewerCount > 0) {
                this.animationProgress += var4;
            } else {
                this.animationProgress -= var4;
            }

            if (this.animationProgress > 1.0F) {
                this.animationProgress = 1.0F;
            }

            float var6 = 0.5F;
            if (this.animationProgress < var6 && var11 >= var6) {
                double var12 = var1 + 0.5;
                double var9 = var3 + 0.5;
                this.world.playSound(var12, var2 + 0.5, var9, "random.chestclosed", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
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
        this.world.addBlockAction(this.pos, Blocks.ENDERCHEST, 1, this.viewerCount);
    }

    public void onClose() {
        this.viewerCount--;
        this.world.addBlockAction(this.pos, Blocks.ENDERCHEST, 1, this.viewerCount);
    }

    public boolean canPlayerUse(PlayerEntity var1) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(var1.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }
}

