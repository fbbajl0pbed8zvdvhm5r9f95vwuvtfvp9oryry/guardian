package net.minecraft.block;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class ButtonBlock extends FaceAttachedHorizontalFacingBlock {
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    protected static final VoxelShape CEILING_SHAPE_X = VoxelShapes.block(0.375, 0.875, 0.3125, 0.625, 1.0, 0.6875);
    protected static final VoxelShape CEILING_SHAPE_Z = VoxelShapes.block(0.3125, 0.875, 0.375, 0.6875, 1.0, 0.625);
    protected static final VoxelShape FLOOR_SHAPE_X = VoxelShapes.block(0.375, 0.0, 0.3125, 0.625, 0.125, 0.6875);
    protected static final VoxelShape FLOOR_SHAPE_Z = VoxelShapes.block(0.3125, 0.0, 0.375, 0.6875, 0.125, 0.625);
    protected static final VoxelShape NORTH_SHAPE = VoxelShapes.block(0.3125, 0.375, 0.875, 0.6875, 0.625, 1.0);
    protected static final VoxelShape SOUTH_SHAPE = VoxelShapes.block(0.3125, 0.375, 0.0, 0.6875, 0.625, 0.125);
    protected static final VoxelShape WEST_SHAPE = VoxelShapes.block(0.875, 0.375, 0.3125, 1.0, 0.625, 0.6875);
    protected static final VoxelShape EAST_SHAPE = VoxelShapes.block(0.0, 0.375, 0.3125, 0.125, 0.625, 0.6875);
    protected static final VoxelShape PRESSED_CEILING_SHAPE_X = VoxelShapes.block(0.375, 0.9375, 0.3125, 0.625, 1.0, 0.6875);
    protected static final VoxelShape PRESSED_CEILING_SHAPE_Z = VoxelShapes.block(0.3125, 0.9375, 0.375, 0.6875, 1.0, 0.625);
    protected static final VoxelShape PRESSED_FLOOR_SHAPE_X = VoxelShapes.block(0.375, 0.0, 0.3125, 0.625, 0.0625, 0.6875);
    protected static final VoxelShape PRESSED_FLOOR_SHAPE_Z = VoxelShapes.block(0.3125, 0.0, 0.375, 0.6875, 0.0625, 0.625);
    protected static final VoxelShape PRESSED_NORTH_SHAPE = VoxelShapes.block(0.3125, 0.375, 0.9375, 0.6875, 0.625, 1.0);
    protected static final VoxelShape PRESSED_SOUTH_SHAPE = VoxelShapes.block(0.3125, 0.375, 0.0, 0.6875, 0.625, 0.0625);
    protected static final VoxelShape PRESSED_WEST_SHAPE = VoxelShapes.block(0.9375, 0.375, 0.3125, 1.0, 0.625, 0.6875);
    protected static final VoxelShape PRESSED_EAST_SHAPE = VoxelShapes.block(0.0, 0.375, 0.3125, 0.0625, 0.625, 0.6875);
    private final boolean wooden;

    protected ButtonBlock(boolean bl) {
        super(Material.DECORATION, Material.DECORATION.getColor(), false);
        this.setDefaultState(
            this.stateDefinition.any().set(FACING, Direction.NORTH).set(POWERED, false).set(FACE, FaceAttachedHorizontalFacingBlock.AttachmentFace.WALL)
        );
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.wooden = bl;
    }

    @Override
    public int getTickRate(World world) {
        return this.wooden ? 30 : 20;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Direction direction = blockState.get(FACING);
        boolean bl = blockState.get(POWERED);
        switch ((FaceAttachedHorizontalFacingBlock.AttachmentFace)blockState.get(FACE)) {
            case FLOOR:
                if (direction.getAxis() == Direction.Axis.X) {
                    return bl ? PRESSED_FLOOR_SHAPE_X : FLOOR_SHAPE_X;
                }

                return bl ? PRESSED_FLOOR_SHAPE_Z : FLOOR_SHAPE_Z;
            case WALL:
                switch (direction) {
                    case EAST:
                        return bl ? PRESSED_EAST_SHAPE : EAST_SHAPE;
                    case WEST:
                        return bl ? PRESSED_WEST_SHAPE : WEST_SHAPE;
                    case SOUTH:
                        return bl ? PRESSED_SOUTH_SHAPE : SOUTH_SHAPE;
                    case NORTH:
                    default:
                        return bl ? PRESSED_NORTH_SHAPE : NORTH_SHAPE;
                }
            case CEILING:
            default:
                if (direction.getAxis() == Direction.Axis.X) {
                    return bl ? PRESSED_CEILING_SHAPE_X : CEILING_SHAPE_X;
                } else {
                    return bl ? PRESSED_CEILING_SHAPE_Z : CEILING_SHAPE_Z;
                }
        }
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (blockState.get(POWERED)) {
            return true;
        }

        world.setBlockState(blockPos, blockState.set(POWERED, true), 3);
        this.playPressSound(playerEntity, world, blockPos, true);
        this.updateNeighbors(blockState, world, blockPos);
        world.scheduleTick(blockPos, this, this.getTickRate(world));
        return true;
    }

    protected void playPressSound(@Nullable PlayerEntity playerEntity, World world, BlockPos blockPos, boolean bl) {
        world.playSound(bl ? playerEntity : null, blockPos, this.getPressSound(bl), SoundCategory.BLOCKS, 0.3F, bl ? 0.6F : 0.5F);
    }

    protected abstract SoundEvent getPressSound(boolean bl);

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            if (blockState.get(POWERED)) {
                this.updateNeighbors(blockState, world, blockPos);
            }

            super.onRemoved(blockState, world, blockPos, blockState2);
        }
    }

    @Override
    public int getSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return blockState.get(POWERED) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return blockState.get(POWERED) && getFacing(blockState) == direction ? 15 : 0;
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public void randomTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!world.isClient && blockState.get(POWERED)) {
            if (this.wooden) {
                this.updatePressed(blockState, world, blockPos);
            } else {
                world.setBlockState(blockPos, blockState.set(POWERED, false), 3);
                this.updateNeighbors(blockState, world, blockPos);
                this.playPressSound(null, world, blockPos, false);
            }
        }
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        if (!world.isClient && this.wooden && !blockState.get(POWERED)) {
            this.updatePressed(blockState, world, blockPos);
        }
    }

    private void updatePressed(BlockState blockState, World world, BlockPos blockPos) {
        List<? extends Entity> list = world.getEntitiesOfType(AbstractArrowEntity.class, blockState.getShape(world, blockPos).bounds().move(blockPos));
        boolean bl = !list.isEmpty();
        boolean bl2 = blockState.get(POWERED);
        if (bl != bl2) {
            world.setBlockState(blockPos, blockState.set(POWERED, bl), 3);
            this.updateNeighbors(blockState, world, blockPos);
            this.playPressSound(null, world, blockPos, bl);
        }

        if (bl) {
            world.scheduleTick(new BlockPos(blockPos), this, this.getTickRate(world));
        }
    }

    private void updateNeighbors(BlockState blockState, World world, BlockPos blockPos) {
        world.updateNeighbors(blockPos, this);
        world.updateNeighbors(blockPos.offset(getFacing(blockState).getOpposite()), this);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, POWERED, FACE);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

