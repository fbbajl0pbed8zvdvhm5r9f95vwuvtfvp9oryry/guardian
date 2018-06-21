package net.minecraft.block.entity;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ObserverBlock;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.PistonType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Tickable;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

public class MovingBlockEntity extends BlockEntity implements Tickable {
    private static final Map<Block, Function<BlockState, BlockState>> f_68247417 = Utils.make(
        Maps.newIdentityHashMap(), identityHashMap -> identityHashMap.put(Blocks.OBSERVER, blockState -> blockState.set(ObserverBlock.POWERED, false))
    );
    private BlockState movedState;
    private Direction facing;
    private boolean extending;
    private boolean source;
    private static final ThreadLocal<Direction> NOCLIP_DIR = new ThreadLocal<Direction>() {
        protected Direction initialValue() {
            return null;
        }
    };
    private float progress;
    private float lastProgress;

    public MovingBlockEntity() {
        super(BlockEntityType.PISTON);
    }

    public MovingBlockEntity(BlockState blockState, Direction direction, boolean bl, boolean bl2) {
        this();
        this.movedState = blockState;
        this.facing = direction;
        this.extending = bl;
        this.source = bl2;
    }

    @Override
    public NbtCompound toNbt() {
        return this.writeNbt(new NbtCompound());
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

    private BlockState getStateForShape() {
        return !this.isExtending() && this.isSource()
            ? Blocks.PISTON_HEAD
                .defaultState()
                .set(PistonHeadBlock.TYPE, this.movedState.getBlock() == Blocks.STICKY_PISTON ? PistonType.STICKY : PistonType.NORMAL)
                .set(PistonHeadBlock.FACING, this.movedState.get(PistonBaseBlock.FACING))
            : this.movedState;
    }

    private void moveEntities(float f) {
        Direction direction = this.getMoveDirection();
        double d = f - this.progress;
        VoxelShape voxelShape = this.getStateForShape().getCollisionShape(this.world, this.getPos());
        if (!voxelShape.isEmpty()) {
            List<Box> list = voxelShape.getBoundingBoxes();
            Box box = this.moveBox(this.getBounds(list));
            List<Entity> list2 = this.world.getEntities(null, this.getMovementArea(box, direction, d).union(box));
            if (!list2.isEmpty()) {
                boolean bl = this.movedState.getBlock() == Blocks.SLIME;

                for (int i = 0; i < list2.size(); i++) {
                    Entity entity = list2.get(i);
                    if (entity.getPistonMoveBehavior() != PistonMoveBehavior.IGNORE) {
                        if (bl) {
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

                        double e = 0.0;

                        for (int j = 0; j < list.size(); j++) {
                            Box box2 = this.getMovementArea(this.moveBox(list.get(j)), direction, d);
                            Box box3 = entity.getShape();
                            if (box2.intersects(box3)) {
                                e = Math.max(e, this.getEntityMovement(box2, direction, box3));
                                if (e >= d) {
                                    break;
                                }
                            }
                        }

                        if (!(e <= 0.0)) {
                            e = Math.min(e, d) + 0.01;
                            NOCLIP_DIR.set(direction);
                            entity.move(MoverType.PISTON, e * direction.getOffsetX(), e * direction.getOffsetY(), e * direction.getOffsetZ());
                            NOCLIP_DIR.set(null);
                            if (!this.extending && this.source) {
                                this.moveEntity(entity, direction, d);
                            }
                        }
                    }
                }
            }
        }
    }

    public Direction getMoveDirection() {
        return this.extending ? this.facing : this.facing.getOpposite();
    }

    private Box getBounds(List<Box> list) {
        double d = 0.0;
        double e = 0.0;
        double f = 0.0;
        double g = 1.0;
        double h = 1.0;
        double i = 1.0;

        for (Box box : list) {
            d = Math.min(box.minX, d);
            e = Math.min(box.minY, e);
            f = Math.min(box.minZ, f);
            g = Math.max(box.maxX, g);
            h = Math.max(box.maxY, h);
            i = Math.max(box.maxZ, i);
        }

        return new Box(d, e, f, g, h, i);
    }

    private double getEntityMovement(Box box, Direction direction, Box box2) {
        switch (direction.getAxis()) {
            case X:
                return getEntityMovementX(box, direction, box2);
            case Y:
            default:
                return getEntityMovementY(box, direction, box2);
            case Z:
                return getEntityMovementZ(box, direction, box2);
        }
    }

    private Box moveBox(Box box) {
        double d = this.getAmountExtended(this.progress);
        return box.moved(
            this.pos.getX() + d * this.facing.getOffsetX(), this.pos.getY() + d * this.facing.getOffsetY(), this.pos.getZ() + d * this.facing.getOffsetZ()
        );
    }

    private Box getMovementArea(Box box, Direction direction, double d) {
        double e = d * direction.getAxisDirection().getOffset();
        double f = Math.min(e, 0.0);
        double g = Math.max(e, 0.0);
        switch (direction) {
            case WEST:
                return new Box(box.minX + f, box.minY, box.minZ, box.minX + g, box.maxY, box.maxZ);
            case EAST:
                return new Box(box.maxX + f, box.minY, box.minZ, box.maxX + g, box.maxY, box.maxZ);
            case DOWN:
                return new Box(box.minX, box.minY + f, box.minZ, box.maxX, box.minY + g, box.maxZ);
            case UP:
            default:
                return new Box(box.minX, box.maxY + f, box.minZ, box.maxX, box.maxY + g, box.maxZ);
            case NORTH:
                return new Box(box.minX, box.minY, box.minZ + f, box.maxX, box.maxY, box.minZ + g);
            case SOUTH:
                return new Box(box.minX, box.minY, box.maxZ + f, box.maxX, box.maxY, box.maxZ + g);
        }
    }

    private void moveEntity(Entity entity, Direction direction, double d) {
        Box box = entity.getShape();
        Box box2 = VoxelShapes.block().bounds().move(this.pos);
        if (box.intersects(box2)) {
            Direction direction2 = direction.getOpposite();
            double e = this.getEntityMovement(box2, direction2, box) + 0.01;
            double f = this.getEntityMovement(box2, direction2, box.intersection(box2)) + 0.01;
            if (Math.abs(e - f) < 0.01) {
                e = Math.min(e, d) + 0.01;
                NOCLIP_DIR.set(direction);
                entity.move(MoverType.PISTON, e * direction2.getOffsetX(), e * direction2.getOffsetY(), e * direction2.getOffsetZ());
                NOCLIP_DIR.set(null);
            }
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

    public BlockState getMovedState() {
        return this.movedState;
    }

    public void finish() {
        if (this.lastProgress < 1.0F && this.world != null) {
            this.progress = 1.0F;
            this.lastProgress = this.progress;
            this.world.removeBlockEntity(this.pos);
            this.markRemoved();
            if (this.world.getBlockState(this.pos).getBlock() == Blocks.MOVING_BLOCK) {
                if (this.source) {
                    this.movedState = Blocks.AIR.defaultState();
                }

                BlockState blockState = m_92343269(this.movedState);
                this.world.setBlockState(this.pos, blockState, 3);
                this.world.neighborChanged(this.pos, blockState.getBlock(), this.pos);
            }
        }
    }

    public static BlockState m_92343269(BlockState blockState) {
        return f_68247417.getOrDefault(blockState.getBlock(), blockStatex -> blockStatex).apply(blockState);
    }

    @Override
    public void tick() {
        this.lastProgress = this.progress;
        if (this.lastProgress >= 1.0F) {
            this.world.removeBlockEntity(this.pos);
            this.markRemoved();
            if (this.movedState != null && this.world.getBlockState(this.pos).getBlock() == Blocks.MOVING_BLOCK) {
                BlockState blockState = Block.updateFromNeighborShapes(this.movedState, this.world, this.pos);
                if (blockState.isAir()) {
                    this.world.setBlockState(this.pos, this.movedState, 20);
                    Block.updateOrBreak(this.movedState, blockState, this.world, this.pos, 3);
                } else {
                    if (blockState.has(Properties.WATERLOGGED) && blockState.get(Properties.WATERLOGGED)) {
                        blockState = blockState.set(Properties.WATERLOGGED, false);
                    }

                    blockState = m_92343269(blockState);
                    this.world.setBlockState(this.pos, blockState, 3);
                    this.world.neighborChanged(this.pos, blockState.getBlock(), this.pos);
                }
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

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.movedState = NbtUtils.readBlockState(nbtCompound.getCompound("blockState"));
        this.facing = Direction.byId(nbtCompound.getInt("facing"));
        this.progress = nbtCompound.getFloat("progress");
        this.lastProgress = this.progress;
        this.extending = nbtCompound.getBoolean("extending");
        this.source = nbtCompound.getBoolean("source");
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.put("blockState", NbtUtils.writeBlockState(this.movedState));
        nbtCompound.putInt("facing", this.facing.getId());
        nbtCompound.putFloat("progress", this.lastProgress);
        nbtCompound.putBoolean("extending", this.extending);
        nbtCompound.putBoolean("source", this.source);
        return nbtCompound;
    }

    public VoxelShape getCollisionShape(BlockView blockView, BlockPos blockPos) {
        VoxelShape voxelShape;
        if (!this.extending && this.source) {
            voxelShape = this.movedState.set(PistonBaseBlock.EXTENDED, true).getCollisionShape(blockView, blockPos);
        } else {
            voxelShape = VoxelShapes.empty();
        }

        Direction direction = NOCLIP_DIR.get();
        if (this.progress < 1.0 && direction == this.getMoveDirection()) {
            return voxelShape;
        }

        BlockState blockState;
        if (this.isSource()) {
            blockState = Blocks.PISTON_HEAD
                .defaultState()
                .set(PistonHeadBlock.FACING, this.facing)
                .set(PistonHeadBlock.SHORT, this.extending != 1.0F - this.progress < 4.0F);
        } else {
            blockState = this.movedState;
        }

        float f = this.getAmountExtended(this.progress);
        double d = this.facing.getOffsetX() * f;
        double e = this.facing.getOffsetY() * f;
        double g = this.facing.getOffsetZ() * f;
        return VoxelShapes.or(voxelShape, blockState.getCollisionShape(blockView, blockPos).move(d, e, g));
    }
}

