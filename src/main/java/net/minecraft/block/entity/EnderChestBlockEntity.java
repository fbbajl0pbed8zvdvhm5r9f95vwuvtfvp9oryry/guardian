package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;
import net.minecraft.class_3743;
import net.minecraft.block.Blocks;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.Sounds;
import net.minecraft.util.Tickable;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = class_3743.class))
public class EnderChestBlockEntity extends BlockEntity implements class_3743, Tickable {
    public float animationProgress;
    public float lastAnimationProgress;
    public int viewerCount;
    private int ticks;

    public EnderChestBlockEntity() {
        super(BlockEntityType.ENDER_CHEST);
    }

    @Override
    public void tick() {
        if (++this.ticks % 20 * 4 == 0) {
            this.world.addBlockAction(this.pos, Blocks.ENDERCHEST, 1, this.viewerCount);
        }

        this.lastAnimationProgress = this.animationProgress;
        int i = this.pos.getX();
        int j = this.pos.getY();
        int k = this.pos.getZ();
        float f = 0.1F;
        if (this.viewerCount > 0 && this.animationProgress == 0.0F) {
            double d = i + 0.5;
            double e = k + 0.5;
            this.world.playSound(null, d, j + 0.5, e, Sounds.BLOCK_ENDER_CHEST_OPEN, SoundCategory.BLOCKS, 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
        }

        if (this.viewerCount == 0 && this.animationProgress > 0.0F || this.viewerCount > 0 && this.animationProgress < 1.0F) {
            float g = this.animationProgress;
            if (this.viewerCount > 0) {
                this.animationProgress += 0.1F;
            } else {
                this.animationProgress -= 0.1F;
            }

            if (this.animationProgress > 1.0F) {
                this.animationProgress = 1.0F;
            }

            float h = 0.5F;
            if (this.animationProgress < 0.5F && g >= 0.5F) {
                double l = i + 0.5;
                double m = k + 0.5;
                this.world
                    .playSound(null, l, j + 0.5, m, Sounds.BLOCK_ENDER_CHEST_CLOSE, SoundCategory.BLOCKS, 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
            }

            if (this.animationProgress < 0.0F) {
                this.animationProgress = 0.0F;
            }
        }
    }

    @Override
    public boolean onBlockAction(int code, int data) {
        if (code == 1) {
            this.viewerCount = data;
            return true;
        } else {
            return super.onBlockAction(code, data);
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

    public boolean canPlayerUse(PlayerEntity player) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(player.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float method_16830(float f) {
        return this.lastAnimationProgress + (this.animationProgress - this.lastAnimationProgress) * f;
    }
}

