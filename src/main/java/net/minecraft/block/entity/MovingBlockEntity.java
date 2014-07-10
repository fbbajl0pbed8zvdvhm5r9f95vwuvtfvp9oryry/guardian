package net.minecraft.block.entity;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public class MovingBlockEntity extends BlockEntity implements Tickable {
    private BlockState movedState;
    private Direction facing;
    private boolean extending;
    private boolean source;
    private float progress;
    private float lastProgress;
    private List movedEntities = Lists.newArrayList();

    public MovingBlockEntity() {
    }

    public MovingBlockEntity(BlockState var1, Direction var2, boolean var3, boolean var4) {
        this.movedState = var1;
        this.facing = var2;
        this.extending = var3;
        this.source = var4;
    }

    public BlockState getMovedState() {
        return this.movedState;
    }

    @Override
    public int getBlockMetadata() {
        return 0;
    }

    public boolean isExtending() {
        return this.extending;
    }

    public Direction getFacing() {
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

        Box var3 = Blocks.MOVING_BLOCK.getCollisionShape(this.world, this.pos, this.movedState, var1, this.facing);
        if (var3 != null) {
            List var4 = this.world.getEntities(null, var3);
            if (!var4.isEmpty()) {
                this.movedEntities.addAll(var4);

                for (Entity var6 : this.movedEntities) {
                    if (this.movedState.getBlock() == Blocks.SLIME && this.extending) {
                        switch (this.facing.getAxis()) {
                            case X:
                                var6.velocityX = this.facing.getOffsetX();
                                break;
                            case Y:
                                var6.velocityY = this.facing.getOffsetY();
                                break;
                            case Z:
                                var6.velocityZ = this.facing.getOffsetZ();
                        }
                    } else {
                        var6.move(var2 * this.facing.getOffsetX(), var2 * this.facing.getOffsetY(), var2 * this.facing.getOffsetZ());
                    }
                }

                this.movedEntities.clear();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public float getRenderOffsetX(float var1) {
        return this.extending ? (this.getProgress(var1) - 1.0F) * this.facing.getOffsetX() : (1.0F - this.getProgress(var1)) * this.facing.getOffsetX();
    }

    @Environment(EnvType.CLIENT)
    public float getRenderOffsetY(float var1) {
        return this.extending ? (this.getProgress(var1) - 1.0F) * this.facing.getOffsetY() : (1.0F - this.getProgress(var1)) * this.facing.getOffsetY();
    }

    @Environment(EnvType.CLIENT)
    public float getRenderOffsetZ(float var1) {
        return this.extending ? (this.getProgress(var1) - 1.0F) * this.facing.getOffsetZ() : (1.0F - this.getProgress(var1)) * this.facing.getOffsetZ();
    }

    public void finish() {
        if (this.lastProgress < 1.0F && this.world != null) {
            this.lastProgress = this.progress = 1.0F;
            this.world.removeBlockEntity(this.pos);
            this.markRemoved();
            if (this.world.getBlockState(this.pos).getBlock() == Blocks.MOVING_BLOCK) {
                this.world.setBlockState(this.pos, this.movedState, 3);
                this.world.neighborChanged(this.pos, this.movedState.getBlock());
            }
        }
    }

    @Override
    public void tick() {
        this.lastProgress = this.progress;
        if (this.lastProgress >= 1.0F) {
            this.moveEntities(1.0F, 0.25F);
            this.world.removeBlockEntity(this.pos);
            this.markRemoved();
            if (this.world.getBlockState(this.pos).getBlock() == Blocks.MOVING_BLOCK) {
                this.world.setBlockState(this.pos, this.movedState, 3);
                this.world.neighborChanged(this.pos, this.movedState.getBlock());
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
        this.movedState = Block.byId(var1.getInt("blockId")).getStateFromMetadata(var1.getInt("blockData"));
        this.facing = Direction.byId(var1.getInt("facing"));
        this.lastProgress = this.progress = var1.getFloat("progress");
        this.extending = var1.getBoolean("extending");
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putInt("blockId", Block.getId(this.movedState.getBlock()));
        var1.putInt("blockData", this.movedState.getBlock().getMetadataFromState(this.movedState));
        var1.putInt("facing", this.facing.getId());
        var1.putFloat("progress", this.lastProgress);
        var1.putBoolean("extending", this.extending);
    }
}

