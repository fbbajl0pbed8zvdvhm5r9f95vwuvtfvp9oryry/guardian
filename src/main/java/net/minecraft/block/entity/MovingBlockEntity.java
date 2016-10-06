package net.minecraft.block.entity;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Tickable;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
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
        BlockState blockState = this.getStateForShape();
        return blockState.getShape(worldView, blockPos).moved(f * this.facing.getOffsetX(), f * this.facing.getOffsetY(), f * this.facing.getOffsetZ());
    }

    private BlockState getStateForShape() {
        return !this.isExtending() && this.isSource()
            ? Blocks.PISTON_HEAD
                .defaultState()
                .set(PistonHeadBlock.TYPE, this.movedState.getBlock() == Blocks.STICKY_PISTON ? PistonHeadBlock.Type.STICKY : PistonHeadBlock.Type.DEFAULT)
                .set(PistonHeadBlock.FACING, this.movedState.get(PistonBaseBlock.FACING))
            : this.movedState;
    }

    private void moveEntities(float f) {
        Box box = this.getShape(this.world, this.pos, f).union(this.getShape(this.world, this.pos, this.progress)).move(this.pos);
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
                    double g = 0.0;
                    Box box2 = entity.getShape();
                    switch (direction.getAxis()) {
                        case X:
                            d = getEntityMovementX(box, direction, box2) + 0.05;
                            break;
                        case Y:
                            e = getEntityMovementY(box, direction, box2) + 0.05;
                            break;
                        case Z:
                            g = getEntityMovementZ(box, direction, box2) + 0.05;
                    }

                    entity.move(d * direction.getOffsetX(), e * direction.getOffsetY(), g * direction.getOffsetZ());
                    if (this.source && !this.extending) {
                        this.moveEntity(entity, direction);
                    }
                }
            }
        }
    }

    private void moveEntity(Entity entity, Direction direction) {
        Box box = entity.getShape();
        Box box2 = Block.FULL_BLOCK_SHAPE.move(this.getPos());
        if (box.intersects(box2)) {
            double d = 0.0;
            double e = 0.0;
            double f = 0.0;
            switch (direction.getAxis()) {
                case X:
                    d = getEntityMovementX(box, direction, box2) + 0.05;
                    break;
                case Y:
                    e = getEntityMovementY(box, direction, box2) + 0.05;
                    break;
                case Z:
                    f = getEntityMovementZ(box, direction, box2) + 0.05;
            }

            entity.setPosition(entity.x - d * direction.getOffsetX(), entity.y - e * direction.getOffsetY(), entity.z - f * direction.getOffsetZ());
        }
    }

    private static double getEntityMovementX(Box box, Direction direction, Box box2) {
        return direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? box.maxX - box2.minX : box2.maxX - box.minX;
    }

    private static double getEntityMovementY(Box box, Direction direction, Box box2) {
        return direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? box.maxY - box2.minY : box2.maxY - box.minY;
    }

    private static double getEntityMovementZ(Box box, Direction direction, Box box2) {
        return direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? box.maxZ - box2.minZ : box2.maxZ - box.minZ;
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
            this.world.removeBlockEntity(this.pos);
            this.markRemoved();
            if (this.world.getBlockState(this.pos).getBlock() == Blocks.MOVING_BLOCK) {
                this.world.setBlockState(this.pos, this.movedState, 3);
                this.world.neighborChanged(this.pos, this.movedState.getBlock(), this.pos);
            }
        } else {
            float f = this.progress + 0.5F;
            this.moveEntities(f);
            this.progress = f;
            if (this.progress >= 1.0F) {
                this.progress = 1.0F;
            }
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

    public void addCollisions(World world, BlockPos blockPos, Box box, List<Box> list, @Nullable Entity entity) {
        int i = list.size();
        boolean bl = this.isSource();
        BlockState blockState;
        if (bl) {
            blockState = Blocks.PISTON_HEAD.defaultState().set(PistonHeadBlock.FACING, this.facing);
        } else {
            blockState = this.movedState;
        }

        float f = this.getAmountExtended(this.progress);
        double d = this.facing.getOffsetX() * f;
        double e = this.facing.getOffsetY() * f;
        double g = this.facing.getOffsetZ() * f;
        blockState.addCollisions(world, blockPos, box.moved(-d, -e, -g), list, entity);
        if (i > 0) {
            for (int j = i; j < list.size(); j++) {
                list.set(j, list.get(j).moved(d, e, g));
            }
        }

        if (!this.isExtending() && bl) {
            this.movedState.set(PistonBaseBlock.EXTENDED, true).addCollisions(world, blockPos, box, list, entity);
        }
    }
}

