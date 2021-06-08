package net.minecraft.world.level.block.piston;

import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PistonMovingBlockEntity extends BlockEntity {
    private static final int TICKS_TO_EXTEND = 2;
    private static final double PUSH_OFFSET = 0.01;
    public static final double TICK_MOVEMENT = 0.51;
    private BlockState movedState;
    private Direction direction;
    /**
     * if this piston is extending or not
     */
    private boolean extending;
    private boolean isSourcePiston;
    private static final ThreadLocal<Direction> NOCLIP = ThreadLocal.withInitial(() -> null);
    private float progress;
    /**
     * the progress in (de)extending
     */
    private float progressO;
    private long lastTicked;
    private int deathTicks;

    public PistonMovingBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityType.PISTON, blockPos, blockState);
    }

    public PistonMovingBlockEntity(BlockPos blockPos, BlockState blockState, BlockState blockState2, Direction direction, boolean bl, boolean bl2) {
        this(blockPos, blockState);
        this.movedState = blockState2;
        this.direction = direction;
        this.extending = bl;
        this.isSourcePiston = bl2;
    }

    /**
     * Get an NBT compound to sync to the client with SPacketChunkData, used for initial loading of the chunk or when many blocks change at once. This compound comes back to you clientside in {@link handleUpdateTag}
     */
    @Override
    public CompoundTag getUpdateTag() {
        return this.save(new CompoundTag());
    }

    /**
     * Returns true if a piston is extending
     */
    public boolean isExtending() {
        return this.extending;
    }

    public Direction getDirection() {
        return this.direction;
    }

    public boolean isSourcePiston() {
        return this.isSourcePiston;
    }

    /**
     * Get interpolated progress value (between lastProgress and progress) given the fractional time between ticks as an argument
     */
    public float getProgress(float ticks) {
        if (ticks > 1.0F) {
            ticks = 1.0F;
        }

        return Mth.lerp(ticks, this.progressO, this.progress);
    }

    public float getXOff(float ticks) {
        return this.direction.getStepX() * this.getExtendedProgress(this.getProgress(ticks));
    }

    public float getYOff(float ticks) {
        return this.direction.getStepY() * this.getExtendedProgress(this.getProgress(ticks));
    }

    public float getZOff(float ticks) {
        return this.direction.getStepZ() * this.getExtendedProgress(this.getProgress(ticks));
    }

    private float getExtendedProgress(float progress) {
        return this.extending ? progress - 1.0F : 1.0F - progress;
    }

    private BlockState getCollisionRelatedBlockState() {
        return !this.isExtending() && this.isSourcePiston() && this.movedState.getBlock() instanceof PistonBaseBlock
            ? Blocks.PISTON_HEAD
                .defaultBlockState()
                .setValue(PistonHeadBlock.SHORT, this.progress > 0.25F)
                .setValue(PistonHeadBlock.TYPE, this.movedState.is(Blocks.STICKY_PISTON) ? PistonType.STICKY : PistonType.DEFAULT)
                .setValue(PistonHeadBlock.FACING, this.movedState.getValue(PistonBaseBlock.FACING))
            : this.movedState;
    }

    private static void moveCollidedEntities(Level level, BlockPos blockPos, float f, PistonMovingBlockEntity pistonMovingBlockEntity) {
        Direction direction = pistonMovingBlockEntity.getMovementDirection();
        double d = f - pistonMovingBlockEntity.progress;
        VoxelShape voxelShape = pistonMovingBlockEntity.getCollisionRelatedBlockState().getCollisionShape(level, blockPos);
        if (!voxelShape.isEmpty()) {
            AABB aABB = moveByPositionAndProgress(blockPos, voxelShape.bounds(), pistonMovingBlockEntity);
            List<Entity> list = level.getEntities(null, PistonMath.getMovementArea(aABB, direction, d).minmax(aABB));
            if (!list.isEmpty()) {
                List<AABB> list2 = voxelShape.toAabbs();
                boolean bl = pistonMovingBlockEntity.movedState.is(Blocks.SLIME_BLOCK);
                Iterator var12 = list.iterator();

                while (true) {
                    Entity entity;
                    while (true) {
                        if (!var12.hasNext()) {
                            return;
                        }

                        entity = (Entity)var12.next();
                        if (entity.getPistonPushReaction() != PushReaction.IGNORE) {
                            if (!bl) {
                                break;
                            }

                            if (!(entity instanceof ServerPlayer)) {
                                Vec3 vec3 = entity.getDeltaMovement();
                                double e = vec3.x;
                                double g = vec3.y;
                                double h = vec3.z;
                                switch (direction.getAxis()) {
                                    case X:
                                        e = direction.getStepX();
                                        break;
                                    case Y:
                                        g = direction.getStepY();
                                        break;
                                    case Z:
                                        h = direction.getStepZ();
                                }

                                entity.setDeltaMovement(e, g, h);
                                break;
                            }
                        }
                    }

                    double i = 0.0;

                    for (AABB aABB2 : list2) {
                        AABB aABB3 = PistonMath.getMovementArea(moveByPositionAndProgress(blockPos, aABB2, pistonMovingBlockEntity), direction, d);
                        AABB aABB4 = entity.getBoundingBox();
                        if (aABB3.intersects(aABB4)) {
                            i = Math.max(i, getMovement(aABB3, direction, aABB4));
                            if (i >= d) {
                                break;
                            }
                        }
                    }

                    if (!(i <= 0.0)) {
                        i = Math.min(i, d) + 0.01;
                        moveEntityByPiston(direction, entity, i, direction);
                        if (!pistonMovingBlockEntity.extending && pistonMovingBlockEntity.isSourcePiston) {
                            fixEntityWithinPistonBase(blockPos, entity, direction, d);
                        }
                    }
                }
            }
        }
    }

    private static void moveEntityByPiston(Direction direction, Entity entity, double progress, Direction direction2) {
        NOCLIP.set(direction);
        entity.move(MoverType.PISTON, new Vec3(progress * direction2.getStepX(), progress * direction2.getStepY(), progress * direction2.getStepZ()));
        NOCLIP.set(null);
    }

    private static void moveStuckEntities(Level level, BlockPos blockPos, float f, PistonMovingBlockEntity pistonMovingBlockEntity) {
        if (pistonMovingBlockEntity.isStickyForEntities()) {
            Direction direction = pistonMovingBlockEntity.getMovementDirection();
            if (direction.getAxis().isHorizontal()) {
                double d = pistonMovingBlockEntity.movedState.getCollisionShape(level, blockPos).max(Direction.Axis.Y);
                AABB aABB = moveByPositionAndProgress(blockPos, new AABB(0.0, d, 0.0, 1.0, 1.5000000999999998, 1.0), pistonMovingBlockEntity);
                double e = f - pistonMovingBlockEntity.progress;

                for (Entity entity : level.getEntities((Entity)null, aABB, entityx -> matchesStickyCritera(aABB, entityx))) {
                    moveEntityByPiston(direction, entity, e, direction);
                }
            }
        }
    }

    private static boolean matchesStickyCritera(AABB shape, Entity entity) {
        return entity.getPistonPushReaction() == PushReaction.NORMAL
            && entity.isOnGround()
            && entity.getX() >= shape.minX
            && entity.getX() <= shape.maxX
            && entity.getZ() >= shape.minZ
            && entity.getZ() <= shape.maxZ;
    }

    private boolean isStickyForEntities() {
        return this.movedState.is(Blocks.HONEY_BLOCK);
    }

    public Direction getMovementDirection() {
        return this.extending ? this.direction : this.direction.getOpposite();
    }

    private static double getMovement(AABB headShape, Direction direction, AABB facing) {
        switch (direction) {
            case EAST:
                return headShape.maxX - facing.minX;
            case WEST:
                return facing.maxX - headShape.minX;
            case UP:
            default:
                return headShape.maxY - facing.minY;
            case DOWN:
                return facing.maxY - headShape.minY;
            case SOUTH:
                return headShape.maxZ - facing.minZ;
            case NORTH:
                return facing.maxZ - headShape.minZ;
        }
    }

    private static AABB moveByPositionAndProgress(BlockPos blockPos, AABB aABB, PistonMovingBlockEntity pistonMovingBlockEntity) {
        double d = pistonMovingBlockEntity.getExtendedProgress(pistonMovingBlockEntity.progress);
        return aABB.move(
            blockPos.getX() + d * pistonMovingBlockEntity.direction.getStepX(),
            blockPos.getY() + d * pistonMovingBlockEntity.direction.getStepY(),
            blockPos.getZ() + d * pistonMovingBlockEntity.direction.getStepZ()
        );
    }

    private static void fixEntityWithinPistonBase(BlockPos blockPos, Entity entity, Direction direction, double d) {
        AABB aABB = entity.getBoundingBox();
        AABB aABB2 = Shapes.block().bounds().move(blockPos);
        if (aABB.intersects(aABB2)) {
            Direction direction2 = direction.getOpposite();
            double e = getMovement(aABB2, direction2, aABB) + 0.01;
            double f = getMovement(aABB2, direction2, aABB.intersect(aABB2)) + 0.01;
            if (Math.abs(e - f) < 0.01) {
                e = Math.min(e, d) + 0.01;
                moveEntityByPiston(direction, entity, e, direction2);
            }
        }
    }

    public BlockState getMovedState() {
        return this.movedState;
    }

    /**
     * removes a piston's tile entity (and if the piston is moving, stops it)
     */
    public void finalTick() {
        if (this.level != null && (this.progressO < 1.0F || this.level.isClientSide)) {
            this.progress = 1.0F;
            this.progressO = this.progress;
            this.level.removeBlockEntity(this.worldPosition);
            this.setRemoved();
            if (this.level.getBlockState(this.worldPosition).is(Blocks.MOVING_PISTON)) {
                BlockState blockState;
                if (this.isSourcePiston) {
                    blockState = Blocks.AIR.defaultBlockState();
                } else {
                    blockState = Block.updateFromNeighbourShapes(this.movedState, this.level, this.worldPosition);
                }

                this.level.setBlock(this.worldPosition, blockState, 3);
                this.level.neighborChanged(this.worldPosition, blockState.getBlock(), this.worldPosition);
            }
        }
    }

    public static void tick(Level level, BlockPos blockPos, BlockState blockState, PistonMovingBlockEntity pistonMovingBlockEntity) {
        pistonMovingBlockEntity.lastTicked = level.getGameTime();
        pistonMovingBlockEntity.progressO = pistonMovingBlockEntity.progress;
        if (pistonMovingBlockEntity.progressO >= 1.0F) {
            if (level.isClientSide && pistonMovingBlockEntity.deathTicks < 5) {
                pistonMovingBlockEntity.deathTicks++;
            } else {
                level.removeBlockEntity(blockPos);
                pistonMovingBlockEntity.setRemoved();
                if (pistonMovingBlockEntity.movedState != null && level.getBlockState(blockPos).is(Blocks.MOVING_PISTON)) {
                    BlockState blockState2 = Block.updateFromNeighbourShapes(pistonMovingBlockEntity.movedState, level, blockPos);
                    if (blockState2.isAir()) {
                        level.setBlock(blockPos, pistonMovingBlockEntity.movedState, 84);
                        Block.updateOrDestroy(pistonMovingBlockEntity.movedState, blockState2, level, blockPos, 3);
                    } else {
                        if (blockState2.hasProperty(BlockStateProperties.WATERLOGGED) && blockState2.getValue(BlockStateProperties.WATERLOGGED)) {
                            blockState2 = blockState2.setValue(BlockStateProperties.WATERLOGGED, false);
                        }

                        level.setBlock(blockPos, blockState2, 67);
                        level.neighborChanged(blockPos, blockState2.getBlock(), blockPos);
                    }
                }
            }
        } else {
            float f = pistonMovingBlockEntity.progress + 0.5F;
            moveCollidedEntities(level, blockPos, f, pistonMovingBlockEntity);
            moveStuckEntities(level, blockPos, f, pistonMovingBlockEntity);
            pistonMovingBlockEntity.progress = f;
            if (pistonMovingBlockEntity.progress >= 1.0F) {
                pistonMovingBlockEntity.progress = 1.0F;
            }
        }
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        this.movedState = NbtUtils.readBlockState(compoundTag.getCompound("blockState"));
        this.direction = Direction.from3DDataValue(compoundTag.getInt("facing"));
        this.progress = compoundTag.getFloat("progress");
        this.progressO = this.progress;
        this.extending = compoundTag.getBoolean("extending");
        this.isSourcePiston = compoundTag.getBoolean("source");
    }

    @Override
    public CompoundTag save(CompoundTag compound) {
        super.save(compound);
        compound.put("blockState", NbtUtils.writeBlockState(this.movedState));
        compound.putInt("facing", this.direction.get3DDataValue());
        compound.putFloat("progress", this.progressO);
        compound.putBoolean("extending", this.extending);
        compound.putBoolean("source", this.isSourcePiston);
        return compound;
    }

    public VoxelShape getCollisionShape(BlockGetter reader, BlockPos pos) {
        VoxelShape voxelShape;
        if (!this.extending && this.isSourcePiston) {
            voxelShape = this.movedState.setValue(PistonBaseBlock.EXTENDED, true).getCollisionShape(reader, pos);
        } else {
            voxelShape = Shapes.empty();
        }

        Direction direction = NOCLIP.get();
        if (this.progress < 1.0 && direction == this.getMovementDirection()) {
            return voxelShape;
        }

        BlockState blockState;
        if (this.isSourcePiston()) {
            blockState = Blocks.PISTON_HEAD
                .defaultBlockState()
                .setValue(PistonHeadBlock.FACING, this.direction)
                .setValue(PistonHeadBlock.SHORT, this.extending != 1.0F - this.progress < 0.25F);
        } else {
            blockState = this.movedState;
        }

        float f = this.getExtendedProgress(this.progress);
        double d = this.direction.getStepX() * f;
        double e = this.direction.getStepY() * f;
        double g = this.direction.getStepZ() * f;
        return Shapes.or(voxelShape, blockState.getCollisionShape(reader, pos).move(d, e, g));
    }

    public long getLastTicked() {
        return this.lastTicked;
    }
}

