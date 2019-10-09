package net.minecraft.world.level.block.piston;

import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.TickableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PistonMovingBlockEntity extends BlockEntity implements TickableBlockEntity {
    private BlockState movedState;
    private Direction direction;
    private boolean extending;
    private boolean isSourcePiston;
    private static final ThreadLocal<Direction> NOCLIP = ThreadLocal.withInitial(() -> {
        return null;
    });
    private float progress;
    private float progressO;
    private long lastTicked;

    public PistonMovingBlockEntity() {
        super(BlockEntityType.PISTON);
    }

    public PistonMovingBlockEntity(BlockState blockState, Direction direction, boolean bl, boolean bl2) {
        this();
        this.movedState = blockState;
        this.direction = direction;
        this.extending = bl;
        this.isSourcePiston = bl2;
    }

    public CompoundTag getUpdateTag() {
        return this.save(new CompoundTag());
    }

    public boolean isExtending() {
        return this.extending;
    }

    public Direction getDirection() {
        return this.direction;
    }

    public boolean isSourcePiston() {
        return this.isSourcePiston;
    }

    public float getProgress(float f) {
        if (f > 1.0F) {
            f = 1.0F;
        }

        return Mth.lerp(f, this.progressO, this.progress);
    }

    @Environment(EnvType.CLIENT)
    public float getXOff(float f) {
        return (float)this.direction.getStepX() * this.getExtendedProgress(this.getProgress(f));
    }

    @Environment(EnvType.CLIENT)
    public float getYOff(float f) {
        return (float)this.direction.getStepY() * this.getExtendedProgress(this.getProgress(f));
    }

    @Environment(EnvType.CLIENT)
    public float getZOff(float f) {
        return (float)this.direction.getStepZ() * this.getExtendedProgress(this.getProgress(f));
    }

    private float getExtendedProgress(float f) {
        return this.extending ? f - 1.0F : 1.0F - f;
    }

    private BlockState getCollisionRelatedBlockState() {
        return !this.isExtending() && this.isSourcePiston() && this.movedState.getBlock() instanceof PistonBaseBlock ? (BlockState)((BlockState)Blocks.PISTON_HEAD.defaultBlockState().setValue(PistonHeadBlock.TYPE, this.movedState.getBlock() == Blocks.STICKY_PISTON ? PistonType.STICKY : PistonType.DEFAULT)).setValue(PistonHeadBlock.FACING, this.movedState.getValue(PistonBaseBlock.FACING)) : this.movedState;
    }

    private void moveCollidedEntities(float f) {
        Direction direction = this.getMovementDirection();
        double d = (double)(f - this.progress);
        VoxelShape voxelShape = this.getCollisionRelatedBlockState().getCollisionShape(this.level, this.getBlockPos());
        if (!voxelShape.isEmpty()) {
            List<AABB> list = voxelShape.toAabbs();
            AABB aABB = this.moveByPositionAndProgress(this.getMinMaxPiecesAABB(list));
            AABB aABB2 = PistonMath.getEntityMovementAreaInFront(aABB, direction, d).minmax(aABB);
            List<Entity> list2 = this.level.getEntities((Entity)null, aABB2);
            if (!list2.isEmpty()) {
                boolean bl = this.entitiesOnSurfaceMoveWithBlock();
                boolean bl2 = this.movedState.getBlock() == Blocks.SLIME_BLOCK;
                Iterator var12 = list2.iterator();

                while(true) {
                    Entity entity;
                    do {
                        if (!var12.hasNext()) {
                            return;
                        }

                        entity = (Entity)var12.next();
                    } while(entity.getPistonPushReaction() == PushReaction.IGNORE);

                    if (bl2) {
                        Vec3 vec3 = entity.getDeltaMovement();
                        double e = vec3.x;
                        double g = vec3.y;
                        double h = vec3.z;
                        switch (direction.getAxis()) {
                            case X:
                                e = (double)direction.getStepX();
                                break;
                            case Y:
                                g = (double)direction.getStepY();
                                break;
                            case Z:
                                h = (double)direction.getStepZ();
                        }

                        entity.setDeltaMovement(e, g, h);
                    }

                    double i = 0.0;
                    Iterator var16 = list.iterator();

                    while(var16.hasNext()) {
                        AABB aABB3 = (AABB)var16.next();
                        AABB aABB4 = entity.getBoundingBox();
                        List<AABB> list3 = PistonMath.getEntityMovementAreas(bl, this.moveByPositionAndProgress(aABB3), direction, d);
                        AABB aABB5 = this.findIntersectingAABB(aABB4, list3);
                        if (aABB5 != null) {
                            i = Math.max(i, this.getMovement(aABB5, direction, aABB4));
                            if (i >= d) {
                                break;
                            }
                        }
                    }

                    if (!(i <= 0.0)) {
                        i = Math.min(i, d) + 0.01;
                        NOCLIP.set(direction);
                        entity.move(MoverType.PISTON, new Vec3(i * (double)direction.getStepX(), i * (double)direction.getStepY(), i * (double)direction.getStepZ()));
                        NOCLIP.set((Object)null);
                        if (!this.extending && this.isSourcePiston) {
                            this.fixEntityWithinPistonBase(entity, direction, d);
                        }
                    }
                }
            }
        }
    }

    @Nullable
    private AABB findIntersectingAABB(AABB aABB, List<AABB> list) {
        Iterator var3 = list.iterator();

        AABB aABB2;
        do {
            if (!var3.hasNext()) {
                return null;
            }

            aABB2 = (AABB)var3.next();
        } while(!aABB.intersects(aABB2));

        return aABB2;
    }

    private boolean entitiesOnSurfaceMoveWithBlock() {
        if (isStickyForEntitities(this.movedState.getBlock())) {
            return true;
        } else {
            BlockEntity blockEntity = this.level.getBlockEntity(this.getBlockPos().below());
            if (blockEntity instanceof PistonMovingBlockEntity) {
                BlockState blockState = ((PistonMovingBlockEntity)blockEntity).getMovedState();
                double d = this.movedState.getCollisionShape(this.level, this.getBlockPos()).max(Direction.Axis.Y);
                if (d <= 0.5 && isStickyForEntitities(blockState.getBlock())) {
                    return true;
                }
            }

            return false;
        }
    }

    private static boolean isStickyForEntitities(Block block) {
        return block == Blocks.HONEY_BLOCK;
    }

    public Direction getMovementDirection() {
        return this.extending ? this.direction : this.direction.getOpposite();
    }

    private AABB getMinMaxPiecesAABB(List<AABB> list) {
        double d = 0.0;
        double e = 0.0;
        double f = 0.0;
        double g = 1.0;
        double h = 1.0;
        double i = 1.0;

        AABB aABB;
        for(Iterator var14 = list.iterator(); var14.hasNext(); i = Math.max(aABB.maxZ, i)) {
            aABB = (AABB)var14.next();
            d = Math.min(aABB.minX, d);
            e = Math.min(aABB.minY, e);
            f = Math.min(aABB.minZ, f);
            g = Math.max(aABB.maxX, g);
            h = Math.max(aABB.maxY, h);
        }

        return new AABB(d, e, f, g, h, i);
    }

    private double getMovement(AABB aABB, Direction direction, AABB aABB2) {
        switch (direction.getAxis()) {
            case X:
                return getDeltaX(aABB, direction, aABB2);
            case Y:
            default:
                return getDeltaY(aABB, direction, aABB2);
            case Z:
                return getDeltaZ(aABB, direction, aABB2);
        }
    }

    private AABB moveByPositionAndProgress(AABB aABB) {
        double d = (double)this.getExtendedProgress(this.progress);
        return aABB.move((double)this.worldPosition.getX() + d * (double)this.direction.getStepX(), (double)this.worldPosition.getY() + d * (double)this.direction.getStepY(), (double)this.worldPosition.getZ() + d * (double)this.direction.getStepZ());
    }

    private void fixEntityWithinPistonBase(Entity entity, Direction direction, double d) {
        AABB aABB = entity.getBoundingBox();
        AABB aABB2 = Shapes.block().bounds().move(this.worldPosition);
        if (aABB.intersects(aABB2)) {
            Direction direction2 = direction.getOpposite();
            double e = this.getMovement(aABB2, direction2, aABB) + 0.01;
            double f = this.getMovement(aABB2, direction2, aABB.intersect(aABB2)) + 0.01;
            if (Math.abs(e - f) < 0.01) {
                e = Math.min(e, d) + 0.01;
                NOCLIP.set(direction);
                entity.move(MoverType.PISTON, new Vec3(e * (double)direction2.getStepX(), e * (double)direction2.getStepY(), e * (double)direction2.getStepZ()));
                NOCLIP.set((Object)null);
            }
        }

    }

    private static double getDeltaX(AABB aABB, Direction direction, AABB aABB2) {
        return direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? aABB.maxX - aABB2.minX : aABB2.maxX - aABB.minX;
    }

    private static double getDeltaY(AABB aABB, Direction direction, AABB aABB2) {
        return direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? aABB.maxY - aABB2.minY : aABB2.maxY - aABB.minY;
    }

    private static double getDeltaZ(AABB aABB, Direction direction, AABB aABB2) {
        return direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? aABB.maxZ - aABB2.minZ : aABB2.maxZ - aABB.minZ;
    }

    public BlockState getMovedState() {
        return this.movedState;
    }

    public void finalTick() {
        if (this.progressO < 1.0F && this.level != null) {
            this.progress = 1.0F;
            this.progressO = this.progress;
            this.level.removeBlockEntity(this.worldPosition);
            this.setRemoved();
            if (this.level.getBlockState(this.worldPosition).getBlock() == Blocks.MOVING_PISTON) {
                BlockState blockState2;
                if (this.isSourcePiston) {
                    blockState2 = Blocks.AIR.defaultBlockState();
                } else {
                    blockState2 = Block.updateFromNeighbourShapes(this.movedState, this.level, this.worldPosition);
                }

                this.level.setBlock(this.worldPosition, blockState2, 3);
                this.level.neighborChanged(this.worldPosition, blockState2.getBlock(), this.worldPosition);
            }
        }

    }

    public void tick() {
        this.lastTicked = this.level.getGameTime();
        this.progressO = this.progress;
        if (this.progressO >= 1.0F) {
            this.level.removeBlockEntity(this.worldPosition);
            this.setRemoved();
            if (this.movedState != null && this.level.getBlockState(this.worldPosition).getBlock() == Blocks.MOVING_PISTON) {
                BlockState blockState = Block.updateFromNeighbourShapes(this.movedState, this.level, this.worldPosition);
                if (blockState.isAir()) {
                    this.level.setBlock(this.worldPosition, this.movedState, 84);
                    Block.updateOrDestroy(this.movedState, blockState, this.level, this.worldPosition, 3);
                } else {
                    if (blockState.hasProperty(BlockStateProperties.WATERLOGGED) && (Boolean)blockState.getValue(BlockStateProperties.WATERLOGGED)) {
                        blockState = (BlockState)blockState.setValue(BlockStateProperties.WATERLOGGED, false);
                    }

                    this.level.setBlock(this.worldPosition, blockState, 67);
                    this.level.neighborChanged(this.worldPosition, blockState.getBlock(), this.worldPosition);
                }
            }

        } else {
            float f = this.progress + 0.5F;
            this.moveCollidedEntities(f);
            this.progress = f;
            if (this.progress >= 1.0F) {
                this.progress = 1.0F;
            }

        }
    }

    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        this.movedState = NbtUtils.readBlockState(compoundTag.getCompound("blockState"));
        this.direction = Direction.from3DDataValue(compoundTag.getInt("facing"));
        this.progress = compoundTag.getFloat("progress");
        this.progressO = this.progress;
        this.extending = compoundTag.getBoolean("extending");
        this.isSourcePiston = compoundTag.getBoolean("source");
    }

    public CompoundTag save(CompoundTag compoundTag) {
        super.save(compoundTag);
        compoundTag.put("blockState", NbtUtils.writeBlockState(this.movedState));
        compoundTag.putInt("facing", this.direction.get3DDataValue());
        compoundTag.putFloat("progress", this.progressO);
        compoundTag.putBoolean("extending", this.extending);
        compoundTag.putBoolean("source", this.isSourcePiston);
        return compoundTag;
    }

    public VoxelShape getCollisionShape(BlockGetter blockGetter, BlockPos blockPos) {
        VoxelShape voxelShape2;
        if (!this.extending && this.isSourcePiston) {
            voxelShape2 = ((BlockState)this.movedState.setValue(PistonBaseBlock.EXTENDED, true)).getCollisionShape(blockGetter, blockPos);
        } else {
            voxelShape2 = Shapes.empty();
        }

        Direction direction = (Direction)NOCLIP.get();
        if ((double)this.progress < 1.0 && direction == this.getMovementDirection()) {
            return voxelShape2;
        } else {
            BlockState blockState2;
            if (this.isSourcePiston()) {
                blockState2 = (BlockState)((BlockState)Blocks.PISTON_HEAD.defaultBlockState().setValue(PistonHeadBlock.FACING, this.direction)).setValue(PistonHeadBlock.SHORT, this.extending != 1.0F - this.progress < 4.0F);
            } else {
                blockState2 = this.movedState;
            }

            float f = this.getExtendedProgress(this.progress);
            double d = (double)((float)this.direction.getStepX() * f);
            double e = (double)((float)this.direction.getStepY() * f);
            double g = (double)((float)this.direction.getStepZ() * f);
            return Shapes.or(voxelShape2, blockState2.getCollisionShape(blockGetter, blockPos).move(d, e, g));
        }
    }

    public long getLastTicked() {
        return this.lastTicked;
    }
}

