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
    private List<Entity> movedEntities = Lists.newArrayList();

    public MovingBlockEntity() {
    }

    public MovingBlockEntity(BlockState blockState, Direction direction, boolean bl, boolean bl2) {
        this.movedState = blockState;
        this.facing = direction;
        this.extending = bl;
        this.source = bl2;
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

    public float getProgress(float f) {
        if (f > 1.0F) {
            f = 1.0F;
        }

        return this.lastProgress + (this.progress - this.lastProgress) * f;
    }

    private void moveEntities(float f, float g) {
        if (this.extending) {
            f = 1.0F - f;
        } else {
            f--;
        }

        Box box = Blocks.MOVING_BLOCK.getCollisionShape(this.world, this.pos, this.movedState, f, this.facing);
        if (box != null) {
            List<Entity> list = this.world.getEntities(null, box);
            if (!list.isEmpty()) {
                this.movedEntities.addAll(list);

                for (Entity entity : this.movedEntities) {
                    if (this.movedState.getBlock() == Blocks.SLIME && this.extending) {
                        switch (this.facing.getAxis()) {
                            case X:
                                entity.velocityX = this.facing.getOffsetX();
                                break;
                            case Y:
                                entity.velocityY = this.facing.getOffsetY();
                                break;
                            case Z:
                                entity.velocityZ = this.facing.getOffsetZ();
                        }
                    } else {
                        entity.move(g * this.facing.getOffsetX(), g * this.facing.getOffsetY(), g * this.facing.getOffsetZ());
                    }
                }

                this.movedEntities.clear();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public float getRenderOffsetX(float f) {
        return this.extending ? (this.getProgress(f) - 1.0F) * this.facing.getOffsetX() : (1.0F - this.getProgress(f)) * this.facing.getOffsetX();
    }

    @Environment(EnvType.CLIENT)
    public float getRenderOffsetY(float f) {
        return this.extending ? (this.getProgress(f) - 1.0F) * this.facing.getOffsetY() : (1.0F - this.getProgress(f)) * this.facing.getOffsetY();
    }

    @Environment(EnvType.CLIENT)
    public float getRenderOffsetZ(float f) {
        return this.extending ? (this.getProgress(f) - 1.0F) * this.facing.getOffsetZ() : (1.0F - this.getProgress(f)) * this.facing.getOffsetZ();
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
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.movedState = Block.byId(nbtCompound.getInt("blockId")).getStateFromMetadata(nbtCompound.getInt("blockData"));
        this.facing = Direction.byId(nbtCompound.getInt("facing"));
        this.lastProgress = this.progress = nbtCompound.getFloat("progress");
        this.extending = nbtCompound.getBoolean("extending");
    }

    @Override
    public void writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putInt("blockId", Block.getId(this.movedState.getBlock()));
        nbtCompound.putInt("blockData", this.movedState.getBlock().getMetadataFromState(this.movedState));
        nbtCompound.putInt("facing", this.facing.getId());
        nbtCompound.putFloat("progress", this.lastProgress);
        nbtCompound.putBoolean("extending", this.extending);
    }
}

