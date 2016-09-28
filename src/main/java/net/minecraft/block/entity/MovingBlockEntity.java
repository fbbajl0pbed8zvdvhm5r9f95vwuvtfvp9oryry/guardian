package net.minecraft.block.entity;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Tickable;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public class MovingBlockEntity extends BlockEntity implements Tickable {
    private BlockState movedState;
    private Direction facing;
    private boolean extending;
    private boolean source;
    private float progress;
    private float lastProgress;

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

    @Environment(EnvType.CLIENT)
    public float getProgress(float f) {
        if (f > 1.0F) {
            f = 1.0F;
        }

        return this.lastProgress + (this.progress - this.lastProgress) * f;
    }

    @Environment(EnvType.CLIENT)
    public float getRenderOffsetX(float f) {
        return this.facing.getOffsetX() * this.getAmountExtended(this.getProgress(f));
    }

    @Environment(EnvType.CLIENT)
    public float getRenderOffsetY(float f) {
        return this.facing.getOffsetY() * this.getAmountExtended(this.getProgress(f));
    }

    @Environment(EnvType.CLIENT)
    public float getRenderOffsetZ(float f) {
        return this.facing.getOffsetZ() * this.getAmountExtended(this.getProgress(f));
    }

    private float getAmountExtended(float f) {
        return this.extending ? f - 1.0F : 1.0F - f;
    }

    public Box getShape(WorldView worldView, BlockPos blockPos) {
        return this.getShape(worldView, blockPos, this.progress).union(this.getShape(worldView, blockPos, this.lastProgress));
    }

    public Box getShape(WorldView worldView, BlockPos blockPos, float f) {
        f = this.getAmountExtended(f);
        return this.movedState.getShape(worldView, blockPos).moved(f * this.facing.getOffsetX(), f * this.facing.getOffsetY(), f * this.facing.getOffsetZ());
    }

    private void moveEntities() {
        Box box = this.getShape(this.world, this.pos).move(this.pos);
        List<Entity> list = this.world.getEntities(null, box);
        if (!list.isEmpty()) {
            Direction direction = this.extending ? this.facing : this.facing.getOpposite();

            for (int i = 0; i < list.size(); i++) {
                Entity entity = list.get(i);
                if (entity.getPistonMoveBehavior() != PistonMoveBehavior.IGNORE) {
                    if (this.movedState.getBlock() == Blocks.SLIME) {
                        switch (direction.getAxis()) {
                            case X:
                                entity.velocityX = direction.getOffsetX();
                                break;
                            case Y:
                                entity.velocityY = direction.getOffsetY();
                                break;
                            case Z:
                                entity.velocityZ = direction.getOffsetZ();
                        }
                    }

                    double d = 0.0;
                    double e = 0.0;
                    double f = 0.0;
                    Box box2 = entity.getShape();
                    switch (direction.getAxis()) {
                        case X:
                            if (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
                                d = box.maxX - box2.minX;
                            } else {
                                d = box2.maxX - box.minX;
                            }

                            d += 0.01;
                            break;
                        case Y:
                            if (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
                                e = box.maxY - box2.minY;
                            } else {
                                e = box2.maxY - box.minY;
                            }

                            e += 0.01;
                            break;
                        case Z:
                            if (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
                                f = box.maxZ - box2.minZ;
                            } else {
                                f = box2.maxZ - box.minZ;
                            }

                            f += 0.01;
                    }

                    entity.move(d * direction.getOffsetX(), e * direction.getOffsetY(), f * direction.getOffsetZ());
                }
            }
        }
    }

    public void finish() {
        if (this.lastProgress < 1.0F && this.world != null) {
            this.progress = 1.0F;
            this.lastProgress = this.progress;
            this.world.removeBlockEntity(this.pos);
            this.markRemoved();
            if (this.world.getBlockState(this.pos).getBlock() == Blocks.MOVING_BLOCK) {
                this.world.setBlockState(this.pos, this.movedState, 3);
                this.world.neighborChanged(this.pos, this.movedState.getBlock(), this.pos);
            }
        }
    }

    @Override
    public void tick() {
        this.lastProgress = this.progress;
        if (this.lastProgress >= 1.0F) {
            this.moveEntities();
            this.world.removeBlockEntity(this.pos);
            this.markRemoved();
            if (this.world.getBlockState(this.pos).getBlock() == Blocks.MOVING_BLOCK) {
                this.world.setBlockState(this.pos, this.movedState, 3);
                this.world.neighborChanged(this.pos, this.movedState.getBlock(), this.pos);
            }
        } else {
            this.progress += 0.5F;
            if (this.progress >= 1.0F) {
                this.progress = 1.0F;
            }

            this.moveEntities();
        }
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.movedState = Block.byId(nbtCompound.getInt("blockId")).getStateFromMetadata(nbtCompound.getInt("blockData"));
        this.facing = Direction.byId(nbtCompound.getInt("facing"));
        this.progress = nbtCompound.getFloat("progress");
        this.lastProgress = this.progress;
        this.extending = nbtCompound.getBoolean("extending");
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putInt("blockId", Block.getId(this.movedState.getBlock()));
        nbtCompound.putInt("blockData", this.movedState.getBlock().getMetadataFromState(this.movedState));
        nbtCompound.putInt("facing", this.facing.getId());
        nbtCompound.putFloat("progress", this.lastProgress);
        nbtCompound.putBoolean("extending", this.extending);
        return nbtCompound;
    }
}

