package net.minecraft.block.entity;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Directions;

public class MovingBlockEntity extends BlockEntity {
    private Block movedBlock;
    private int movedMetadata;
    private int facing;
    private boolean extending;
    private boolean source;
    private float progress;
    private float lastProgress;
    private List movedEntities = new ArrayList();

    public MovingBlockEntity() {
    }

    public MovingBlockEntity(Block var1, int var2, int var3, boolean var4, boolean var5) {
        this.movedBlock = var1;
        this.movedMetadata = var2;
        this.facing = var3;
        this.extending = var4;
        this.source = var5;
    }

    public Block getMovedBlock() {
        return this.movedBlock;
    }

    @Override
    public int getBlockMetadata() {
        return this.movedMetadata;
    }

    public boolean isExtending() {
        return this.extending;
    }

    public int getFacing() {
        return this.facing;
    }

    @Environment(EnvType.CLIENT)
    public boolean isSource() {
        return this.source;
    }

    public float getProgress(float var1) {
        if (var1 > 1.0F) {
            var1 = 1.0F;
        }

        return this.lastProgress + (this.progress - this.lastProgress) * var1;
    }

    private void moveEntities(float var1, float var2) {
        if (this.extending) {
            var1 = 1.0F - var1;
        } else {
            var1--;
        }

        Box var3 = Blocks.MOVING_BLOCK.getCollisionShape(this.world, this.x, this.y, this.z, this.movedBlock, var1, this.facing);
        if (var3 != null) {
            List var4 = this.world.getEntities(null, var3);
            if (!var4.isEmpty()) {
                this.movedEntities.addAll(var4);

                for (Entity var6 : this.movedEntities) {
                    var6.move(var2 * Directions.X_OFFSET[this.facing], var2 * Directions.Y_OFFSET[this.facing], var2 * Directions.Z_OFFSET[this.facing]);
                }

                this.movedEntities.clear();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public float getRenderOffsetX(float var1) {
        return this.extending
            ? (this.getProgress(var1) - 1.0F) * Directions.X_OFFSET[this.facing]
            : (1.0F - this.getProgress(var1)) * Directions.X_OFFSET[this.facing];
    }

    @Environment(EnvType.CLIENT)
    public float getRenderOffsetY(float var1) {
        return this.extending
            ? (this.getProgress(var1) - 1.0F) * Directions.Y_OFFSET[this.facing]
            : (1.0F - this.getProgress(var1)) * Directions.Y_OFFSET[this.facing];
    }

    @Environment(EnvType.CLIENT)
    public float getRenderOffsetZ(float var1) {
        return this.extending
            ? (this.getProgress(var1) - 1.0F) * Directions.Z_OFFSET[this.facing]
            : (1.0F - this.getProgress(var1)) * Directions.Z_OFFSET[this.facing];
    }

    public void finish() {
        if (this.lastProgress < 1.0F && this.world != null) {
            this.lastProgress = this.progress = 1.0F;
            this.world.removeBlockEntity(this.x, this.y, this.z);
            this.markRemoved();
            if (this.world.getBlock(this.x, this.y, this.z) == Blocks.MOVING_BLOCK) {
                this.world.setBlockWithMetadata(this.x, this.y, this.z, this.movedBlock, this.movedMetadata, 3);
                this.world.neighborChanged(this.x, this.y, this.z, this.movedBlock);
            }
        }
    }

    @Override
    public void tick() {
        this.lastProgress = this.progress;
        if (this.lastProgress >= 1.0F) {
            this.moveEntities(1.0F, 0.25F);
            this.world.removeBlockEntity(this.x, this.y, this.z);
            this.markRemoved();
            if (this.world.getBlock(this.x, this.y, this.z) == Blocks.MOVING_BLOCK) {
                this.world.setBlockWithMetadata(this.x, this.y, this.z, this.movedBlock, this.movedMetadata, 3);
                this.world.neighborChanged(this.x, this.y, this.z, this.movedBlock);
            }
        } else {
            this.progress += 0.5F;
            if (this.progress >= 1.0F) {
                this.progress = 1.0F;
            }

            if (this.extending) {
                this.moveEntities(this.progress, this.progress - this.lastProgress + 0.0625F);
            }
        }
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.movedBlock = Block.byId(var1.getInt("blockId"));
        this.movedMetadata = var1.getInt("blockData");
        this.facing = var1.getInt("facing");
        this.lastProgress = this.progress = var1.getFloat("progress");
        this.extending = var1.getBoolean("extending");
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putInt("blockId", Block.getId(this.movedBlock));
        var1.putInt("blockData", this.movedMetadata);
        var1.putInt("facing", this.facing);
        var1.putFloat("progress", this.lastProgress);
        var1.putBoolean("extending", this.extending);
    }
}

